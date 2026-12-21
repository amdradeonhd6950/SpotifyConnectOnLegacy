package com.example.spotifyconnectonlegacy;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.net.DhcpInfo;
import android.net.wifi.WifiManager;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

public class SpotifyConnectService extends Service {
    public static final String ACTION_START = "com.example.spotifyconnectonlegacy.START";
    public static final String ACTION_START_SOLOIST = "com.example.spotifyconnectonlegacy.START_SOLOIST";
    public static final String EXTRA_API_KEY = "soloist_api_key";
    public static final String ACTION_UPDATE = "com.example.spotifyconnectonlegacy.UPDATE";
    public static final String EXTRA_STATE = "state";
    public static final String EXTRA_RUNNING = "running";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_ARTIST = "artist";
    public static final String EXTRA_ALBUM = "album";
    public static final String EXTRA_COVER = "cover";
    public static final String EXTRA_COVER_FILE = "cover_file";
    public static final String EXTRA_LOG = "receiver_log";
    static final String EXTRA_REMOTE_VOLUME_CHANGED = "remote_volume_changed";
    private static final String PREFERENCE_REMOTE_VOLUME_PORT = "remote_volume_port";
    public static final String PREFERENCES_NAME = "receiver_settings";
    public static final String PREFERENCE_DEVICE_NAME = "receiver_name";
    private static final String PREFERENCE_SPOTIFY_VOLUME = "soloist_spotify_volume";
    private static final int[] SOLOIST_RETRY_DELAYS_SECONDS = {2, 8, 30};
    private static final int SOLOIST_NETWORK_CHANGED = -1;
    private static final int SOLOIST_SESSION_TIMEOUT = -2;
    private static final long NETWORK_CHECK_MS = 1000L;
    private static final long SESSION_RESTORE_TIMEOUT_MS = 15000L;

    private static final String TAG = "LegacyConnect";
    private static final int API_PORT = 24879;
    private static final String UBUNTU_BASE_VERSION = "24.04.5";
    private static final String UBUNTU_BASE_URL = "https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/";
    private static final String UBUNTU_ARM64_ARCHIVE = "ubuntu-base-24.04.5-base-arm64.tar.gz";
    private static final String UBUNTU_ARMHF_ARCHIVE = "ubuntu-base-24.04.5-base-armhf.tar.gz";
    private static final String UBUNTU_ARM64_SHA256 = "a91d5a93010193712d346d761372b7c9db6dfcf093893161c64ca107f05914f2";
    private static final String UBUNTU_ARMHF_SHA256 = "4fcee4d278f1c5232e085a021a85e4c6cef3853557a88d98ff380b5e5d5841bb";
    private static final String APT_GPGV_BRIDGE_PATH = "/usr/local/bin/legacy-gpgv";
    private static final String UBUNTU_GUEST_PATH = "/usr/sbin:/usr/bin:/sbin:/bin";
    private static final String NOTIFICATION_CHANNEL_ID = "spotify_connect_playback";
    private static final String LOG_PREFERENCES_NAME = "receiver_diagnostics";
    private static final String LOG_PREFERENCES_KEY = "entries";
    private static final int MAX_LOG_CHARACTERS = 24000;
    private static final Pattern SOLOIST_PLAYBACK_LOG = Pattern.compile(
            "^(?:\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?: )?"
                    + "(playing|paused|stopped)\\b(?: (spotify:\\S+))?");
    private static final Object LOG_LOCK = new Object();
    private static volatile SpotifyConnectService instance;

    private volatile boolean running;
    private volatile Process process;
    private volatile boolean restoringSoloistSession;
    private volatile Process artworkProcess;
    private volatile Process pulseAudioProcess;
    private static final int PCM_CHUNK_BYTES = 32768;
    // 4096 bytes of 44.1 kHz stereo PCM cover about 23 ms.
    private static final int VISUALIZER_WRITE_BYTES = 4096;
    private static final int PCM_QUEUE_CHUNK_COUNT = 16;

    /** A fixed PCM block reused between the FIFO and AudioTrack threads. */
    private static final class PcmChunk {
        final byte[] data = new byte[PCM_CHUNK_BYTES];
        int length;
    }

    private volatile boolean soloistMode;
    private volatile String soloistApiKey;
    private volatile AudioTrack audioTrack;
    private volatile PlaybackEqualizer.Settings equalizerSettings;
    private android.content.SharedPreferences audioPreferences;
    private final android.content.SharedPreferences.OnSharedPreferenceChangeListener equalizerListener =
            (preferences, key) -> {
                if (key == null || PlaybackEqualizer.ENABLED.equals(key)
                        || key.startsWith(PlaybackEqualizer.BAND_PREFIX)) {
                    equalizerSettings = new PlaybackEqualizer.Settings(preferences);
                }
            };
    private volatile Thread pcmReader;
    private volatile Thread pcmWriter;
    private volatile ArrayBlockingQueue<PcmChunk> pcmReadyQueue;
    private volatile ArrayBlockingQueue<PcmChunk> pcmFreeQueue;
    private volatile File pcmFifo;
    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;
    private WifiManager.MulticastLock multicastLock;
    private Thread worker;
    private SoloistPlaybackNotification playbackNotification;
    private volatile RemoteVolumeServer remoteVolume;
    private static final String SLEEP_DEADLINE = "sleep_timer_deadline";
    private static final String SLEEP_WALL_CLOCK = "sleep_timer_wall_clock";
    private final android.os.Handler sleepHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable sleepExpiry = this::checkSleepTimer;
    private final Runnable sleepShutdown = this::stopSelf;
    private long sleepDeadline;
    private boolean sleepWallClock;
    private volatile boolean sleepStopping;
    private static final String PLAYBACK_ACTION_PREFIX = "com.example.spotifyconnectonlegacy.PLAYBACK.";

    @Override public void onCreate() {
        super.onCreate();
        playbackNotification = new SoloistPlaybackNotification(this);
        audioPreferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
        equalizerSettings = new PlaybackEqualizer.Settings(audioPreferences);
        audioPreferences.registerOnSharedPreferenceChangeListener(equalizerListener);
        instance = this;
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? null : intent.getAction();
        if (action != null && action.startsWith(PLAYBACK_ACTION_PREFIX)) {
            if (!running) {
                stopSelf(startId);
                return START_NOT_STICKY;
            }
            String command = action.substring(PLAYBACK_ACTION_PREFIX.length());
            switch (command) {
                case SoloistPlaybackNotification.PREVIOUS:
                case SoloistPlaybackNotification.NEXT:
                case SoloistPlaybackNotification.PLAY:
                case SoloistPlaybackNotification.PAUSE:
                    playbackNotification.send(command);
                    break;
                default:
                    break;
            }
            return START_STICKY;
        }
        boolean systemRestart = intent == null;
        if (!systemRestart && !ACTION_START_SOLOIST.equals(action)) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        if (running) return START_STICKY;

        soloistMode = true;
        soloistApiKey = systemRestart ? null : intent.getStringExtra(EXTRA_API_KEY);
        running = true;
        try {
            startForeground(1001, makeNotification());
            if (systemRestart) {
                sleepDeadline = audioPreferences.getLong(SLEEP_DEADLINE, 0L);
                sleepWallClock = audioPreferences.getBoolean(SLEEP_WALL_CLOCK, false);
                if (sleepDeadline > 0L) {
                    if (sleepRemainingMs() <= 0L) {
                        checkSleepTimer();
                        return START_NOT_STICKY;
                    }
                    armSleepTimer();
                }
            } else {
                clearSleepTimer();
            }
            acquireLocks();
            worker = new Thread(() -> runReceiver(systemRestart), "SpotifySoloistReceiver");
            worker.start();
            return START_STICKY;
        } catch (RuntimeException | LinkageError error) {
            running = false;
            Log.e(TAG, "Receiver service initialization failed", error);
            appendLog("리시버 서비스 초기화 오류:\n" + Log.getStackTraceString(error));
            postState(tr(R.string.service_start_failed, error), false);
            stopReceiverResources();
            stopSelf(startId);
            return START_NOT_STICKY;
        }
    }

    @SuppressWarnings("deprecation")
    private Notification makeNotification() {
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            Api26Notifications.ensureChannel(this, NOTIFICATION_CHANNEL_ID);
        }

        Intent open = new Intent(this, SoloistMainActivity.class);
        int pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            pendingIntentFlags = Api23Platform.addImmutablePendingIntentFlag(pendingIntentFlags);
        }
        PendingIntent content = PendingIntent.getActivity(this, 0, open, pendingIntentFlags);

        if (android.os.Build.VERSION.SDK_INT < 11) {
            return playbackNotification.makeLegacyNotification(content);
        }
        return makeBuilderNotification(content);
    }

    @android.annotation.TargetApi(11)
    @SuppressWarnings("deprecation")
    private Notification makeBuilderNotification(PendingIntent content) {
        Notification.Builder builder = android.os.Build.VERSION.SDK_INT >= 26
                ? Api26Notifications.createBuilder(this, NOTIFICATION_CHANNEL_ID)
                : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(content)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setWhen(0);
        playbackNotification.apply(builder, content);
        return android.os.Build.VERSION.SDK_INT >= 16
                ? Api16Notifications.build(builder)
                : builder.getNotification();
    }

    private void runReceiver(boolean systemRestart) {
        appendLog("리시버 초기화를 시작합니다.");
        try {
            if (systemRestart) {
                soloistApiKey = SoloistApiKeyStore.read(this);
                if (soloistApiKey == null || soloistApiKey.trim().length() == 0) {
                    postState(tr(R.string.service_restart_key), false);
                    return;
                }
            }
            File nativeDir = LegacyFiles.nativeLibraryDirectory(getApplicationInfo());
            // Do not mix a 32-bit tracer into a 64-bit Android app process. That was the
            // source of the SIGBUS/SIGSEGV failures seen on the V20. A genuine 32-bit
            // install uses the legacy32 APK flavor instead, so every native component has
            // the same ABI.
            boolean arm64Runtime = isArm64Runtime(nativeDir);
            String runtimeAbi = arm64Runtime ? "arm64-v8a" : "armeabi-v7a";
            String rootfsAsset = arm64Runtime ? "rootfs-arm64.tar" : "rootfs.tar";
            boolean useAndroidProot = arm64Runtime && android.os.Build.VERSION.SDK_INT >= 26;
            String prootName = useAndroidProot ? "libproot_termux.so" : "libproot.so";
            File proot = resolveProotBinary(nativeDir, runtimeAbi, prootName, true);
            File librespot = new File(nativeDir, "libgo-librespot.so");
            File root = new File(getFilesDir(), arm64Runtime ? "rootfs-arm64" : "rootfs");
            File marker = new File(root, arm64Runtime ? ".ready-musl-runtime" : ".ready");
            File configDir = new File(getFilesDir(), "go-librespot");
            File config = new File(configDir, "config.yml");

            appendLog("실행 런타임 ABI: " + runtimeAbi);
            appendLog("Android API 수준: " + android.os.Build.VERSION.SDK_INT);
            if (android.os.Build.VERSION.SDK_INT < 14) {
                appendLog("Linux kernel: " + System.getProperty("os.version")
                        + " · bundled ARM32 glibc and PRoot require Linux 3.2.0");
            }
            appendLog("PRoot 호환 엔진: " + (useAndroidProot
                    ? "Android/Termux 5.1.107.102"
                    : (arm64Runtime ? "정적 호환 PRoot 5.5.0" : "정적 ARM32 PRoot 5.5.0")));
            if (android.os.Build.VERSION.SDK_INT <= 28) {
                appendLog("Android 9 이하 호환: PRoot seccomp 가속을 끕니다. 활성화 시 Soloist가 syscall 추적 assertion으로 종료됩니다.");
            }
            appendLog("Alpine rootfs 경로: " + root.getAbsolutePath());
            ArrayList<String> missingComponents = new ArrayList<>();
            if (!proot.isFile()) missingComponents.add(proot.getName());
            if (useAndroidProot && !new File(nativeDir, "libproot-loader.so").isFile()) {
                missingComponents.add("libproot-loader.so");
            }
            if (!soloistMode && !librespot.isFile()) missingComponents.add("libgo-librespot.so");
            if (!assetExists(rootfsAsset)) missingComponents.add("assets/" + rootfsAsset);
            if (arm64Runtime && !assetExists("arm64-runtime/system-layer.tar")) {
                missingComponents.add("assets/arm64-runtime/system-layer.tar");
            }
            if (!assetExists("cacert.pem")) missingComponents.add("assets/cacert.pem");
            if (!missingComponents.isEmpty()) {
                StringBuilder detail = new StringBuilder();
                for (String component : missingComponents) {
                    if (detail.length() > 0) detail.append(", ");
                    detail.append(component);
                }
                throw new IOException("앱에서 필요한 런타임 항목을 찾을 수 없습니다: " + detail);
            }

            if (!marker.isFile()) {
                appendLog("Alpine 런타임을 처음 설정합니다.");
                resetRootfsDirectory(root);
                extractRootfs(root, rootfsAsset);
                if (arm64Runtime) {
                    extractRootfs(root, "arm64-runtime/system-layer.tar");
                    appendLog("Alpine ARM64 오디오 및 musl 런타임을 설정했습니다.");
                }
                setupDns(root);
                marker.createNewFile();
                appendLog("Alpine 런타임 설정이 완료되었습니다.");
            }
            installCaBundle(root);
            if (soloistMode) {
                File soloistRoot = new File(getFilesDir(), arm64Runtime
                        ? "soloist-glibc-arm64" : "soloist-glibc-armhf");
                runSoloistReceiver(arm64Runtime, proot, root, soloistRoot, nativeDir,
                        getFilesDir());
                return;
            }
            writeConfig(config);
            appendLog("Spotify Connect 표시 이름: " + configuredReceiverName());
            appendLog("Spotify 음질 설정: FLAC 우선 선택 끔, 최대 320 kbps (Very High).");
            verifyProotRuntime(proot, root, nativeDir, getFilesDir(), false);

            int sampleRate = 44100;
            int minBuffer = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT);
            if (minBuffer <= 0) throw new IllegalStateException("이 기기에서 44.1kHz PCM 출력을 지원하지 않습니다.");
            audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC, sampleRate,
                    AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT,
                    minBuffer * 4, AudioTrack.MODE_STREAM);
            audioTrack.play();

            new File(root, "host").mkdirs();
            new File(root, "bin_host").mkdirs();
            pcmFifo = new File(getFilesDir(), "pcm.fifo");
            createPcmFifo(proot, root, nativeDir, getFilesDir(), pcmFifo);

            startPcmPipeline(pcmFifo, sampleRate, 0);

            List<String> command = prootCommand(proot, root, nativeDir, getFilesDir());
            command.add(1, "-v");
            command.add(2, "2");
            Collections.addAll(command, "/bin/sh", "-c",
                    "exec /bin_host/libgo-librespot.so --config_dir=/host/go-librespot");
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            configureProotEnvironment(builder, nativeDir, proot);
            builder.environment().put("HOME", "/root");
            builder.environment().put("SSL_CERT_FILE", "/etc/ssl/cert.pem");
            builder.environment().put("SSL_CERT_DIR", "/etc/ssl/certs");
            if (!running) return;
            process = builder.start();
            final Process current = process;

            postState(tr(R.string.receiver_pick, configuredReceiverName()), true);
            Thread logs = new Thread(() -> drainLogs(current), "SpotifyConnectLogs");
            logs.setDaemon(true);
            logs.start();
            Thread metadata = new Thread(
                    () -> watchMetadata(proot, root, nativeDir, getFilesDir()), "SpotifyMetadata");
            metadata.setDaemon(true);
            metadata.start();

            appendLog("go-librespot 프로세스를 시작했습니다. (PRoot 진단 로그 수준 2)");
            int exitCode = current.waitFor();
            logs.join(2000);
            if (logs.isAlive()) appendLog("go-librespot 로그 스트림 종료 대기가 시간 초과되었습니다.");
            String exitDetail = describeProcessExit(exitCode);
            appendLog("go-librespot 종료 코드: " + exitCode + exitDetail);
            if (running) {
                postState(tr(R.string.connect_receiver_exited, exitCode), false);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception | LinkageError error) {
            Log.e(TAG, "Receiver startup failed", error);
            appendLog("리시버 시작 오류:\n" + Log.getStackTraceString(error));
            if (running) {
                String detail = error.getMessage();
                if (detail == null || detail.length() == 0) detail = error.getClass().getSimpleName();
                postState(tr(R.string.service_error, detail), false);
            }
        } finally {
            stopReceiverResources();
            soloistApiKey = null;
            stopSelf();
        }
    }

    private String describeProcessExit(int exitCode) {
        if (exitCode == 159) {
            return " · SIGSYS(31): Android가 허용하지 않은 시스템 호출이 원인일 수 있습니다.";
        }
        return "";
    }

    private void verifyProotRuntime(File proot, File root, File nativeDir, File filesDir,
                                    boolean ubuntu) throws Exception {
        List<String> command = prootCommand(proot, root, nativeDir, filesDir);
        command.add(1, "2");
        command.add(1, "-v");
        String guestMarker = "__PROOT_GUEST_EXEC_OK__";
        if (ubuntu) {
            command.add("/usr/bin/dash");
        } else {
            Collections.addAll(command, "/bin/busybox", "sh");
        }
        Collections.addAll(command, "-c", "echo " + guestMarker);
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        configureProotEnvironment(builder, nativeDir, proot);
        builder.environment().put("HOME", "/root");
        Process check = builder.start();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputStream stream = check.getInputStream();
        byte[] buffer = new byte[1024];
        int count;
        while ((count = stream.read(buffer)) != -1) output.write(buffer, 0, count);
        int exitCode = check.waitFor();
        String details = output.toString("UTF-8").trim();
        appendLog("PRoot Linux 게스트 실행 검사 종료 코드: " + exitCode
                + (exitCode != 0 && details.length() != 0 ? " · 출력: " + details : ""));
        if (exitCode != 0 || !details.contains(guestMarker)
                || details.contains("terminated with signal")) {
            throw new IOException("PRoot Linux 게스트 실행 검사 실패 (종료 코드 " + exitCode + ")"
                    + (details.length() == 0 ? ": PRoot가 추가 진단 출력을 반환하지 않았습니다." : ": " + details));
        }
    }

    private boolean useReducedLoadProfile() {
        return android.os.Build.VERSION.SDK_INT <= 28;
    }

    private boolean useWalkmanArm32Profile(boolean arm64) {
        // The NW-F880 runs Android 4.1 (API 16) on 32-bit ARMv7.
        return !arm64 && android.os.Build.VERSION.SDK_INT <= 16;
    }

    private void configureProotEnvironment(ProcessBuilder builder, File nativeDir, File proot)
            throws IOException {
        File prootTemp = new File(getCacheDir(), "proot-tmp");
        if (!prootTemp.isDirectory() && !prootTemp.mkdirs() && !prootTemp.isDirectory()) {
            throw new IOException("PRoot 임시 디렉터리를 만들 수 없습니다: " + prootTemp.getAbsolutePath());
        }
        builder.environment().put("PROOT_TMP_DIR", prootTemp.getAbsolutePath());
        if (android.os.Build.VERSION.SDK_INT <= 28) {
            // Old Android syscall ordering can make PRoot's seccomp tracer kill PulseAudio/Soloist.
            builder.environment().put("PROOT_NO_SECCOMP", "1");
        }
        if ("libproot_termux.so".equals(proot.getName())) {
            File loader = new File(nativeDir, "libproot-loader.so");
            if (!loader.isFile()) {
                throw new IOException("Android PRoot loader가 없습니다: " + loader.getAbsolutePath());
            }
            builder.environment().put("PROOT_LOADER", loader.getAbsolutePath());
        }
    }

    private List<String> directSoloistCommand(File soloistRoot, File binary, File resolverLibraryDir,
                                               File androidRuntime, boolean arm64) {
        String architecture = arm64 ? "aarch64-linux-gnu" : "arm-linux-gnueabihf";
        String loaderName = arm64 ? "ld-linux-aarch64.so.1" : "ld-linux-armhf.so.3";
        File libraryOverride = androidRuntime == null
                ? resolverLibraryDir : new File(androidRuntime, "glibc/lib");
        File loaderDir = androidRuntime == null && !Arm32StatCompat.needed(arm64)
                ? new File(soloistRoot, "lib") : libraryOverride;
        String libraryPath = new File(soloistRoot, "lib").getAbsolutePath() + ":"
                + new File(soloistRoot, "usr/lib").getAbsolutePath() + ":"
                + new File(soloistRoot, "lib/" + architecture).getAbsolutePath() + ":"
                + new File(soloistRoot, "usr/lib/" + architecture).getAbsolutePath()
                // The Linux PulseAudio client still needs its Ubuntu-side dependencies.
                + ":" + new File(soloistRoot, "usr/lib/" + architecture + "/pulseaudio").getAbsolutePath();
        if (libraryOverride != null) libraryPath = libraryOverride.getAbsolutePath() + ":" + libraryPath;
        return new ArrayList<>(java.util.Arrays.asList(new File(loaderDir, loaderName).getAbsolutePath(),
                "--library-path", libraryPath, binary.getAbsolutePath()));
    }

    private void configureDirectSoloistEnvironment(ProcessBuilder builder, File soloistRoot,
                                                    File runtimeDir) {
        builder.directory(soloistRoot);
        builder.environment().remove("LD_PRELOAD");
        builder.environment().remove("PROOT_LOADER");
        builder.environment().remove("PROOT_TMP_DIR");
        if (android.os.Build.VERSION.SDK_INT <= 28
                && isArm64Runtime(LegacyFiles.nativeLibraryDirectory(getApplicationInfo()))) {
            // rseq is an optional glibc optimization unavailable on older Android kernels.
            builder.environment().put("GLIBC_TUNABLES", "glibc.pthread.rseq=0");
        }
        builder.environment().put("HOME", new File(soloistRoot, "root").getAbsolutePath());
        builder.environment().put("TMPDIR", runtimeDir.getAbsolutePath());
        builder.environment().put("XDG_RUNTIME_DIR", runtimeDir.getAbsolutePath());
        builder.environment().put("SSL_CERT_FILE",
                new File(soloistRoot, "etc/ssl/cert.pem").getAbsolutePath());
        builder.environment().put("SSL_CERT_DIR",
                new File(soloistRoot, "etc/ssl/certs").getAbsolutePath());
    }

    private File prepareDirectResolverLibrary(File soloistRoot, boolean arm64) throws IOException {
        String architecture = arm64 ? "aarch64-linux-gnu" : "arm-linux-gnueabihf";
        File source = new File(soloistRoot, "usr/lib/" + architecture + "/libc.so.6");
        byte[] libc;
        try (FileInputStream input = new FileInputStream(source);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            libc = output.toByteArray();
        }

        // The bundled glibc hardcodes this path. Keep the ELF layout and NUL
        // terminator intact, and resolve it from the Soloist process's working directory.
        byte[] original = "/etc/resolv.conf\0".getBytes("US-ASCII");
        int match = -1;
        for (int offset = 0; offset <= libc.length - original.length; offset++) {
            int index = 0;
            while (index < original.length && libc[offset + index] == original[index]) index++;
            if (index != original.length) continue;
            if (match >= 0) throw new IOException("glibc DNS 경로가 여러 곳에서 발견되었습니다.");
            match = offset;
        }
        if (match < 0) throw new IOException("포함된 glibc에서 DNS 설정 경로를 찾을 수 없습니다.");
        byte[] relativePrefix = "etc//".getBytes("US-ASCII");


        File libraryDir = new File(soloistRoot, "tmp/soloist-resolver");
        if (!libraryDir.isDirectory() && !libraryDir.mkdirs() && !libraryDir.isDirectory()) {
            throw new IOException("Soloist DNS 라이브러리 폴더를 만들 수 없습니다.");
        }
        if (Arm32StatCompat.needed(arm64)) {
            Arm32StatCompat.prepare(source.getParentFile(), libraryDir, libc);
            appendLog("ARM32 Soloist: Linux 2.6 fstat64 호환 로더를 준비했습니다.");
        }
        System.arraycopy(relativePrefix, 0, libc, match, relativePrefix.length);
        File temporary = File.createTempFile("libc-", ".tmp", libraryDir);
        try {
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                output.write(libc);
            }
            if (!temporary.renameTo(new File(libraryDir, "libc.so.6"))) {
                throw new IOException("Soloist DNS 라이브러리를 저장할 수 없습니다.");
            }
        } finally {
            temporary.delete();
        }
        return libraryDir;
    }

    private boolean hasHostGlibcResolverConfig() {
        File resolver = new File("/etc/resolv.conf");
        if (!resolver.isFile() || !resolver.canRead()) return false;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(resolver), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("nameserver ")
                        && trimmed.substring("nameserver ".length()).trim().length() != 0) {
                    return true;
                }
            }
        } catch (IOException | SecurityException ignored) {
            return false;
        }
        return false;
    }

    private boolean verifyDirectSoloistRuntime(File soloistRoot, File binary, File runtimeDir,
                                               File resolverLibraryDir, File androidRuntime,
                                               boolean arm64) throws InterruptedException {
        try {
            List<String> versionCheck = directSoloistCommand(
                    soloistRoot, binary, resolverLibraryDir, androidRuntime, arm64);
            versionCheck.add("--version");
            String version = runDirectRuntimeProbe(versionCheck, soloistRoot, runtimeDir);
            if (!version.toLowerCase(java.util.Locale.US).contains("soloist")) {
                throw new IOException("Soloist 버전 응답을 확인할 수 없습니다.");
            }

            String architecture = arm64 ? "aarch64-linux-gnu" : "arm-linux-gnueabihf";
            File pulseClient = new File(soloistRoot, "usr/lib/" + architecture + "/libpulse.so.0");
            List<String> pulseCheck = directSoloistCommand(
                    soloistRoot, pulseClient, resolverLibraryDir, androidRuntime, arm64);
            pulseCheck.add(1, "--list");
            if (!runDirectRuntimeProbe(pulseCheck, soloistRoot, runtimeDir).contains("libpulsecommon-")) {
                throw new IOException("Soloist PulseAudio 클라이언트 라이브러리 검사 실패.");
            }

            if (androidRuntime != null) {
                File getent = new File(androidRuntime, "glibc/bin/getent");
                List<String> resolverCheck = directSoloistCommand(
                        soloistRoot, getent, null, androidRuntime, true);
                Collections.addAll(resolverCheck, "ahostsv4", "localhost");
                if (!runDirectRuntimeProbe(resolverCheck, soloistRoot, runtimeDir).contains("127.0.0.1")) {
                    throw new IOException("Android 호환 glibc의 로컬 호스트 조회 검사 실패.");
                }
            }
            appendLog("Soloist 직접 실행, PulseAudio 클라이언트 라이브러리 검사 통과"
                    + (androidRuntime == null ? "." : " · ARM64 로컬 호스트 조회 확인."));
            return true;
        } catch (IOException error) {
            appendLog("Soloist 직접 실행 검사 실패. PRoot 호환 경로를 사용합니다: " + error.getMessage());
            return false;
        }
    }

    private String runDirectRuntimeProbe(List<String> command, File soloistRoot, File runtimeDir)
            throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true);
        configureDirectSoloistEnvironment(builder, soloistRoot, runtimeDir);
        Process check = builder.start();
        StringBuffer output = new StringBuffer();
        Thread reader = new Thread(() -> {
            try (BufferedReader input = new BufferedReader(
                    new InputStreamReader(check.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = input.readLine()) != null) {
                    synchronized (output) {
                        output.append(line).append('\n');
                        int overflow = output.length() - 6000;
                        if (overflow > 0) output.delete(0, overflow);
                    }
                }
            } catch (IOException ignored) { }
        }, "SoloistRuntimeCheckOutput");
        reader.setDaemon(true);
        reader.start();
        try {
            long deadline = android.os.SystemClock.elapsedRealtime() + 5000L;
            Integer exit = processExitCode(check);
            while (running && exit == null && android.os.SystemClock.elapsedRealtime() < deadline) {
                Thread.sleep(50L);
                exit = processExitCode(check);
            }
            if (!running) throw new InterruptedException();
            if (exit == null) throw new IOException("런타임 검사 시간 초과 (5초).");
            reader.join(500L);
            String details = output.toString().trim();
            if (exit != 0) {
                throw new IOException("종료 코드 " + exit + describeProcessExit(exit)
                        + (details.length() == 0 ? "" : " · " + details));
            }
            return details;
        } finally {
            check.destroy();
        }
    }

    private File prepareAndroidArm64Runtime(File filesDir, boolean arm64) throws InterruptedException {
        int api = android.os.Build.VERSION.SDK_INT;
        if (!arm64 || api < 26 || api > 28) return null;
        String asset = "soloist-runtime/android/arm64/direct-runtime-v1.tar";
        if (!assetExists(asset)) return null;
        File directory = new File(filesDir, "soloist-android-arm64-v1");
        File marker = new File(directory, ".ready");
        File pulse = new File(directory, "pulse/bin/pulseaudio");
        File loader = new File(directory, "glibc/lib/ld-linux-aarch64.so.1");
        File libc = new File(directory, "glibc/lib/libc.so.6");
        File getent = new File(directory, "glibc/bin/getent");
        try {
            if (!marker.isFile() || !pulse.isFile() || !loader.isFile()
                    || !libc.isFile() || !getent.isFile()) {
                resetRootfsDirectory(directory);
                extractRootfs(directory, asset);
                if (!pulse.isFile() || !loader.isFile() || !libc.isFile() || !getent.isFile()) {
                    throw new IOException("Android ARM64 런타임 파일이 누락되었습니다.");
                }
                if (!marker.createNewFile() && !marker.isFile()) {
                    throw new IOException("Android ARM64 런타임 준비 표시를 만들 수 없습니다.");
                }
            }
            for (File binary : new File[] {pulse, loader, getent}) {
                if (!LegacyFiles.canExecute(binary) && !LegacyFiles.setExecutable(binary, true)) {
                    throw new IOException("실행 권한을 설정할 수 없습니다: " + binary.getName());
                }
            }
            return directory;
        } catch (InterruptedException interrupted) {
            throw interrupted;
        } catch (Exception error) {
            appendLog("Android ARM64 런타임을 준비할 수 없어 호환 경로를 사용합니다: "
                    + error.getMessage());
            return null;
        }
    }

    private void runSoloistReceiver(boolean arm64, File proot, File root,
                                    File soloistRoot, File nativeDir, File filesDir)
            throws Exception {
        File dataDir = new File(filesDir, "soloist-data");
        if (!dataDir.isDirectory() && !dataDir.mkdirs()) {
            throw new IOException("Soloist 데이터 폴더를 만들 수 없습니다.");
        }
        String apiKey = soloistApiKey == null ? "" : soloistApiKey.trim();
        if (apiKey.length() == 0) throw new IOException("Spotify Soloist API 키를 입력하세요.");

        File binary = new File(filesDir, arm64 ? "soloist-arm64" : "soloist-arm32");
        if (!binary.isFile()) {
            String assetName = "soloist/" + binary.getName();
            if (!assetExists(assetName)) {
                throw new IOException((arm64 ? "ARM64" : "ARM32")
                        + " Soloist 파일이 필요합니다. 기기 설정에서 Spotify의 .tar.gz를 가져오세요.");
            }
            appendLog((arm64 ? "ARM64" : "ARM32") + " Soloist 실행 파일을 APK에서 준비합니다.");
            copyAsset(assetName, binary);
        }
        if (!LegacyFiles.canExecute(binary) && !LegacyFiles.setExecutable(binary, false)) {
            throw new IOException("Soloist 실행 파일 권한을 설정할 수 없습니다.");
        }
        prepareSoloistDataDirectory(dataDir);
        boolean walkmanArm32Profile = useWalkmanArm32Profile(arm64);
        boolean legacyArm64Profile = arm64 && android.os.Build.VERSION.SDK_INT <= 28;
        boolean reducedLoadProfile = useReducedLoadProfile();
        appendLog("Spotify Soloist 실행 파일: " + binary.getName());
        appendLog("Spotify Connect 표시 이름: " + configuredReceiverName());
        if (reducedLoadProfile) {
            appendLog("구형 Android 저부하 프로필: Soloist 상세 로그와 불필요한 디스크 캐시를 줄입니다.");
        }
        if (walkmanArm32Profile) {
            appendLog("Walkman/OMAP ARM32 프로필: AudioTrack 1.5초, 고정 PCM 버퍼, 오디오 우선순위를 사용합니다.");
        } else if (legacyArm64Profile) {
            appendLog("구형 ARM64 프로필: PulseAudio 직접 실행과 고정 PCM 완충 큐를 사용합니다.");
        }
        appendLog("Soloist API 키는 로그에 기록하지 않습니다.");
        ensureSoloistGlibcRuntimeOffline(arm64, soloistRoot);
        ensureSoloistPulseAudioRuntimeOffline(arm64, root, filesDir);
        ensurePulseAudioRuntimeUser(root);

        int sampleRate = 0;
        int trackBufferBytes = 0;
        for (int candidateRate : new int[]{44100, 48000}) {
            int minBuffer = AudioTrack.getMinBufferSize(candidateRate, AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT);
            if (minBuffer <= 0) {
                appendLog("Android AudioTrack이 " + candidateRate + "Hz PCM을 지원하지 않습니다.");
                continue;
            }
            int bufferMultiplier = android.os.Build.VERSION.SDK_INT <= 28 ? 8 : 4;
            int requestedBufferBytes = minBuffer * bufferMultiplier;
            if (walkmanArm32Profile) {
                // 4 bytes per stereo 16-bit frame: 1.5 seconds without a huge AudioTrack backlog.
                requestedBufferBytes = Math.max(requestedBufferBytes, candidateRate * 6);
            } else if (legacyArm64Profile) {
                // Keep two seconds in the native Android mixer; the separate PCM pool absorbs bursts.
                requestedBufferBytes = Math.max(requestedBufferBytes, candidateRate * 8);
            }
            AudioTrack candidate = new AudioTrack(AudioManager.STREAM_MUSIC, candidateRate,
                    AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT,
                    requestedBufferBytes, AudioTrack.MODE_STREAM);
            if (candidate.getState() == AudioTrack.STATE_INITIALIZED) {
                audioTrack = candidate;
                sampleRate = candidateRate;
                trackBufferBytes = requestedBufferBytes;
                break;
            }
            candidate.release();
            appendLog("Android AudioTrack " + candidateRate + "Hz 초기화에 실패했습니다.");
        }
        if (audioTrack == null) {
            throw new IOException("이 기기에서 44.1kHz 또는 48kHz 스테레오 PCM 출력을 초기화할 수 없습니다.");
        }
        long bufferDurationMs = trackBufferBytes * 1000L / (sampleRate * 4L);
        appendLog("Android AudioTrack PCM 출력 형식: " + sampleRate + "Hz, stereo, 16-bit");
        appendLog("AudioTrack 버퍼: " + trackBufferBytes + " bytes (약 "
                + bufferDurationMs + "ms)");

        new File(root, "host").mkdirs();
        pcmFifo = new File(filesDir, "pcm.fifo");
        createPcmFifo(proot, root, nativeDir, filesDir, pcmFifo);
        if (!legacyArm64Profile) startPcmPipeline(pcmFifo, sampleRate, 0);

        String pulseInstance = "soloist-pulse-" + android.os.Process.myPid();
        File androidRuntime = prepareAndroidArm64Runtime(filesDir, arm64);
        File androidPulseDir = androidRuntime == null ? null : new File(androidRuntime, "pulse");
        // Targeting Android 10+ prevents execve of binaries in the writable app home on Android 10+.
        boolean directPulse = android.os.Build.VERSION.SDK_INT < 29 && (!arm64 || legacyArm64Profile);
        File pulseSocket = new File(filesDir, legacyArm64Profile ? pulseInstance + "-direct" : pulseInstance);
        try {
            startPulseAudio(arm64, directPulse, proot, root, nativeDir, pulseSocket, sampleRate, androidPulseDir);
        } catch (IOException directFailure) {
            if (!legacyArm64Profile) throw directFailure;
            if (!running) return;
            // Leave the FIFO reader unopened until one daemon owns the FIFO.
            // A failed attempt may have already opened the writer and then closed it.
            Process failedPulse = pulseAudioProcess;
            long deadline = android.os.SystemClock.elapsedRealtime() + 1000L;
            while (running && failedPulse != null && processExitCode(failedPulse) == null
                    && android.os.SystemClock.elapsedRealtime() < deadline) {
                Thread.sleep(50L);
            }
            if (!running) return;
            if (failedPulse != null && processExitCode(failedPulse) == null) throw directFailure;
            appendLog("ARM64 PulseAudio 직접 실행 실패. PRoot 호환 모드로 재시도합니다: "
                    + directFailure.getMessage());
            directPulse = false;
            pulseSocket = new File(filesDir, pulseInstance);
            startPulseAudio(arm64, false, proot, root, nativeDir, pulseSocket, sampleRate, null);
        }
        if (!running) return;
        if (legacyArm64Profile) {
            // 250 ms of stereo PCM at 4 bytes per frame, below the allocated track capacity.
            int prefillBytes = android.os.Build.VERSION.SDK_INT >= 23 ? (sampleRate & ~3) : 0;
            startPcmPipeline(pcmFifo, sampleRate, prefillBytes);
        }

        File cacheDir = new File(filesDir, "soloist-cache");
        if (!cacheDir.isDirectory() && !cacheDir.mkdirs()) {
            throw new IOException("Soloist 캐시 폴더를 만들 수 없습니다.");
        }
        File runtimeDir = new File(soloistRoot, "tmp/soloist-runtime");
        if (!runtimeDir.isDirectory()) runtimeDir.mkdirs();

        boolean hostResolverAvailable = hasHostGlibcResolverConfig();
        File resolverLibraryDir = null;
        if (androidRuntime == null && (Arm32StatCompat.needed(arm64)
                || (!hostResolverAvailable && reducedLoadProfile))) {
            resolverLibraryDir = prepareDirectResolverLibrary(soloistRoot, arm64);
        }
        boolean directSoloist = android.os.Build.VERSION.SDK_INT < 29
                && (androidRuntime != null || hostResolverAvailable || resolverLibraryDir != null)
                && verifyDirectSoloistRuntime(soloistRoot, binary, runtimeDir, resolverLibraryDir,
                        androidRuntime, arm64);
        if (directSoloist && (androidRuntime != null || resolverLibraryDir != null)) {
            appendLog("Soloist가 앱 내부 DNS 설정을 사용합니다.");
        }

        boolean prootVerified = false;
        boolean hadSession = false;
        boolean recoveringNetwork = false;
        NetworkState previousNetwork = null;
        int retries = 0;
        while (running && !sleepStopping) {
            NetworkState network = waitForSoloistNetwork(previousNetwork);
            if (previousNetwork != null && !network.sameRoute(previousNetwork)) {
                recoveringNetwork = true;
                retries = 0;
            }
            previousNetwork = network;
            setupDns(soloistRoot);
            if (!directSoloist && !prootVerified) {
                verifyProotRuntime(proot, soloistRoot, nativeDir, filesDir, true);
                prootVerified = true;
            }
            appendLog("Soloist 실행 경로: " + (directSoloist
                    ? (androidRuntime == null ? "Ubuntu glibc 직접 실행" : "ARM64 Android 호환 glibc 직접 실행")
                    : "PRoot 호환 경로"));
            long startedAt = android.os.SystemClock.elapsedRealtime();
            int exitCode = runSoloistProcess(directSoloist, directPulse, arm64, androidRuntime,
                    resolverLibraryDir, proot, soloistRoot, runtimeDir, dataDir, cacheDir, nativeDir,
                    filesDir, pulseSocket, binary, apiKey, network,
                    recoveringNetwork && hadSession && retries < 2);
            if (!running || sleepStopping) return;

            boolean networkChanged = exitCode == SOLOIST_NETWORK_CHANGED;
            boolean sessionTimeout = exitCode == SOLOIST_SESSION_TIMEOUT;
            if (playbackNotification.wasAuthenticated()) {
                hadSession = true;
                recoveringNetwork = false;
            }
            if (!networkChanged && !sessionTimeout) {
                appendLog("Soloist 종료 코드: " + exitCode + describeProcessExit(exitCode));
            }
            boolean fallback = directSoloist && androidRuntime != null && (exitCode == 159 || exitCode == 127);
            if (android.os.SystemClock.elapsedRealtime() - startedAt >= 60000L) retries = 0;
            NetworkState currentNetwork = readNetworkState();
            boolean routeUnavailable = !currentNetwork.isUsableAfter(network);
            boolean routeChanged = !currentNetwork.sameRoute(network);
            if (exitCode == 10 || (!fallback && !networkChanged && !sessionTimeout
                    && !routeUnavailable && !routeChanged && retries >= SOLOIST_RETRY_DELAYS_SECONDS.length)) {
                postState(tr(R.string.soloist_exited, exitCode), false);
                return;
            }
            playbackNotification.stop();
            prepareSoloistDataDirectory(dataDir);
            if (fallback) {
                appendLog("ARM64 직접 실행 런타임이 종료되어 Soloist만 PRoot로 다시 시작합니다.");
                directSoloist = false;
            } else if (networkChanged || routeUnavailable || routeChanged) {
                recoveringNetwork = true;
                retries = 0;
            } else {
                int delay = SOLOIST_RETRY_DELAYS_SECONDS[retries++];
                postState(tr(R.string.soloist_retry, delay), true);
                appendLog(sessionTimeout
                        ? "저장된 Spotify 세션 응답이 늦어 다시 연결합니다."
                        : "Soloist가 예기치 않게 종료되어 " + delay + "초 후 다시 시작합니다.");
                // A new route can be used immediately, even if a retry was already backed off.
                for (int seconds = 0; seconds < delay && running && !sleepStopping; seconds++) {
                    Thread.sleep(NETWORK_CHECK_MS);
                    NetworkState retryNetwork = readNetworkState();
                    if (!retryNetwork.isUsableAfter(network) || !retryNetwork.sameRoute(network)) {
                        recoveringNetwork = true;
                        retries = 0;
                        break;
                    }
                }
            }
        }
    }

    private int runSoloistProcess(boolean directSoloist, boolean directPulse, boolean arm64,
                                  File androidRuntime, File resolverLibraryDir, File proot,
                                  File soloistRoot, File runtimeDir, File dataDir, File cacheDir,
                                  File nativeDir, File filesDir, File pulseSocket, File binary,
                                  String apiKey, NetworkState network, boolean expectSession)
            throws IOException, InterruptedException {
        boolean reducedLoadProfile = useReducedLoadProfile();
        List<String> command = directSoloist
                ? directSoloistCommand(soloistRoot, binary, resolverLibraryDir, androidRuntime, arm64)
                : prootCommand(proot, soloistRoot, nativeDir, filesDir);
        // PRoot options end here. The guest executable must be explicitly added before
        // Soloist's options, otherwise PRoot interprets --device-name as its own option.
        if (!directSoloist) {
            command.add("/host/" + binary.getName());
        }
        Collections.addAll(command,
                "--device-name", configuredReceiverName(),
                "--api-key", apiKey,
                "--data-dir", directSoloist ? dataDir.getAbsolutePath() : "/host/soloist-data",
                "--cache-dir", directSoloist ? cacheDir.getAbsolutePath() : "/host/soloist-cache",
                // Soloist requires at least 100 for a bounded cache.
                "--cache-size", reducedLoadProfile ? "100" : "512",
                "--ws", "127.0.0.1:0");
        int savedVolume = savedSpotifyVolume();
        if (savedVolume >= 0) {
            Collections.addAll(command, "--initial-volume", Integer.toString(savedVolume));
        }
        // Verbose Soloist output produces thousands of lines per minute on old Android
        // devices. That competes with decoder and PRoot threads and also overwhelms the UI log.
        if (!reducedLoadProfile) command.add("--verbose");
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        if (directSoloist) {
            configureDirectSoloistEnvironment(builder, soloistRoot, runtimeDir);
            builder.environment().put("PULSE_SERVER", "unix:" + pulseSocket.getAbsolutePath());
        } else {
            configureProotEnvironment(builder, nativeDir, proot);
            builder.environment().put("HOME", "/root");
            builder.environment().put("PULSE_SERVER", "unix:/host/" + pulseSocket.getName());
        }
        builder.environment().put("PULSE_SINK", "android_fifo");
        // The FIFO sink uses a local socket. Old Android kernels cannot allocate memfd pools.
        if (androidRuntime != null || android.os.Build.VERSION.SDK_INT <= 19) {
            File pulseClientConfig = new File(runtimeDir, "pulse-client.conf");
            try (FileOutputStream output = new FileOutputStream(pulseClientConfig)) {
                output.write("autospawn = no\nenable-shm = no\nenable-memfd = no\n".getBytes("US-ASCII"));
            }
            builder.environment().put("PULSE_CLIENTCONFIG", directSoloist
                    ? pulseClientConfig.getAbsolutePath() : "/tmp/soloist-runtime/" + pulseClientConfig.getName());
        }
        if (arm64 && reducedLoadProfile && !directPulse) {
            builder.environment().put("PULSE_LATENCY_MSEC", "1000");
            appendLog("구형 ARM64 PulseAudio 시스템 클록 출력과 1000ms 안정성 목표를 사용합니다.");
        } else if (useWalkmanArm32Profile(arm64)) {
            builder.environment().put("PULSE_LATENCY_MSEC", "500");
            appendLog("Walkman/OMAP PulseAudio 지연 목표를 500ms로 설정했습니다.");
        }
        if (!directSoloist) {
            builder.environment().put("XDG_RUNTIME_DIR", "/tmp/soloist-runtime");
            builder.environment().put("SSL_CERT_FILE", "/etc/ssl/cert.pem");
            builder.environment().put("SSL_CERT_DIR", "/etc/ssl/certs");
        }
        final Process current;
        synchronized (this) {
            if (!running || sleepStopping) throw new InterruptedException();
            current = builder.start();
            process = current;
        }
        restoringSoloistSession = expectSession;
        playbackNotification.start(dataDir);
        postState(expectSession ? tr(R.string.network_restored)
                : tr(R.string.receiver_pick, configuredReceiverName()), true);
        Thread logs = new Thread(() -> drainComponentLogs(current, "Soloist", null), "SpotifySoloistLogs");
        logs.setDaemon(true);
        logs.start();
        appendLog("Soloist Connect 리시버를 시작했습니다. Soloist API 키는 출력하지 않습니다.");
        int exitCode = monitorSoloistProcess(current, network, expectSession);
        if (process == current) process = null;
        return exitCode;
    }

    private int monitorSoloistProcess(Process current, NetworkState network, boolean expectSession)
            throws InterruptedException {
        NetworkState candidate = null;
        boolean offline = false;
        long sessionDeadline = android.os.SystemClock.elapsedRealtime() + SESSION_RESTORE_TIMEOUT_MS;
        while (running) {
            Integer exitCode = processExitCode(current);
            if (exitCode != null) return exitCode;
            if (!sleepStopping) {
                NetworkState observed = readNetworkState();
                if (!observed.isUsableAfter(network)) {
                    if (!offline) {
                        postState(tr(R.string.network_disconnected), true);
                        appendLog("네트워크 연결이 복구되기를 기다립니다.");
                        restoringSoloistSession |= playbackNotification.wasAuthenticated();
                        offline = true;
                    }
                    candidate = null;
                } else if (offline || !observed.sameRoute(network)) {
                    if (candidate != null && observed.sameRoute(candidate)) {
                        appendLog("네트워크가 복구되거나 변경되었습니다. 새 DNS 설정으로 Soloist를 다시 시작합니다.");
                        current.destroy();
                        current.waitFor();
                        return SOLOIST_NETWORK_CHANGED;
                    }
                    candidate = observed;
                } else {
                    candidate = null;
                    network = observed;
                    if (expectSession && !playbackNotification.wasAuthenticated()
                            && android.os.SystemClock.elapsedRealtime() >= sessionDeadline) {
                        current.destroy();
                        current.waitFor();
                        return SOLOIST_SESSION_TIMEOUT;
                    }
                }
            }
            Thread.sleep(NETWORK_CHECK_MS);
        }
        return current.waitFor();
    }

    private NetworkState waitForSoloistNetwork(NetworkState previous) throws InterruptedException {
        NetworkState network = readNetworkState();
        if (!network.isUsableAfter(previous)) {
            postState(tr(R.string.network_waiting), true);
            while (!network.isUsableAfter(previous) && running && !sleepStopping) {
                Thread.sleep(NETWORK_CHECK_MS);
                network = readNetworkState();
            }
        }
        if (!running || sleepStopping) throw new InterruptedException();
        return network;
    }

    private void prepareSoloistDataDirectory(File dataDir) throws IOException, InterruptedException {
        if (!running || sleepStopping) throw new InterruptedException();
        int retired = SoloistProcessCleanup.stopPreviousReceivers(getFilesDir());
        if (!running || sleepStopping) throw new InterruptedException();
        if (retired > 0) appendLog("남아 있던 Soloist 프로세스 " + retired + "개를 종료했습니다.");
        // The Soloist lock and the stored Spotify session belong to the existing directory.
        for (String staleName : new String[] {"ws.addr", "ws.port", "soloist.pid"}) {
            File staleFile = new File(dataDir, staleName);
            if (staleFile.exists() && !staleFile.delete()) {
                throw new IOException("이전 Soloist 상태 파일을 정리할 수 없습니다: " + staleName);
            }
        }
    }

    private void startPulseAudio(boolean arm64, boolean directPulse, File proot, File root,
                                 File nativeDir, File socketFile, int sampleRate, File androidPulseDir)
            throws IOException, InterruptedException {
        File filesDir = socketFile.getParentFile();
        String pulseInstance = socketFile.getName();
        if (socketFile.exists() && !socketFile.delete()) {
            throw new IOException("이전 PulseAudio 소켓을 정리할 수 없습니다: "
                    + socketFile.getAbsolutePath());
        }
        File rootTmp = new File(root, "tmp");
        File pulseRuntimeDir = new File(rootTmp, pulseInstance);
        File pulseConfigDir = new File(pulseRuntimeDir, ".config/pulse");
        if (!pulseConfigDir.isDirectory() && !pulseConfigDir.mkdirs()
                && !pulseConfigDir.isDirectory()) {
            throw new IOException("PulseAudio 전용 런타임 디렉터리를 만들 수 없습니다.");
        }
        File pulseCookie = new File(pulseConfigDir, "cookie");
        File legacyPulseCookie = new File(pulseRuntimeDir, ".pulse-cookie");
        writePulseAuthCookie(pulseCookie, legacyPulseCookie);
        appendLog("PulseAudio 인증 쿠키 파일을 준비했습니다.");

        List<String> pulseCommand;
        String pulseSocketPath;
        String pulseFifoPath;
        String pulseModulePath;
        if (directPulse) {
            File binary = androidPulseDir == null
                    ? new File(root, "usr/bin/pulseaudio") : new File(androidPulseDir, "bin/pulseaudio");
            if (!binary.isFile() || (!LegacyFiles.canExecute(binary) && !LegacyFiles.setExecutable(binary, true))) {
                throw new IOException("PulseAudio 실행 파일을 실행할 수 없습니다.");
            }
            pulseCommand = new ArrayList<>();
            if (androidPulseDir == null) {
                String loaderName = arm64 ? "ld-musl-aarch64.so.1" : "ld-musl-armhf.so.1";
                File muslLoader = new File(root, "lib/" + loaderName);
                if (!muslLoader.isFile()
                        || (!LegacyFiles.canExecute(muslLoader) && !LegacyFiles.setExecutable(muslLoader, false))) {
                    throw new IOException("PulseAudio musl 로더를 실행할 수 없습니다.");
                }
                pulseCommand.add(muslLoader.getAbsolutePath());
                pulseModulePath = new File(root, "usr/lib/pulseaudio/modules").getAbsolutePath();
                appendLog((arm64 ? "ARM64" : "ARM32")
                        + " PulseAudio: Alpine musl 로더로 직접 실행합니다.");
            } else {
                pulseModulePath = new File(androidPulseDir, "lib/pulseaudio/modules").getAbsolutePath();
                appendLog("ARM64 PulseAudio: Android(Bionic) 빌드로 직접 실행합니다.");
            }
            pulseCommand.add(binary.getAbsolutePath());
            pulseSocketPath = socketFile.getAbsolutePath();
            pulseFifoPath = pcmFifo.getAbsolutePath();
        } else {
            appendLog("PulseAudio를 PRoot 일반 사용자(1000:1000) 모드로 시작합니다.");
            pulseCommand = prootCommandAsUser(
                    proot, root, nativeDir, filesDir, "1000:1000");
            pulseCommand.add("/usr/bin/pulseaudio");
            pulseSocketPath = "/host/" + pulseInstance;
            pulseFifoPath = "/host/pcm.fifo";
            pulseModulePath = "/usr/lib/pulseaudio/modules";
        }
        Collections.addAll(pulseCommand, "-n",
                "--daemonize=no", "--use-pid-file=no", "--exit-idle-time=-1", "--disable-shm");
        Collections.addAll(pulseCommand,
                "--dl-search-path=" + pulseModulePath,
                "--load=module-native-protocol-unix auth-anonymous=1 auth-cookie-enabled=0 socket=" + pulseSocketPath,
                // The Java FIFO reader drains data into its own queue as fast as possible.
                // Clock the pipe sink from time, not FIFO availability, or PulseAudio emits
                // bursts and Soloist repeatedly sees an empty audio driver on old devices.
                "--load=module-pipe-sink file=" + pulseFifoPath + " format=s16le rate="
                        + sampleRate + " channels=2 sink_name=android_fifo "
                        + "use_system_clock_for_timing=yes");
        if (useReducedLoadProfile()) {
            pulseCommand.add("--load=module-suspend-on-idle timeout=2");
        }
        ProcessBuilder pulseBuilder = new ProcessBuilder(pulseCommand);
        pulseBuilder.redirectErrorStream(true);
        if (directPulse) {
            String libraryPath = androidPulseDir == null
                    ? new File(root, "lib").getAbsolutePath() + ":"
                        + new File(root, "usr/lib").getAbsolutePath() + ":"
                        + new File(root, "usr/lib/pulseaudio").getAbsolutePath() + ":" + pulseModulePath
                    : new File(androidPulseDir, "lib").getAbsolutePath() + ":" + pulseModulePath;
            pulseBuilder.environment().remove("LD_PRELOAD");
            pulseBuilder.environment().remove("PROOT_LOADER");
            pulseBuilder.environment().remove("PROOT_TMP_DIR");
            if (arm64) pulseBuilder.environment().put("LD_BIND_NOW", "1");
            String kernelVersion = System.getProperty("os.version");
            if (!arm64 && kernelVersion != null && kernelVersion.startsWith("2.6.")) {
                File compat = new File(pulseRuntimeDir, "libpulse_mutex_compat.so");
                copyAsset("arm32-runtime/libpulse_mutex_compat.so", compat);
                pulseBuilder.environment().put("LD_PRELOAD", compat.getAbsolutePath());
                appendLog("ARM32 PulseAudio: Linux 2.6 뮤텍스 호환 모드를 적용했습니다.");
            }
            pulseBuilder.environment().put("LD_LIBRARY_PATH", libraryPath);
            if (androidPulseDir != null) {
                pulseBuilder.environment().put("PULSE_CONFIG_PATH", pulseConfigDir.getAbsolutePath());
                pulseBuilder.environment().put("PULSE_STATE_PATH", pulseRuntimeDir.getAbsolutePath());
                pulseBuilder.environment().put("TMPDIR", pulseRuntimeDir.getAbsolutePath());
            }
            pulseBuilder.environment().put("PULSE_DLPATH", pulseModulePath);
            pulseBuilder.environment().put("HOME", pulseRuntimeDir.getAbsolutePath());
            pulseBuilder.environment().put("XDG_RUNTIME_DIR", pulseRuntimeDir.getAbsolutePath());
            pulseBuilder.environment().put("PULSE_RUNTIME_PATH", pulseRuntimeDir.getAbsolutePath());
            pulseBuilder.environment().put("PULSE_COOKIE", pulseCookie.getAbsolutePath());
        } else {
            configureProotEnvironment(pulseBuilder, nativeDir, proot);
            pulseBuilder.environment().put("HOME", "/tmp/" + pulseInstance);
            pulseBuilder.environment().put("XDG_RUNTIME_DIR", "/tmp/" + pulseInstance);
            pulseBuilder.environment().put("PULSE_RUNTIME_PATH", "/tmp/" + pulseInstance);
            pulseBuilder.environment().put("PULSE_COOKIE", "/tmp/" + pulseInstance
                    + "/.config/pulse/cookie");
        }
        Process currentPulse = pulseBuilder.start();
        pulseAudioProcess = currentPulse;
        boolean ready = false;
        try {
            if (!running) return;
            StringBuffer output = new StringBuffer();
            Thread logs = new Thread(() -> drainComponentLogs(currentPulse, "PulseAudio", output),
                    "SoloistPulseLogs");
            logs.setDaemon(true);
            logs.start();

            long deadline = android.os.SystemClock.elapsedRealtime() + 15000L;
            Integer exit = processExitCode(currentPulse);
            while (running && exit == null && android.os.SystemClock.elapsedRealtime() < deadline) {
                if (socketFile.exists()) {
                    Thread.sleep(500L);
                    if (!running) return;
                    exit = processExitCode(currentPulse);
                    if (exit == null && socketFile.exists()) {
                        ready = true;
                        appendLog("Android AudioTrack용 PulseAudio PCM 소켓을 준비했습니다: "
                                + pulseInstance);
                        return;
                    }
                    if (exit != null) break;
                }
                Thread.sleep(100L);
                exit = processExitCode(currentPulse);
            }
            if (!running) return;
            if (exit != null) logs.join(1000L);
            String details = output.toString().trim();
            String failure = exit == null ? "15초 안에 연결 소켓이 준비되지 않았습니다."
                    : "프로세스 종료 코드 " + exit + describeProcessExit(exit);
            throw new IOException("PulseAudio PCM 출력 초기화 실패: " + failure
                    + (details.length() == 0 ? "" : " · " + details));
        } finally {
            if (!ready) currentPulse.destroy();
        }
    }

    private static Integer processExitCode(Process process) {
        try {
            return process.exitValue();
        } catch (IllegalThreadStateException stillRunning) {
            return null;
        }
    }

    private void ensureAlpineSslClient(boolean arm64, File proot, File alpineRoot,
                                       File nativeDir, File filesDir) throws Exception {
        File sslClient = new File(alpineRoot, "usr/bin/ssl_client");
        if (sslClient.isFile()) return;

        appendLog("Ubuntu 런타임 HTTPS 다운로드용 Alpine ssl_client를 준비합니다.");
        prepareApkDatabaseForWrite(alpineRoot);
        String alpineBranch = arm64 ? "v3.23" : "v3.24";
        String mainRepository = "https://dl-cdn.alpinelinux.org/alpine/" + alpineBranch + "/main";
        List<String> command = prootCommandForApk(proot, alpineRoot, nativeDir, filesDir);
        Collections.addAll(command, "/sbin/apk", "add", "--no-cache",
                "--repository", mainRepository, "ssl_client");
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        configureProotEnvironment(builder, nativeDir, proot);
        builder.environment().put("HOME", "/root");
        Process installer = builder.start();
        String output = readProcessOutput(installer);
        int result = installer.waitFor();
        if (result != 0 || !sslClient.isFile()) {
            throw new IOException("Alpine ssl_client 설치 실패 (종료 코드 " + result + ")"
                    + (output.length() == 0 ? "" : ": " + output));
        }
        appendLog("Alpine ssl_client 준비 완료");
    }

    private void ensureAlpineGpgv(boolean arm64, File proot, File alpineRoot,
                                  File nativeDir, File filesDir) throws Exception {
        File gpgv = new File(alpineRoot, "usr/bin/gpgv");
        if (gpgv.isFile()) return;

        appendLog("Ubuntu 저장소 서명을 확인할 임시 Alpine gpgv를 준비합니다.");
        prepareApkDatabaseForWrite(alpineRoot);
        String alpineBranch = arm64 ? "v3.23" : "v3.24";
        String mainRepository = "https://dl-cdn.alpinelinux.org/alpine/" + alpineBranch + "/main";
        List<String> command = prootCommandForApk(proot, alpineRoot, nativeDir, filesDir);
        Collections.addAll(command, "/sbin/apk", "add", "--no-cache",
                "--repository", mainRepository, "gpgv");
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        configureProotEnvironment(builder, nativeDir, proot);
        builder.environment().put("HOME", "/root");
        Process installer = builder.start();
        String output = readProcessOutput(installer);
        int result = installer.waitFor();
        if (result != 0 || !gpgv.isFile()) {
            throw new IOException("Alpine gpgv 설치 실패 (종료 코드 " + result + ")"
                    + (output.length() == 0 ? "" : ": " + output));
        }
        appendLog("Alpine gpgv 준비 완료");
    }

    // This is inside the app-private rootfs under filesDir, not shared storage.
    private void ensureSoloistGlibcRuntime(boolean arm64, File proot, File alpineRoot,
                                           File glibcRoot, File nativeDir, File filesDir) throws Exception {
        String architecture = arm64 ? "arm64" : "armhf";
        String archiveName = arm64 ? UBUNTU_ARM64_ARCHIVE : UBUNTU_ARMHF_ARCHIVE;
        String expectedSha256 = arm64 ? UBUNTU_ARM64_SHA256 : UBUNTU_ARMHF_SHA256;
        String multiarch = arm64 ? "aarch64-linux-gnu" : "arm-linux-gnueabihf";
        File baseMarker = new File(glibcRoot, ".ready-ubuntu-" + UBUNTU_BASE_VERSION + "-" + architecture);
        File packageMarker = new File(glibcRoot, ".ready-soloist-libraries");
        File archive = new File(filesDir, archiveName);

        if (!baseMarker.isFile()) {
            appendLog("Soloist용 Ubuntu glibc 런타임을 준비합니다. 공식 ARM 아카이브 약 26~29MB를 처음 한 번 다운로드합니다.");
            resetRootfsDirectory(glibcRoot);
            if (!expectedSha256.equals(sha256File(archive))) {
                ensureAlpineSslClient(arm64, proot, alpineRoot, nativeDir, filesDir);
                if (archive.exists() && !archive.delete()) {
                    throw new IOException("이전 Ubuntu 런타임 다운로드 파일을 정리할 수 없습니다.");
                }
                File partial = new File(filesDir, archiveName + ".part");
                if (partial.exists() && !partial.delete()) {
                    throw new IOException("불완전한 Ubuntu 런타임 다운로드 파일을 정리할 수 없습니다.");
                }
                appendLog("Ubuntu Base " + UBUNTU_BASE_VERSION + " " + architecture
                        + " 파일을 공식 배포 서버에서 다운로드합니다.");
                List<String> download = prootCommand(proot, alpineRoot, nativeDir, filesDir);
                Collections.addAll(download, "/bin/busybox", "wget", "-q", "-T", "90",
                        "-O", "/host/" + partial.getName(), UBUNTU_BASE_URL + archiveName);
                ProcessBuilder downloadBuilder = new ProcessBuilder(download);
                downloadBuilder.redirectErrorStream(true);
                configureProotEnvironment(downloadBuilder, nativeDir, proot);
                downloadBuilder.environment().put("HOME", "/root");
                downloadBuilder.environment().put("PATH", "/usr/sbin:/usr/bin:/sbin:/bin");
                downloadBuilder.environment().put("SSL_CERT_FILE", "/etc/ssl/cert.pem");
                downloadBuilder.environment().put("SSL_CERT_DIR", "/etc/ssl/certs");
                Process downloadProcess = downloadBuilder.start();
                String downloadOutput = readProcessOutput(downloadProcess);
                int downloadResult = downloadProcess.waitFor();
                if (downloadResult != 0 || !partial.isFile()) {
                    throw new IOException("Ubuntu glibc 런타임 다운로드 실패 (종료 코드 "
                            + downloadResult + ")"
                            + (downloadOutput.length() == 0 ? "" : ": " + downloadOutput));
                }
                String actualSha256 = sha256File(partial);
                if (!expectedSha256.equals(actualSha256)) {
                    partial.delete();
                    throw new IOException("Ubuntu 런타임 SHA-256 검증에 실패했습니다. 다운로드를 다시 시도해 주세요.");
                }
                if (!partial.renameTo(archive)) {
                    partial.delete();
                    throw new IOException("검증된 Ubuntu 런타임 파일을 저장할 수 없습니다.");
                }
            }

            appendLog("Ubuntu 런타임 SHA-256 검증을 통과했습니다. 파일을 풉니다.");
            extractRootfs(glibcRoot, new FileInputStream(archive));
            setupDns(glibcRoot);
            installCaBundle(glibcRoot);
            if (!baseMarker.createNewFile() && !baseMarker.isFile()) {
                throw new IOException("Ubuntu glibc 런타임 완료 표시를 저장할 수 없습니다.");
            }
            if (archive.exists() && !archive.delete()) {
                appendLog("Ubuntu 런타임 압축 파일을 정리하지 못했습니다.");
            }
            appendLog("Ubuntu glibc 런타임 압축 해제를 완료했습니다.");
        }

        setupDns(glibcRoot);
        installCaBundle(glibcRoot);
        File atomicLibrary = new File(glibcRoot,
                "usr/lib/" + multiarch + "/libatomic.so.1");
        File pulseClientLibrary = new File(glibcRoot,
                "usr/lib/" + multiarch + "/libpulse.so.0");
        File oggLibrary = new File(glibcRoot, "usr/lib/" + multiarch + "/libogg.so.0");
        File aptGet = new File(glibcRoot, "usr/bin/apt-get");
        File ubuntuGpgv = new File(glibcRoot, "usr/bin/gpgv");
        File ubuntuKeyring = new File(glibcRoot, "usr/share/keyrings/ubuntu-archive-keyring.gpg");
        if (!packageMarker.isFile() || !atomicLibrary.isFile()
                || !pulseClientLibrary.isFile() || !oggLibrary.isFile() || !ubuntuGpgv.isFile()) {
            if (!aptGet.isFile()) throw new IOException("Ubuntu 런타임에서 apt-get을 찾을 수 없습니다.");
            if (!ubuntuKeyring.isFile()) throw new IOException("Ubuntu 저장소 서명 키링을 찾을 수 없습니다.");
            ensureAlpineGpgv(arm64, proot, alpineRoot, nativeDir, filesDir);
            File muslLoader = new File(alpineRoot, arm64
                    ? "lib/ld-musl-aarch64.so.1" : "lib/ld-musl-armhf.so.1");
            File alpineGpgv = new File(alpineRoot, "usr/bin/gpgv");
            if (!muslLoader.isFile() || !alpineGpgv.isFile()) {
                throw new IOException("Ubuntu APT 서명 검증용 Alpine gpgv 런타임을 찾을 수 없습니다.");
            }
            File gpgvBridge = new File(glibcRoot, APT_GPGV_BRIDGE_PATH.substring(1));
            File gpgvConfig = new File(glibcRoot, "etc/apt/apt.conf.d/99legacy-gpgv");
            String alpineGuestRoot = "/host/" + alpineRoot.getName();
            String loaderName = arm64 ? "ld-musl-aarch64.so.1" : "ld-musl-armhf.so.1";
            String bridgeScript = "#!/bin/sh\n"
                    + "export LD_LIBRARY_PATH=\"" + alpineGuestRoot + "/lib:" + alpineGuestRoot + "/usr/lib\"\n"
                    + "exec \"" + alpineGuestRoot + "/lib/" + loaderName + "\" \""
                    + alpineGuestRoot + "/usr/bin/gpgv\" \"$@\"\n";
            writeExecutableRuntimeFile(gpgvBridge, bridgeScript);
            writeAptGpgvConfig(gpgvConfig);
            verifyAptGpgvBridge(proot, glibcRoot, nativeDir, filesDir);
            appendLog("Ubuntu APT가 Alpine gpgv로 Ubuntu 저장소 서명을 검증하도록 연결했습니다.");
            appendLog("Soloist에 필요한 glibc, libatomic, PulseAudio 클라이언트 라이브러리를 설치합니다.");
            File policy = new File(glibcRoot, "usr/sbin/policy-rc.d");
            if (!policy.isFile()) writePolicyFile(policy);

            List<String> install = prootCommand(proot, glibcRoot, nativeDir, filesDir);
            Collections.addAll(install, "/usr/bin/apt-get", "-o",
                    "APT::Key::gpgvcommand=" + APT_GPGV_BRIDGE_PATH, "-o",
                    "Dir::Bin::g=" + APT_GPGV_BRIDGE_PATH, "-o", "Acquire::Retries=2",
                    "-o", "Acquire::ForceIPv4=true", "update");
            ProcessBuilder updateBuilder = new ProcessBuilder(install);
            updateBuilder.redirectErrorStream(true);
            configureProotEnvironment(updateBuilder, nativeDir, proot);
            updateBuilder.environment().put("HOME", "/root");
            updateBuilder.environment().put("PATH", UBUNTU_GUEST_PATH);
            updateBuilder.environment().put("DEBIAN_FRONTEND", "noninteractive");
            Process updateProcess = updateBuilder.start();
            String updateOutput = readProcessOutput(updateProcess);
            int updateResult = updateProcess.waitFor();
            if (updateResult != 0) {
                throw new IOException("Ubuntu 패키지 목록 갱신 실패 (종료 코드 " + updateResult + ")"
                        + (updateOutput.length() == 0 ? "" : ": " + updateOutput));
            }

            List<String> packages = prootCommand(proot, glibcRoot, nativeDir, filesDir);
            Collections.addAll(packages, "/usr/bin/apt-get", "-o",
                    "APT::Key::gpgvcommand=" + APT_GPGV_BRIDGE_PATH, "-o",
                    "Dir::Bin::g=" + APT_GPGV_BRIDGE_PATH, "-y", "--no-install-recommends",
                    "install", "gpgv", "libatomic1", "libpulse0", "libogg0", "ca-certificates");
            ProcessBuilder packageBuilder = new ProcessBuilder(packages);
            packageBuilder.redirectErrorStream(true);
            configureProotEnvironment(packageBuilder, nativeDir, proot);
            packageBuilder.environment().put("HOME", "/root");
            packageBuilder.environment().put("PATH", UBUNTU_GUEST_PATH);
            packageBuilder.environment().put("DEBIAN_FRONTEND", "noninteractive");
            Process packageProcess = packageBuilder.start();
            String packageOutput = readProcessOutput(packageProcess);
            int packageResult = packageProcess.waitFor();
            if (packageResult != 0 || !atomicLibrary.isFile()
                    || !pulseClientLibrary.isFile() || !oggLibrary.isFile() || !ubuntuGpgv.isFile()) {
                throw new IOException("Soloist glibc 라이브러리 설치 실패 (종료 코드 "
                        + packageResult + ")"
                        + (packageOutput.length() == 0 ? "" : ": " + packageOutput));
            }
            if (gpgvBridge.exists() && !gpgvBridge.delete()) {
                appendLog("임시 APT 서명 검증 연결 파일을 정리하지 못했습니다.");
            }
            if (gpgvConfig.exists() && !gpgvConfig.delete()) {
                appendLog("임시 APT 서명 검증 설정 파일을 정리하지 못했습니다.");
            }
            if (!packageMarker.createNewFile() && !packageMarker.isFile()) {
                throw new IOException("Soloist 라이브러리 준비 완료 표시를 저장할 수 없습니다.");
            }
            clearDirectoryContents(new File(glibcRoot, "var/lib/apt/lists"));
            clearDirectoryContents(new File(glibcRoot, "var/cache/apt/archives"));
            appendLog("Ubuntu glibc, gpgv, libatomic, libogg, PulseAudio 클라이언트 및 CA 인증서를 준비했습니다.");
        } else {
            appendLog("Soloist glibc 런타임과 필수 라이브러리를 확인했습니다.");
        }
    }

    private void ensureSoloistPulseAudioRuntimeOffline(boolean arm64, File root,
                                                        File filesDir) throws Exception {
        String architecture = arm64 ? "arm64" : "armhf";
        String layerAsset = "soloist-runtime/alpine/" + architecture + "/pulseaudio-layer.tar";
        File pulseReadyMarker = new File(filesDir,
                "soloist-pulse-runtime-" + architecture + "-v3.ready");
        if (pulseReadyMarker.isFile() && missingPulseRuntimeFile(root) == null) {
            appendLog("앱에 포함된 Alpine PulseAudio 런타임 레이어를 확인했습니다.");
            return;
        }
        if (!assetExists(layerAsset)) {
            throw new IOException("APK에 포함된 Alpine PulseAudio 런타임 레이어가 없습니다: " + layerAsset);
        }

        appendLog("APK에 미리 포함된 Alpine PulseAudio 런타임 파일을 풉니다.");
        extractRootfs(root, layerAsset, true);
        String missingFile = missingPulseRuntimeFile(root);
        if (missingFile != null) {
            throw new IOException("Alpine PulseAudio 런타임 파일을 찾을 수 없습니다: " + missingFile);
        }
        if (!pulseReadyMarker.createNewFile() && !pulseReadyMarker.isFile()) {
            throw new IOException("PulseAudio 런타임 준비 완료 표시를 저장할 수 없습니다.");
        }
        appendLog("Alpine PulseAudio 런타임 파일을 오프라인으로 준비했습니다.");
    }

    private static String missingPulseRuntimeFile(File root) {
        for (String path : new String[] {
                "usr/bin/pulseaudio",
                "usr/lib/pulseaudio/libpulsecore-17.0.so",
                "usr/lib/pulseaudio/libpulsecommon-17.0.so",
                "usr/lib/pulseaudio/modules/module-native-protocol-unix.so",
                "usr/lib/pulseaudio/modules/module-pipe-sink.so",
                "usr/lib/pulseaudio/modules/module-suspend-on-idle.so",
                "usr/lib/liborc-0.4.so.0", "usr/lib/libX11.so.6", "usr/lib/libX11-xcb.so.1",
                "usr/lib/libxcb.so.1", "usr/lib/libXau.so.6", "usr/lib/libXdmcp.so.6"
        }) {
            if (!new File(root, path).isFile()) return path;
        }
        return null;
    }

    private void writePulseAuthCookie(File primaryCookie, File legacyCookie) throws IOException {
        byte[] cookie = new byte[256];
        new java.security.SecureRandom().nextBytes(cookie);
        writePulseAuthCookieFile(primaryCookie, cookie);
        writePulseAuthCookieFile(legacyCookie, cookie);
    }

    private void writePulseAuthCookieFile(File target, byte[] cookie) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("PulseAudio 쿠키 폴더를 만들 수 없습니다: " + parent.getAbsolutePath());
        }
        FileOutputStream output = new FileOutputStream(target, false);
        try {
            output.write(cookie);
            output.flush();
        } finally {
            output.close();
        }
        // The rootfs is under this app's private files directory; guest-readable modes
        // are needed for PRoot's virtual UID 1000 and remain inaccessible to other apps.
        File directory = parent;
        while (directory != null && !"tmp".equals(directory.getName())) {
            if (!LegacyFiles.setReadable(directory, false) && !directory.canRead()) {
                throw new IOException("PulseAudio 쿠키 폴더를 게스트에서 읽을 수 없습니다: "
                        + directory.getAbsolutePath());
            }
            if (!LegacyFiles.setExecutable(directory, false) && !LegacyFiles.canExecute(directory)) {
                throw new IOException("PulseAudio 쿠키 폴더를 게스트에서 탐색할 수 없습니다: "
                        + directory.getAbsolutePath());
            }
            directory = directory.getParentFile();
        }
        if (!LegacyFiles.setReadable(target, false) && !target.canRead()) {
            throw new IOException("PulseAudio 쿠키 파일을 게스트에서 읽을 수 없습니다: "
                    + target.getAbsolutePath());
        }
    }

    /**
     * The packaged PulseAudio layer contains binaries only. A normal installation creates
     * this user in its post-install script, but the APK extracts package payloads directly.
     * PRoot uses this account to run PulseAudio without a privileged UID transition.
     */
    private void ensurePulseAudioRuntimeUser(File root) throws IOException {
        File etc = new File(root, "etc");
        if (!etc.isDirectory() && !etc.mkdirs() && !etc.isDirectory()) {
            throw new IOException("PulseAudio 계정 설정 폴더를 만들 수 없습니다: "
                    + etc.getAbsolutePath());
        }

        boolean userAdded = ensureUnixAccountEntry(
                new File(etc, "passwd"),
                "pulse",
                "pulse:x:1000:1000:PulseAudio daemon:/var/run/pulse:/sbin/nologin");
        boolean groupAdded = ensureUnixAccountEntry(
                new File(etc, "group"),
                "pulse",
                "pulse:x:1000:");
        ensureUnixAccountEntry(
                new File(etc, "group"),
                "pulse-access",
                "pulse-access:x:1001:");

        File pulseHome = new File(root, "var/run/pulse");
        if (!pulseHome.isDirectory() && !pulseHome.mkdirs() && !pulseHome.isDirectory()) {
            throw new IOException("PulseAudio 런타임 폴더를 만들 수 없습니다: "
                    + pulseHome.getAbsolutePath());
        }
        File pulseState = new File(root, "var/lib/pulse");
        if (!pulseState.isDirectory() && !pulseState.mkdirs() && !pulseState.isDirectory()) {
            throw new IOException("PulseAudio 상태 폴더를 만들 수 없습니다: "
                    + pulseState.getAbsolutePath());
        }

        if (userAdded || groupAdded) {
            appendLog("오프라인 PulseAudio 런타임에 필요한 일반 사용자 계정을 준비했습니다.");
        } else {
            appendLog("PulseAudio 일반 사용자 계정과 런타임 폴더를 확인했습니다.");
        }
    }

    private boolean ensureUnixAccountEntry(File database, String accountName, String entry)
            throws IOException {
        File parent = database.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("계정 데이터 폴더를 만들 수 없습니다: " + parent.getAbsolutePath());
        }

        if (database.isFile()) {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(database), "UTF-8"));
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith(accountName + ":")) return false;
                }
            } finally {
                reader.close();
            }
        }

        boolean needsNewline = database.isFile() && database.length() > 0;
        FileOutputStream output = new FileOutputStream(database, true);
        try {
            if (needsNewline) output.write('\n');
            output.write(entry.getBytes("UTF-8"));
            output.write('\n');
        } finally {
            output.close();
        }
        return true;
    }

    private void ensureSoloistGlibcRuntimeOffline(boolean arm64, File glibcRoot) throws Exception {
        String architecture = arm64 ? "arm64" : "armhf";
        String archiveName = arm64 ? UBUNTU_ARM64_ARCHIVE : UBUNTU_ARMHF_ARCHIVE;
        String multiarch = arm64 ? "aarch64-linux-gnu" : "arm-linux-gnueabihf";
        String assetRoot = "soloist-runtime/ubuntu/" + architecture;
        String archiveAsset = assetRoot + "/" + archiveName;
        File baseMarker = new File(glibcRoot, ".ready-ubuntu-" + UBUNTU_BASE_VERSION + "-" + architecture);
        File packageMarker = new File(glibcRoot, ".ready-soloist-libraries-extracted-v3");

        if (!baseMarker.isFile()) {
            if (!assetExists(archiveAsset)) {
                // Older asset trees stored the archive without gzip compression.
                String uncompressedAsset = archiveAsset.substring(0, archiveAsset.length() - 3);
                if (!assetExists(uncompressedAsset)) {
                    throw new IOException("APK에 포함된 Ubuntu 런타임 아카이브가 없습니다: " + archiveAsset);
                }
                archiveAsset = uncompressedAsset;
            }
            appendLog("APK에 포함된 Ubuntu Base " + UBUNTU_BASE_VERSION + " " + architecture
                    + " glibc 런타임을 준비합니다.");
            resetRootfsDirectory(glibcRoot);
            extractRootfs(glibcRoot, archiveAsset);
            setupDns(glibcRoot);
            installCaBundle(glibcRoot);
            if (!baseMarker.createNewFile() && !baseMarker.isFile()) {
                throw new IOException("Ubuntu glibc 런타임 완료 표시를 저장할 수 없습니다.");
            }
            appendLog("포함된 Ubuntu glibc 런타임 압축 해제를 완료했습니다.");
        }

        File atomicLibrary = new File(glibcRoot, "usr/lib/" + multiarch + "/libatomic.so.1");
        File pulseLibrary = new File(glibcRoot, "usr/lib/" + multiarch + "/libpulse.so.0");
        File oggLibrary = new File(glibcRoot, "usr/lib/" + multiarch + "/libogg.so.0");
        if (!packageMarker.isFile() || !atomicLibrary.isFile()
                || !pulseLibrary.isFile() || !oggLibrary.isFile()) {
            String layerAsset = assetRoot + "/runtime-layer.tar";
            if (!assetExists(layerAsset)) {
                throw new IOException("APK에 미리 포함된 Ubuntu Soloist 런타임 레이어가 없습니다: "
                        + layerAsset);
            }
            appendLog("APK에 미리 포함된 Ubuntu Soloist 라이브러리 레이어를 풉니다.");
            extractRootfs(glibcRoot, layerAsset, true);
            if (!atomicLibrary.isFile() || !pulseLibrary.isFile() || !oggLibrary.isFile()) {
                throw new IOException("Ubuntu 런타임 레이어에서 필수 라이브러리를 찾을 수 없습니다.");
            }
            if (!packageMarker.createNewFile() && !packageMarker.isFile()) {
                throw new IOException("Ubuntu 오프라인 런타임 준비 완료 표시를 저장할 수 없습니다.");
            }
            appendLog("포함된 Ubuntu glibc, libatomic, libogg 및 PulseAudio 클라이언트 파일을 준비했습니다.");
        } else {
            appendLog("Soloist 오프라인 Ubuntu 런타임 라이브러리를 확인했습니다.");
        }

        setupDns(glibcRoot);
        installCaBundle(glibcRoot);
    }

    private String sha256File(File file) throws Exception {
        if (!file.isFile()) return "";
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        FileInputStream input = new FileInputStream(file);
        try {
            byte[] buffer = new byte[16384];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        } finally {
            input.close();
        }
        char[] hex = "0123456789abcdef".toCharArray();
        byte[] hash = digest.digest();
        StringBuilder value = new StringBuilder(hash.length * 2);
        for (byte item : hash) {
            int number = item & 0xff;
            value.append(hex[number >>> 4]).append(hex[number & 0x0f]);
        }
        return value.toString();
    }

    private void writePolicyFile(File target) throws IOException {
        writeExecutableRuntimeFile(target, "#!/bin/sh\nexit 101\n");
    }

    private void writeExecutableRuntimeFile(File target, String contents) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("런타임 설정 폴더를 만들 수 없습니다: " + parent.getAbsolutePath());
        }
        FileOutputStream output = new FileOutputStream(target, false);
        try {
            output.write(contents.getBytes("UTF-8"));
        } finally {
            output.close();
        }
        if (!LegacyFiles.setExecutable(target, false) && !LegacyFiles.canExecute(target)) {
            throw new IOException("런타임 설정 파일을 실행 가능하게 만들 수 없습니다: " + target.getAbsolutePath());
        }
    }

    private void writeAptGpgvConfig(File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("APT 설정 폴더를 만들 수 없습니다: " + parent.getAbsolutePath());
        }
        String config = "APT::Key::gpgvcommand \"" + APT_GPGV_BRIDGE_PATH + "\";\n"
                + "Dir::Bin::g \"" + APT_GPGV_BRIDGE_PATH + "\";\n";
        FileOutputStream output = new FileOutputStream(target, false);
        try {
            output.write(config.getBytes("UTF-8"));
        } finally {
            output.close();
        }
    }

    private void verifyAptGpgvBridge(File proot, File glibcRoot, File nativeDir,
                                     File filesDir) throws Exception {
        List<String> command = prootCommand(proot, glibcRoot, nativeDir, filesDir);
        Collections.addAll(command, APT_GPGV_BRIDGE_PATH, "--version");
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        configureProotEnvironment(builder, nativeDir, proot);
        builder.environment().put("HOME", "/root");
        Process verifier = builder.start();
        String output = readProcessOutput(verifier);
        int result = verifier.waitFor();
        if (result != 0) {
            throw new IOException("Alpine gpgv 실행 검사 실패 (종료 코드 " + result + ")"
                    + (output.length() == 0 ? "" : ": " + output));
        }
        appendLog("임시 APT 서명 검증기 실행 확인 완료");

        List<String> configCommand = prootCommand(proot, glibcRoot, nativeDir, filesDir);
        Collections.addAll(configCommand, "/bin/sh", "-c",
                "command -v apt-config >/dev/null 2>&1 || exit 11; "
                        + "eval \"$(apt-config shell GPGV APT::Key::gpgvcommand)\" || exit 12; "
                        + "[ \"$GPGV\" = \"" + APT_GPGV_BRIDGE_PATH + "\" ] || exit 13; "
                        + "[ -x \"$GPGV\" ] || exit 14; echo \"$GPGV\"");
        ProcessBuilder configBuilder = new ProcessBuilder(configCommand);
        configBuilder.redirectErrorStream(true);
        configureProotEnvironment(configBuilder, nativeDir, proot);
        configBuilder.environment().put("HOME", "/root");
        configBuilder.environment().put("PATH", UBUNTU_GUEST_PATH);
        Process configProcess = configBuilder.start();
        String configOutput = readProcessOutput(configProcess);
        int configResult = configProcess.waitFor();
        if (configResult != 0 || !configOutput.contains(APT_GPGV_BRIDGE_PATH)) {
            throw new IOException("Ubuntu PATH에서 apt-key용 gpgv를 찾을 수 없습니다 (종료 코드 "
                    + configResult + ")" + (configOutput.length() == 0 ? "" : ": " + configOutput));
        }
        appendLog("APT 키 검증기 설정과 Ubuntu 실행 경로 확인 완료");
    }

    private void clearDirectoryContents(File directory) throws IOException {
        if (!directory.isDirectory()) return;
        File[] children = directory.listFiles();
        if (children == null) throw new IOException("임시 패키지 파일을 읽을 수 없습니다: " + directory.getAbsolutePath());
        for (File child : children) deleteRecursively(child);
    }

    private void prepareApkDatabaseForWrite(File root) throws IOException {
        File database = new File(root, "lib/apk/db");
        if (!database.isDirectory() && !database.mkdirs() && !database.isDirectory()) {
            throw new IOException("Alpine APK 데이터베이스 폴더를 준비할 수 없습니다: "
                    + database.getAbsolutePath());
        }
        if (!LegacyFiles.setOwnerWritable(database) && !database.canWrite()) {
            throw new IOException("Alpine APK 데이터베이스 폴더에 쓰기 권한을 설정할 수 없습니다: "
                    + database.getAbsolutePath());
        }
        File[] entries = database.listFiles();
        if (entries != null) {
            for (File entry : entries) {
                if (!LegacyFiles.setOwnerWritable(entry) && !entry.canWrite()) {
                    throw new IOException("Alpine APK DB 파일에 쓰기 권한을 설정할 수 없습니다: "
                            + entry.getName());
                }
            }
        }
        File probe = new File(database, ".android-write-check");
        FileOutputStream output = new FileOutputStream(probe, false);
        try {
            output.write(1);
            output.getFD().sync();
        } finally {
            output.close();
            if (probe.exists() && !probe.delete()) {
                appendLog("APK 데이터베이스 쓰기 검사 파일을 정리하지 못했습니다.");
            }
        }
        appendLog("Alpine APK DB 쓰기 검사 통과: " + database.getAbsolutePath());
    }

    private String readProcessOutput(Process process) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputStream stream = process.getInputStream();
        byte[] buffer = new byte[2048];
        int count;
        while ((count = stream.read(buffer)) != -1) output.write(buffer, 0, count);
        String value = output.toString("UTF-8").trim();
        if (value.length() > 6000) value = value.substring(value.length() - 6000);
        return value;
    }

    private void drainComponentLogs(Process current, String component, StringBuffer capturedOutput) {
        Matcher playbackLog = "Soloist".equals(component) ? SOLOIST_PLAYBACK_LOG.matcher("") : null;
        String lastPlayingUri = null;
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(current.getInputStream(), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                if (playbackLog != null && playbackLog.reset(line).lookingAt()) {
                    String playingUri = "playing".equals(playbackLog.group(1)) ? playbackLog.group(2) : null;
                    if (playingUri != null && playingUri.equals(lastPlayingUri)) continue;
                    lastPlayingUri = playingUri;
                }
                String secret = soloistApiKey;
                String safeLine = secret == null || secret.length() == 0
                        ? line : line.replace(secret, "[redacted]");
                if (capturedOutput != null) {
                    capturedOutput.append(safeLine).append('\n');
                    int overflow = capturedOutput.length() - 6000;
                    if (overflow > 0) capturedOutput.delete(0, overflow);
                }
                appendLog("[" + component + "] " + safeLine);
            }
        } catch (Exception error) {
            if (running) appendLog(component + " 로그 읽기 오류: " + error);
        }
    }

    private List<String> prootCommand(File proot, File root, File nativeDir, File filesDir) {
        return buildProotCommand(proot, root, nativeDir, filesDir, true, null);
    }

    private List<String> prootCommandAsUser(File proot, File root, File nativeDir,
                                            File filesDir, String uidAndGid) {
        return buildProotCommand(proot, root, nativeDir, filesDir, true, uidAndGid);
    }

    private List<String> prootCommandUnprivileged(File proot, File root, File nativeDir,
                                                   File filesDir, boolean bindProc) {
        ArrayList<String> command = new ArrayList<>();
        command.add(proot.getAbsolutePath());
        Collections.addAll(command,
                "-r", root.getAbsolutePath(),
                "-b", "/dev");
        if (bindProc) Collections.addAll(command, "-b", "/proc");
        Collections.addAll(command,
                "-b", "/sys",
                "-b", nativeDir.getAbsolutePath() + ":/bin_host",
                "-b", filesDir.getAbsolutePath() + ":/host");
        return command;
    }

    private List<String> prootCommandForApk(File proot, File root, File nativeDir, File filesDir) {
        appendLog("Alpine APK DB 쓰기: PRoot의 /proc/self/fd 임시 파일 경로를 비활성화합니다.");
        return buildProotCommand(proot, root, nativeDir, filesDir, false, null);
    }

    private List<String> prootCommandForPackageExtraction(
            File proot, File root, File nativeDir, File filesDir) {
        appendLog("Ubuntu 런타임 파일 추출: PRoot의 /proc/self/fd 임시 파일 경로를 비활성화합니다.");
        return buildProotCommand(proot, root, nativeDir, filesDir, false, null);
    }

    private List<String> buildProotCommand(File proot, File root, File nativeDir, File filesDir,
                                           boolean bindProc, String uidAndGid) {
        ArrayList<String> command = new ArrayList<>();
        command.add(proot.getAbsolutePath());
        if (uidAndGid == null) {
            command.add("-0");
        } else {
            Collections.addAll(command, "-i", uidAndGid);
        }
        Collections.addAll(command,
                "-r", root.getAbsolutePath(),
                "-b", "/dev");
        if (bindProc) Collections.addAll(command, "-b", "/proc");
        Collections.addAll(command,
                "-b", "/sys",
                "-b", nativeDir.getAbsolutePath() + ":/bin_host",
                "-b", filesDir.getAbsolutePath() + ":/host");
        return command;
    }

    private void createPcmFifo(File proot, File root, File nativeDir, File filesDir, File fifo)
            throws Exception {
        if (fifo.exists() && !fifo.delete()) {
            throw new IOException("기존 PCM 파이프를 지울 수 없습니다: " + fifo.getAbsolutePath());
        }
        appendLog("PCM FIFO 생성 시도: " + fifo.getAbsolutePath());

        if (android.os.Build.VERSION.SDK_INT >= 21 && Api21Fifo.tryCreate(this, fifo)) {
            return;
        }

        if (soloistMode && android.os.Build.VERSION.SDK_INT < 29 && !isArm64Runtime(nativeDir)) {
            File loader = new File(root, "lib/ld-musl-armhf.so.1");
            File busybox = new File(root, "bin/busybox");
            if (!loader.isFile() || !busybox.isFile()) {
                throw new IOException("PCM FIFO 생성에 필요한 ARM32 musl 로더 또는 BusyBox가 없습니다.");
            }
            ProcessBuilder direct = new ProcessBuilder(loader.getAbsolutePath(), busybox.getAbsolutePath(),
                    "mkfifo", "-m", "600", fifo.getAbsolutePath()).redirectErrorStream(true);
            direct.environment().remove("LD_PRELOAD");
            direct.environment().put("LD_LIBRARY_PATH", new File(root, "lib").getAbsolutePath()
                    + ":" + new File(root, "usr/lib").getAbsolutePath());
            Process setup = direct.start();
            String details = readProcessOutput(setup);
            int result = setup.waitFor();
            if (result != 0 || !fifo.exists()) {
                throw new IOException("ARM32 BusyBox mkfifo 실패 (종료 코드 " + result + ")"
                        + (details.length() == 0 ? "" : ": " + details));
            }
            appendLog("ARM32 BusyBox로 PCM FIFO를 만들었습니다.");
            return;
        }

        List<String> command = prootCommand(proot, root, nativeDir, filesDir);
        Collections.addAll(command, "/bin/busybox", "mkfifo", "/host/pcm.fifo");
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        configureProotEnvironment(builder, nativeDir, proot);
        builder.environment().put("HOME", "/root");
        Process setup = builder.start();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputStream outputStream = setup.getInputStream();
        byte[] bytes = new byte[1024];
        int count;
        while ((count = outputStream.read(bytes)) != -1) output.write(bytes, 0, count);
        int result = setup.waitFor();
        String details = output.toString("UTF-8").trim();
        appendLog("PRoot mkfifo 종료 코드: " + result
                + (details.length() == 0 ? "" : " · 출력: " + details));
        if (result != 0 || !fifo.exists()) {
            throw new IOException("PRoot mkfifo 실패 (종료 코드 " + result + ")"
                    + (details.length() == 0 ? "" : ": " + details));
        }
        appendLog("PRoot로 PCM FIFO를 만들었습니다.");
    }

    private void startPcmPipeline(File fifo, int sampleRate, int prefillBytes) {
        // The reader and writer run continuously. Reuse a fixed block pool so Dalvik/ART
        // does not allocate ~5 MiB of short-lived byte arrays per second during playback.
        ArrayBlockingQueue<PcmChunk> ready = new ArrayBlockingQueue<>(PCM_QUEUE_CHUNK_COUNT);
        ArrayBlockingQueue<PcmChunk> free = new ArrayBlockingQueue<>(PCM_QUEUE_CHUNK_COUNT);
        for (int index = 0; index < PCM_QUEUE_CHUNK_COUNT; index++) {
            free.add(new PcmChunk());
        }
        pcmReadyQueue = ready;
        pcmFreeQueue = free;
        PlaybackEqualizer equalizer = new PlaybackEqualizer(sampleRate);
        pcmWriter = new Thread(() -> writePcmToAudioTrack(ready, free, equalizer, prefillBytes),
                "SpotifyPcmAudioTrack");
        pcmWriter.setDaemon(true);
        pcmWriter.start();
        pcmReader = new Thread(() -> readPcmFromFifo(fifo, ready, free), "SpotifyPcmFifoReader");
        pcmReader.setDaemon(true);
        pcmReader.start();
        appendLog("PCM FIFO와 AudioTrack 사이에 고정 완충 큐를 준비했습니다."
                + (prefillBytes > 0 ? " 구형 ARM64 출력은 약 250ms를 먼저 채웁니다." : ""));
    }

    private void readPcmFromFifo(File fifo, ArrayBlockingQueue<PcmChunk> ready,
                                 ArrayBlockingQueue<PcmChunk> free) {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
        byte[] buffer = new byte[PCM_CHUNK_BYTES];
        int pending = 0;
        boolean receivedAudio = false;
        boolean loggedFirstPcm = false;
        long nextStallLogAt = 0L;
        long nextQueueWaitLogAt = 0L;
        try {
            InputStream input = new BufferedInputStream(new FileInputStream(fifo), PCM_CHUNK_BYTES * 2);
            try {
                while (running) {
                    boolean playingAtReadStart = !soloistMode || playbackNotification.isPlaying();
                    long readStartedAt = android.os.SystemClock.elapsedRealtime();
                    int count = input.read(buffer, pending, buffer.length - pending);
                    if (count == -1) break;
                    long now = android.os.SystemClock.elapsedRealtime();
                    long readWaitMs = now - readStartedAt;
                    if (receivedAudio && playingAtReadStart && (!soloistMode || playbackNotification.isPlaying())
                            && readWaitMs >= 1500L && now >= nextStallLogAt) {
                        appendLog("재생 중 PCM 공급 정체: FIFO 읽기 대기 " + readWaitMs + "ms");
                        nextStallLogAt = now + 5000L;
                    }
                    if (count > 0) receivedAudio = true;
                    int available = pending + count;
                    int aligned = available & ~3;
                    if (aligned > 0) {
                        if (!loggedFirstPcm) {
                            loggedFirstPcm = true;
                            appendLog("PulseAudio에서 PCM 공급을 시작했습니다.");
                        }
                        long queueStartedAt = android.os.SystemClock.elapsedRealtime();
                        PcmChunk chunk = free.take();
                        long queueWaitMs = android.os.SystemClock.elapsedRealtime() - queueStartedAt;
                        try {
                            System.arraycopy(buffer, 0, chunk.data, 0, aligned);
                            chunk.length = aligned;
                            ready.put(chunk);
                            chunk = null;
                        } finally {
                            // Return an unqueued block if stopping interrupted this transfer.
                            if (chunk != null) {
                                chunk.length = 0;
                                free.offer(chunk);
                            }
                        }
                        now = android.os.SystemClock.elapsedRealtime();
                        if (queueWaitMs >= 1000L && now >= nextQueueWaitLogAt) {
                            appendLog("PCM 완충 큐가 모두 사용되어 FIFO 읽기를 " + queueWaitMs
                                    + "ms 대기했습니다.");
                            nextQueueWaitLogAt = now + 5000L;
                        }
                    }
                    pending = available - aligned;
                    if (pending > 0) System.arraycopy(buffer, aligned, buffer, 0, pending);
                }
            } finally {
                input.close();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception error) {
            if (running) {
                Log.e(TAG, "PCM FIFO reader stopped", error);
                appendLog("PCM FIFO 읽기 오류: " + Log.getStackTraceString(error));
            }
        }
    }

    private void writePcmToAudioTrack(ArrayBlockingQueue<PcmChunk> ready,
                                      ArrayBlockingQueue<PcmChunk> free,
                                      PlaybackEqualizer equalizer, int prefillBytes) {
        // This is the Android hardware-audio hand-off thread. Keep it at audio priority;
        // it is safe on API 14+ and avoids competing with log/metadata work on old cores.
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
        int lastUnderrunCount = 0;
        boolean loggedFirstWrite = false;
        long nextUnderrunCheckAt = 0L;
        long nextWriteStallLogAt = 0L;
        long submittedBytes = 0L;
        long lastWriteAt = 0L;
        int bytesToPrefill = prefillBytes;
        try {
            while (running) {
                PcmChunk chunk = ready.take();
                try {
                    AudioTrack track = audioTrack;
                    if (track == null) return;
                    equalizer.process(chunk.data, chunk.length, equalizerSettings);
                    if (prefillBytes > 0 && bytesToPrefill == 0
                            && android.os.SystemClock.elapsedRealtime() - lastWriteAt >= 250L) {
                        // The playback head wraps as an unsigned 32-bit frame counter.
                        long queuedFrames = (submittedBytes / 4 - track.getPlaybackHeadPosition())
                                & 0xffffffffL;
                        if (queuedFrames == 0) {
                            track.pause();
                            bytesToPrefill = prefillBytes;
                        }
                    }
                    if (!loggedFirstWrite && bytesToPrefill == 0
                            && track.getPlayState() != AudioTrack.PLAYSTATE_PLAYING) {
                        track.play();
                    }
                    int offset = 0;
                    while (running && offset < chunk.length) {
                        long writeStartedAt = System.currentTimeMillis();
                        int length = chunk.length - offset;
                        if (DockVisualizer.isCapturingPcm()) {
                            length = Math.min(length, VISUALIZER_WRITE_BYTES);
                        }
                        boolean priming = bytesToPrefill > 0;
                        if (priming) length = Math.min(length, bytesToPrefill);
                        int written = priming && android.os.Build.VERSION.SDK_INT >= 23
                                ? track.write(chunk.data, offset, length, AudioTrack.WRITE_NON_BLOCKING)
                                : track.write(chunk.data, offset, length);
                        long now = System.currentTimeMillis();
                        long writeWaitMs = now - writeStartedAt;
                        if (written < 0 || (written == 0 && !priming)) {
                            throw new IOException("AudioTrack PCM 쓰기 실패: " + written);
                        }
                        if (priming) {
                            bytesToPrefill -= written;
                            // A device with a smaller effective capacity may fill early.
                            if (written < length || bytesToPrefill == 0) {
                                bytesToPrefill = 0;
                                if (!running) return;
                                track.play();
                            }
                        }
                        if (written > 0) DockVisualizer.offerPcm(chunk.data, offset, written);
                        if (prefillBytes > 0) {
                            submittedBytes += written;
                            lastWriteAt = android.os.SystemClock.elapsedRealtime();
                        }
                        if (!loggedFirstWrite && bytesToPrefill == 0 && written > 0) {
                            loggedFirstWrite = true;
                            appendLog("Android AudioTrack에 PCM 출력을 시작했습니다.");
                        }
                        if (writeWaitMs >= 1500L && now >= nextWriteStallLogAt) {
                            appendLog("AudioTrack PCM 쓰기 지연: " + writeWaitMs + "ms · FIFO 완충 큐 "
                                    + ready.size() + "/" + PCM_QUEUE_CHUNK_COUNT);
                            nextWriteStallLogAt = now + 5000L;
                        }
                        offset += written;
                        if (android.os.Build.VERSION.SDK_INT >= 24 && now >= nextUnderrunCheckAt) {
                            int underruns = track.getUnderrunCount();
                            if (underruns > lastUnderrunCount) {
                                appendLog("AudioTrack PCM 버퍼 언더런 누계: " + underruns);
                                lastUnderrunCount = underruns;
                            }
                            nextUnderrunCheckAt = now + 10000L;
                        }
                    }
                } finally {
                    chunk.length = 0;
                    free.offer(chunk);
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (Exception error) {
            if (running) {
                Log.e(TAG, "PCM AudioTrack writer stopped", error);
                appendLog("AudioTrack PCM 쓰기 오류: " + Log.getStackTraceString(error));
            }
        }
    }

    private void drainLogs(Process current) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(current.getInputStream(), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                Log.d(TAG, "[go-librespot] " + line);
                appendLog("[go-librespot] " + line);
            }
        } catch (Exception error) {
            if (running) appendLog("go-librespot 로그 읽기 오류: " + error);
        }
    }

    private void watchMetadata(File proot, File root, File nativeDir, File filesDir) {
        String previousTrack = null;
        while (running) {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL("http://127.0.0.1:" + API_PORT + "/status").openConnection();
                connection.setConnectTimeout(1500);
                connection.setReadTimeout(1500);
                connection.setUseCaches(false);
                connection.setRequestProperty("Connection", "close");
                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    String body = readText(connection.getInputStream());
                    JSONObject status = new JSONObject(body);
                    JSONObject track = status.optJSONObject("track");
                    if (track != null) {
                        String title = track.optString("name", "");
                        String artists = join(track.optJSONArray("artist_names"));
                        String album = track.optString("album_name", "");
                        String cover = track.optString("album_cover_url", "");
                        String uri = track.optString("uri", "");
                        String signature = uri + "\n" + title + "\n" + artists + "\n" + album + "\n" + cover;
                        if (!signature.equals(previousTrack)) {
                            previousTrack = signature;
                            postTrack(title, artists, album, cover, null);
                            File artworkFile = downloadArtwork(proot, root, nativeDir, filesDir, cover);
                            if (artworkFile != null && running) {
                                postTrack(title, artists, album, cover, artworkFile);
                            }
                        }
                    }
                }
            } catch (Exception error) {
                Log.v(TAG, "Waiting for playback metadata: " + error.getMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException stop) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void postTrack(String title, String artists, String album, String cover, File artworkFile) {
        Intent update = new Intent(ACTION_UPDATE);
        update.setPackage(getPackageName());
        update.putExtra(EXTRA_TITLE, title);
        update.putExtra(EXTRA_ARTIST, artists);
        update.putExtra(EXTRA_ALBUM, album);
        update.putExtra(EXTRA_COVER, cover);
        if (artworkFile != null) update.putExtra(EXTRA_COVER_FILE, artworkFile.getAbsolutePath());
        sendBroadcast(update);
    }

    private File downloadArtwork(File proot, File root, File nativeDir, File filesDir, String imageUrl) {
        if (imageUrl == null || imageUrl.length() == 0) return null;
        File temporary = new File(filesDir, "cover.tmp");
        File target = new File(filesDir, "cover.jpg");
        try {
            if (temporary.exists()) temporary.delete();
            List<String> command = prootCommand(proot, root, nativeDir, filesDir);
            Collections.addAll(command, "/bin/busybox", "wget", "-q", "-T", "20",
                    "-O", "/host/cover.tmp", imageUrl);
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            configureProotEnvironment(builder, nativeDir, proot);
            builder.environment().put("HOME", "/root");
            builder.environment().put("SSL_CERT_FILE", "/etc/ssl/cert.pem");
            Process download = builder.start();
            artworkProcess = download;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            InputStream stream = download.getInputStream();
            byte[] buffer = new byte[1024];
            int count;
            while ((count = stream.read(buffer)) != -1) output.write(buffer, 0, count);
            int exitCode = download.waitFor();
            if (artworkProcess == download) artworkProcess = null;
            if (exitCode != 0 || !temporary.isFile() || temporary.length() == 0) {
                Log.w(TAG, "Album cover download failed: " + output.toString("UTF-8"));
                return null;
            }
            if (target.exists() && !target.delete()) return null;
            if (!temporary.renameTo(target)) {
                throw new IOException("앨범 커버 파일을 저장할 수 없습니다.");
            }
            return target;
        } catch (Exception error) {
            Log.w(TAG, "Album cover download failed", error);
            return null;
        }
    }

    private String readText(InputStream input) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, "UTF-8"));
        StringBuilder body = new StringBuilder();
        char[] buffer = new char[2048];
        int count;
        while ((count = reader.read(buffer)) != -1) body.append(buffer, 0, count);
        reader.close();
        return body.toString();
    }

    private String join(JSONArray values) throws Exception {
        if (values == null) return "";
        StringBuilder artists = new StringBuilder();
        for (int i = 0; i < values.length(); i++) {
            if (i > 0) artists.append(", ");
            artists.append(values.optString(i, ""));
        }
        return artists.toString();
    }

    private String configuredReceiverName() {
        String name = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                .getString(PREFERENCE_DEVICE_NAME, "Legacy Walkman");
        if (name.trim().length() == 0) return "Legacy Walkman";
        return name.replace('\n', ' ').replace('\r', ' ').trim();
    }

    private String yamlQuoted(String value) {
        return "'" + value.replace("'", "''") + "'";
    }

    private void writeConfig(File config) throws Exception {
        File directory = config.getParentFile();
        if (directory != null && !directory.exists() && !directory.mkdirs()) {
            throw new IOException("go-librespot 설정 디렉터리를 만들 수 없습니다.");
        }
        String content =
                "log_level: info\n" +
                "device_name: " + yamlQuoted(configuredReceiverName()) + "\n" +
                "device_type: speaker\n" +
                "audio_backend: pipe\n" +
                "audio_output_pipe: /host/pcm.fifo\n" +
                "audio_output_pipe_format: s16le\n" +
                "audio_output_pipe_wait_for_reader: true\n" +
                "bitrate: 320\n" +
                "flac_enabled: false\n" +
                "zeroconf_enabled: true\n" +
                "zeroconf_backend: builtin\n" +
                "credentials:\n" +
                "  type: zeroconf\n" +
                "  zeroconf:\n" +
                "    persist_credentials: true\n" +
                "server:\n" +
                "  enabled: true\n" +
                "  address: 127.0.0.1\n" +
                "  port: " + API_PORT + "\n" +
                "  image_size: large\n";
        FileOutputStream output = new FileOutputStream(config);
        try {
            output.write(content.getBytes("UTF-8"));
        } finally {
            output.close();
        }
    }

    @SuppressWarnings("deprecation")
    private File resolveProotBinary(File nativeDir, String runtimeAbi, String libraryName,
                                    boolean allowInstalledHostBinary) throws IOException {
        File installedBinary = new File(nativeDir, libraryName);
        if (allowInstalledHostBinary && installedBinary.isFile()) return installedBinary;

        String apkEntry = "lib/" + runtimeAbi + "/" + libraryName;
        File restoredBinary = new File(getFilesDir(), "runtime-native/" + runtimeAbi + "/" + libraryName);
        if (restoredBinary.isFile() && LegacyFiles.canExecute(restoredBinary)) {
            appendLog("nativeLibraryDir에서 PRoot를 찾지 못해 앱 내부 복구본을 사용합니다.");
            return restoredBinary;
        }

        appendLog("nativeLibraryDir에 " + libraryName + "가 없습니다. APK의 "
                + apkEntry + " 항목을 직접 복구합니다.");
        File parent = restoredBinary.getParentFile();
        if (parent == null || (!parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory())) {
            throw new IOException("PRoot 복구 폴더를 만들 수 없습니다: "
                    + (parent == null ? "(null)" : parent.getAbsolutePath()));
        }

        java.util.zip.ZipFile apk = null;
        try {
            apk = new java.util.zip.ZipFile(getApplicationInfo().sourceDir);
            java.util.zip.ZipEntry entry = apk.getEntry(apkEntry);
            if (entry == null) {
                throw new IOException("APK에 " + apkEntry + "가 없습니다.");
            }
            InputStream input = apk.getInputStream(entry);
            FileOutputStream output = new FileOutputStream(restoredBinary, false);
            try {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                output.getFD().sync();
            } finally {
                try { output.close(); } finally { input.close(); }
            }
        } catch (IOException error) {
            restoredBinary.delete();
            String cpuAbi = android.os.Build.VERSION.SDK_INT < 21
                    ? android.os.Build.CPU_ABI + "/" + android.os.Build.CPU_ABI2
                    : "API " + android.os.Build.VERSION.SDK_INT;
            throw LegacyFiles.ioException("앱에서 PRoot를 찾거나 복구할 수 없습니다. ABI=" + runtimeAbi
                    + ", CPU_ABI=" + cpuAbi + ", nativeLibraryDir="
                    + nativeDir.getAbsolutePath() + ", APK 항목=" + apkEntry + ": "
                    + error.getMessage(), error);
        } finally {
            if (apk != null) {
                try { apk.close(); } catch (IOException ignored) { }
            }
        }

        if (!LegacyFiles.setExecutable(restoredBinary, false) && !LegacyFiles.canExecute(restoredBinary)) {
            restoredBinary.delete();
            throw new IOException("복구한 PRoot 실행 권한을 설정할 수 없습니다: "
                    + restoredBinary.getAbsolutePath());
        }
        appendLog("APK에서 ARM 런타임 PRoot를 앱 전용 폴더로 복구했습니다.");
        return restoredBinary;
    }

    private boolean assetExists(String name) {
        try {
            getAssets().open(name).close();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void installCaBundle(File root) throws Exception {
        File ssl = new File(root, "etc/ssl");
        File certs = new File(ssl, "certs");
        if (!certs.exists() && !certs.mkdirs()) throw new IOException("TLS 인증서 디렉터리를 만들 수 없습니다.");
        copyAsset("cacert.pem", new File(ssl, "cert.pem"));
        copyAsset("cacert.pem", new File(certs, "ca-certificates.crt"));
    }

    private void copyAssetDirectory(String assetDirectory, File targetDirectory) throws Exception {
        String[] names = getAssets().list(assetDirectory);
        if (names == null || names.length == 0) {
            throw new IOException("앱에 포함된 런타임 패키지 폴더가 비어 있거나 없습니다: " + assetDirectory);
        }
        if (!targetDirectory.isDirectory() && !targetDirectory.mkdirs() && !targetDirectory.isDirectory()) {
            throw new IOException("런타임 패키지 폴더를 만들 수 없습니다: " + targetDirectory.getAbsolutePath());
        }
        for (String name : names) {
            String assetName = assetDirectory + "/" + name;
            String[] children = getAssets().list(assetName);
            if (children != null && children.length > 0) {
                throw new IOException("예상하지 못한 하위 런타임 패키지 폴더입니다: " + assetName);
            }
            String targetName = "APKINDEX.tar".equals(name) ? "APKINDEX.tar.gz" : name;
            copyAsset(assetName, new File(targetDirectory, targetName));
        }
    }

    private void copyAsset(String name, File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        InputStream input = getAssets().open(name);
        FileOutputStream output = new FileOutputStream(target);
        try {
            byte[] bytes = new byte[8192];
            int count;
            while ((count = input.read(bytes)) != -1) output.write(bytes, 0, count);
        } finally {
            output.close();
            input.close();
        }
    }

    private boolean isArm64Runtime(File nativeDir) {
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            return Api23Platform.isProcess64Bit();
        }
        String arch = System.getProperty("os.arch", "");
        String libraryPath = nativeDir.getAbsolutePath();
        return libraryPath.contains("arm64")
                || "aarch64".equalsIgnoreCase(arch)
                || "arm64".equalsIgnoreCase(arch);
    }

    private void extractRootfs(File destination, String assetName) throws Exception {
        extractRootfs(destination, assetName, false);
    }

    private void extractRootfs(File destination, String assetName, boolean replaceExisting)
            throws Exception {
        extractRootfs(destination, new BufferedInputStream(getAssets().open(assetName)), replaceExisting);
    }

    private void extractRootfs(File destination, InputStream source) throws Exception {
        extractRootfs(destination, source, false);
    }

    private void extractRootfs(File destination, InputStream source, boolean replaceExisting)
            throws Exception {
        BufferedInputStream asset = new BufferedInputStream(source);
        asset.mark(2);
        int firstByte = asset.read();
        int secondByte = asset.read();
        asset.reset();
        InputStream tarSource = firstByte == 0x1f && secondByte == 0x8b
                ? new GZIPInputStream(asset)
                : asset;
        TarArchiveInputStream tar = new TarArchiveInputStream(tarSource);
        TarArchiveEntry entry;
        byte[] bytes = new byte[8192];
        ArrayList<String[]> hardLinks = new ArrayList<>();
        try {
            while ((entry = tar.getNextTarEntry()) != null) {
                String entryName = entry.getName();
                if (entryName.startsWith("/")) throw new SecurityException("잘못된 rootfs 경로: " + entryName);
                for (String segment : entryName.split("/")) {
                    if ("..".equals(segment)) throw new SecurityException("잘못된 rootfs 경로: " + entryName);
                }
                File output = new File(destination, entryName);
                if (entry.isDirectory()) {
                    if (replaceExisting && fileOrSymlinkExists(output)
                            && (!output.isDirectory() || isSymbolicLink(output))) {
                        deleteRecursively(output);
                    }
                    if (!output.isDirectory() && !output.mkdirs() && !output.isDirectory()) {
                        throw new IOException("rootfs 폴더를 만들 수 없습니다: " + output.getAbsolutePath());
                    }
                    continue;
                }
                if (replaceExisting && fileOrSymlinkExists(output)) {
                    deleteRecursively(output);
                }
                File parent = output.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
                    throw new IOException("rootfs 폴더를 만들 수 없습니다: " + parent.getAbsolutePath());
                }
                if (entry.isSymbolicLink()) {
                    if (android.os.Build.VERSION.SDK_INT >= 21) {
                        Api21FileOps.createSymbolicLink(entry.getLinkName(), output);
                    } else {
                        // Android 4.x does not expose Os.symlink; retain the compatibility path.
                        Process link = new ProcessBuilder("/system/bin/ln", "-s", entry.getLinkName(),
                                output.getAbsolutePath()).redirectErrorStream(true).start();
                        String linkOutput = readProcessOutput(link);
                        if (link.waitFor() != 0) {
                            throw new IOException("rootfs 심볼릭 링크를 만들 수 없습니다: " + entryName
                                    + (linkOutput.length() == 0 ? "" : ": " + linkOutput));
                        }
                    }
                    continue;
                }
                String linkName = entry.getLinkName();
                if (linkName != null && linkName.length() != 0) {
                    if (linkName.startsWith("/")) linkName = linkName.substring(1);
                    for (String segment : linkName.split("/")) {
                        if ("..".equals(segment)) throw new SecurityException("잘못된 rootfs 링크 경로: " + linkName);
                    }
                    hardLinks.add(new String[] {entryName, linkName});
                    continue;
                }
                FileOutputStream file = new FileOutputStream(output);
                try {
                    int read;
                    while ((read = tar.read(bytes)) != -1) file.write(bytes, 0, read);
                } finally {
                    file.close();
                }
                if ((entry.getMode() & 0100) != 0) LegacyFiles.setExecutable(output, false);
            }
        } finally {
            tar.close();
        }
        resolveRootfsHardLinks(destination, hardLinks);
    }

    private void resolveRootfsHardLinks(File root, ArrayList<String[]> pending) throws Exception {
        boolean madeProgress;
        do {
            madeProgress = false;
            for (int i = pending.size() - 1; i >= 0; i--) {
                String[] names = pending.get(i);
                File linkTarget = new File(root, names[1]);
                if (!fileOrSymlinkExists(linkTarget)) continue;

                File output = new File(root, names[0]);
                File parent = output.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
                    throw new IOException("rootfs 하드 링크 폴더를 만들 수 없습니다: " + parent.getAbsolutePath());
                }
                if (fileOrSymlinkExists(output)) deleteRecursively(output);

                boolean linked = false;
                if (android.os.Build.VERSION.SDK_INT >= 21) {
                    try {
                        Api21FileOps.createHardLink(linkTarget, output);
                        linked = true;
                    } catch (IOException ignored) {
                        // Copy regular files below if the filesystem or Android build rejects hard links.
                    }
                } else {
                    try {
                        Process link = new ProcessBuilder("/system/bin/ln",
                                linkTarget.getAbsolutePath(), output.getAbsolutePath())
                                .redirectErrorStream(true).start();
                        readProcessOutput(link);
                        linked = link.waitFor() == 0;
                    } catch (IOException ignored) {
                        // Some older ROMs omit ln. Regular files can still be copied below.
                    }
                }
                if (!linked && !isSymbolicLink(linkTarget) && linkTarget.isFile()) {
                    copyRootfsFile(linkTarget, output);
                    linked = true;
                }
                if (!linked) {
                    throw new IOException("rootfs 하드 링크를 만들 수 없습니다: " + names[0]
                            + " -> " + names[1]);
                }
                pending.remove(i);
                madeProgress = true;
            }
        } while (madeProgress && !pending.isEmpty());

        if (!pending.isEmpty()) {
            String[] unresolved = pending.get(0);
            throw new IOException("rootfs 하드 링크 대상이 없습니다: "
                    + unresolved[0] + " -> " + unresolved[1]);
        }
    }

    private boolean fileOrSymlinkExists(File file) throws IOException {
        if (file.exists()) return true;
        if (android.os.Build.VERSION.SDK_INT >= 21) return Api21FileOps.isSymbolicLink(file);
        return !file.getCanonicalPath().equals(file.getAbsolutePath());
    }

    private boolean isSymbolicLink(File file) throws IOException {
        if (android.os.Build.VERSION.SDK_INT >= 21) return Api21FileOps.isSymbolicLink(file);
        return file.exists() && !file.getCanonicalPath().equals(file.getAbsolutePath());
    }

    private void copyRootfsFile(File source, File target) throws IOException {
        FileInputStream input = new FileInputStream(source);
        FileOutputStream output = new FileOutputStream(target, false);
        try {
            byte[] bytes = new byte[8192];
            int count;
            while ((count = input.read(bytes)) != -1) output.write(bytes, 0, count);
        } finally {
            output.close();
            input.close();
        }
        if (LegacyFiles.canExecute(source) && !LegacyFiles.setExecutable(target, false) && !LegacyFiles.canExecute(target)) {
            throw new IOException("rootfs 하드 링크 파일의 실행 권한을 설정할 수 없습니다: " + target.getAbsolutePath());
        }
    }

    private static final class NetworkState {
        final String route;
        final boolean validated;

        NetworkState(String route, boolean validated) {
            this.route = route;
            this.validated = validated;
        }

        boolean sameRoute(NetworkState other) {
            return route == null ? other.route == null : route.equals(other.route);
        }

        boolean isUsableAfter(NetworkState previous) {
            return route != null && (previous == null || !previous.validated
                    || !sameRoute(previous) || validated);
        }
    }

    @SuppressWarnings("deprecation")
    private NetworkState readNetworkState() {
        android.net.ConnectivityManager manager = (android.net.ConnectivityManager)
                getSystemService(CONNECTIVITY_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= 23) return readActiveNetwork(manager);
        android.net.NetworkInfo info = manager == null ? null : manager.getActiveNetworkInfo();
        if (info == null || !info.isConnected()) return new NetworkState(null, false);
        String route = Integer.toString(info.getType());
        if (info.getType() == android.net.ConnectivityManager.TYPE_WIFI) {
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            DhcpInfo dhcp = wifi == null ? null : wifi.getDhcpInfo();
            if (dhcp != null) route += "/" + dhcp.ipAddress + "/" + dhcp.gateway
                    + "/" + dhcp.dns1 + "/" + dhcp.dns2;
        }
        return new NetworkState(route, false);
    }

    @android.annotation.TargetApi(23)
    private static NetworkState readActiveNetwork(android.net.ConnectivityManager manager) {
        android.net.Network network = manager == null ? null : manager.getActiveNetwork();
        if (network == null) return new NetworkState(null, false);
        android.net.LinkProperties link = manager.getLinkProperties(network);
        android.net.NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
        if (link == null || capabilities == null) return new NetworkState(null, false);
        boolean validated =
                capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        String route = network + "/" + link.getInterfaceName()
                + "/" + link.getLinkAddresses() + "/" + link.getDnsServers();
        return new NetworkState(route, validated);
    }

    private void setupDns(File root) throws Exception {
        StringBuilder resolvers = new StringBuilder();
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            appendActiveNetworkResolvers(this, resolvers);
        }
        if (resolvers.length() == 0) {
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            DhcpInfo dhcp = wifi == null ? null : wifi.getDhcpInfo();
            if (dhcp != null) {
                appendResolver(resolvers, dhcp.dns1);
                appendResolver(resolvers, dhcp.dns2);
            }
        }
        if (resolvers.length() == 0) resolvers.append("nameserver 1.1.1.1\nnameserver 8.8.8.8\n");
        File etc = new File(root, "etc");
        if (!etc.exists()) etc.mkdirs();
        File resolver = new File(etc, "resolv.conf");
        boolean resolverIsLink = android.os.Build.VERSION.SDK_INT >= 21
                ? Api21FileOps.isSymbolicLink(resolver)
                : resolver.exists() && !resolver.getCanonicalPath().equals(resolver.getAbsolutePath());
        if (resolverIsLink && !resolver.delete()) {
            throw new IOException("DNS 설정 심볼릭 링크를 교체할 수 없습니다: " + resolver.getAbsolutePath());
        }
        FileOutputStream output = new FileOutputStream(resolver);
        try {
            output.write(resolvers.toString().getBytes("UTF-8"));
        } finally {
            output.close();
        }
    }

    @android.annotation.TargetApi(23)
    private static void appendActiveNetworkResolvers(Context context, StringBuilder resolvers) {
        android.net.ConnectivityManager manager = (android.net.ConnectivityManager)
                context.getSystemService(CONNECTIVITY_SERVICE);
        if (manager == null) return;
        android.net.Network network = manager.getActiveNetwork();
        if (network == null) return;
        android.net.LinkProperties properties = manager.getLinkProperties(network);
        if (properties == null) return;
        for (java.net.InetAddress address : properties.getDnsServers()) {
            resolvers.append("nameserver ").append(address.getHostAddress()).append('\n');
        }
    }

    @SuppressWarnings("deprecation")
    private void appendResolver(StringBuilder resolvers, int address) {
        if (address == 0) return;
        String ip = android.text.format.Formatter.formatIpAddress(address);
        if (ip != null && ip.length() > 0) resolvers.append("nameserver ").append(ip).append('\n');
    }

    private void resetRootfsDirectory(File root) throws IOException {
        boolean symbolicLink = android.os.Build.VERSION.SDK_INT >= 21
                ? Api21FileOps.isSymbolicLink(root)
                : root.exists() && !root.getCanonicalPath().equals(root.getAbsolutePath());
        if (symbolicLink || (root.exists() && !root.isDirectory())) deleteRecursively(root);
        if (!root.exists() && !root.mkdirs() && !root.isDirectory()) {
            throw new IOException("Alpine rootfs 디렉터리를 만들 수 없습니다: " + root.getAbsolutePath());
        }
        File[] children = root.listFiles();
        if (children == null) throw new IOException("Alpine rootfs 내용을 읽을 수 없습니다: " + root.getAbsolutePath());
        for (File child : children) deleteRecursively(child);
    }

    private void deleteRecursively(File file) throws IOException {
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            Api21FileOps.deleteRecursively(file);
            return;
        }
        if (!file.exists()) {
            file.delete();
            return;
        }
        boolean symbolicLink = !file.getCanonicalPath().equals(file.getAbsolutePath());
        if (!symbolicLink && file.isDirectory()) {
            File[] children = file.listFiles();
            if (children == null) throw new IOException("임시 런타임 폴더를 읽을 수 없습니다: " + file.getAbsolutePath());
            for (File child : children) deleteRecursively(child);
        }
        if (!file.delete()) throw new IOException("임시 런타임 파일을 지울 수 없습니다: " + file.getAbsolutePath());
    }

    private void acquireLocks() {
        PowerManager power = (PowerManager) getSystemService(POWER_SERVICE);
        if (power != null) {
            wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "LegacyConnect:Wake");
            wakeLock.acquire();
        }
        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        if (wifi != null) {
            wifiLock = wifi.createWifiLock(WifiManager.WIFI_MODE_FULL, "LegacyConnect:Wifi");
            wifiLock.acquire();
            multicastLock = wifi.createMulticastLock("LegacyConnect:mDNS");
            multicastLock.setReferenceCounted(false);
            multicastLock.acquire();
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private static final class Api16Notifications {
        static Notification build(Notification.Builder builder) {
            return builder.build();
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private static final class Api23Platform {
        static boolean isProcess64Bit() {
            return android.os.Process.is64Bit();
        }

        static int addImmutablePendingIntentFlag(int flags) {
            return flags | PendingIntent.FLAG_IMMUTABLE;
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private static final class Api26Notifications {
        static void ensureChannel(Context context, String channelId) {
            NotificationManager manager = (NotificationManager)
                    context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null) return;
            String label = AppLanguage.resources(context).getString(R.string.playback_channel);
            NotificationChannel channel = manager.getNotificationChannel(channelId);
            if (channel == null) {
                manager.createNotificationChannel(new NotificationChannel(
                        channelId, label, NotificationManager.IMPORTANCE_LOW));
            } else if (!label.contentEquals(channel.getName())) {
                channel.setName(label);
                manager.createNotificationChannel(channel);
            }
        }

        static Notification.Builder createBuilder(Context context, String channelId) {
            return new Notification.Builder(context, channelId);
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private static final class Api21FileOps {
        static void createSymbolicLink(String linkTarget, File output) throws IOException {
            try {
                android.system.Os.symlink(linkTarget, output.getAbsolutePath());
            } catch (android.system.ErrnoException error) {
                throw LegacyFiles.ioException("rootfs 심볼릭 링크 오류: " + output.getAbsolutePath()
                        + " (errno=" + error.errno + "): " + error.getMessage(), error);
            }
        }

        static boolean isSymbolicLink(File file) throws IOException {
            try {
                return android.system.OsConstants.S_ISLNK(
                        android.system.Os.lstat(file.getAbsolutePath()).st_mode);
            } catch (android.system.ErrnoException error) {
                if (error.errno == android.system.OsConstants.ENOENT) return false;
                throw LegacyFiles.ioException("rootfs 항목을 확인할 수 없습니다: " + file.getAbsolutePath(), error);
            }
        }

        static void createHardLink(File source, File target) throws IOException {
            try {
                android.system.Os.link(source.getAbsolutePath(), target.getAbsolutePath());
            } catch (android.system.ErrnoException error) {
                throw LegacyFiles.ioException("rootfs 하드 링크 오류 (errno=" + error.errno + "): "
                        + error.getMessage(), error);
            }
        }

        static void deleteRecursively(File file) throws IOException {
            String path = file.getAbsolutePath();
            android.system.StructStat stat;
            try {
                stat = android.system.Os.lstat(path);
            } catch (android.system.ErrnoException error) {
                if (error.errno == android.system.OsConstants.ENOENT) return;
                throw LegacyFiles.ioException("rootfs 항목을 확인할 수 없습니다: " + path, error);
            }

            if (android.system.OsConstants.S_ISDIR(stat.st_mode)) {
                File[] children = file.listFiles();
                if (children == null) throw new IOException("임시 런타임 폴더를 읽을 수 없습니다: " + path);
                for (File child : children) deleteRecursively(child);
                try {
                    android.system.Os.remove(path);
                } catch (android.system.ErrnoException error) {
                    throw LegacyFiles.ioException("임시 런타임 폴더를 지울 수 없습니다: " + path, error);
                }
            } else {
                try {
                    android.system.Os.remove(path);
                } catch (android.system.ErrnoException error) {
                    if (error.errno != android.system.OsConstants.ENOENT) {
                        throw LegacyFiles.ioException("임시 런타임 파일을 지울 수 없습니다: " + path, error);
                    }
                }
            }
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private static final class Api21Fifo {
        static boolean tryCreate(SpotifyConnectService service, File fifo) throws IOException {
            try {
                android.system.Os.mkfifo(fifo.getAbsolutePath(), Integer.parseInt("600", 8));
                if (!fifo.exists()) {
                    throw new IOException("Os.mkfifo 호출 뒤에도 FIFO가 보이지 않습니다.");
                }
                service.appendLog("Android Os.mkfifo로 PCM FIFO를 만들었습니다.");
                return true;
            } catch (android.system.ErrnoException error) {
                if (fifo.exists()) {
                    service.appendLog("Os.mkfifo 오류 후 FIFO가 확인되어 계속 진행합니다: " + error);
                    return true;
                }
                service.appendLog("Android Os.mkfifo 실패 (errno=" + error.errno + "): "
                        + error.getMessage() + " · PRoot 방식으로 재시도합니다.");
                return false;
            }
        }
    }

    public static String readLogs(Context context) {
        synchronized (LOG_LOCK) {
            return context.getSharedPreferences(LOG_PREFERENCES_NAME, Context.MODE_PRIVATE)
                    .getString(LOG_PREFERENCES_KEY, "");
        }
    }

    static String remoteVolumeUrl() {
        SpotifyConnectService service = instance;
        if (service == null || !service.running) return null;
        RemoteVolumeServer server = service.remoteVolume;
        return server != null && server.isOpen() ? server.url() : null;
    }

    static int remoteVolumePort(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                .getInt(PREFERENCE_REMOTE_VOLUME_PORT, 0);
    }

    static RemoteVolumeServer.Pairing remoteVolumePairing() {
        SpotifyConnectService service = instance;
        RemoteVolumeServer server = service == null ? null : service.remoteVolume;
        return server == null ? null : server.pendingPairing();
    }

    static void resolveRemoteVolumePairing(RemoteVolumeServer.Pairing request, boolean approved) {
        SpotifyConnectService service = instance;
        RemoteVolumeServer server = service == null ? null : service.remoteVolume;
        if (server != null) server.resolvePairing(request, approved);
    }

    static String enableRemoteVolume(int port) throws IOException {
        SpotifyConnectService service = instance;
        return service == null ? null : service.startRemoteVolume(port);
    }

    static void disableRemoteVolume() {
        SpotifyConnectService service = instance;
        if (service != null) service.stopRemoteVolume();
    }

    private synchronized String startRemoteVolume(int port) throws IOException {
        if (!running || sleepStopping) return null;
        if (port < 0 || port > 65535) throw new IllegalArgumentException("Invalid remote volume port");
        InetAddress address = remoteVolumeAddress();
        if (address == null) return null;
        RemoteVolumeServer previous = remoteVolume;
        if (previous != null && previous.matches(address, port)
                && (port != 0 || remoteVolumePort(this) == 0)) {
            rememberRemoteVolumePort(port);
            return previous.url();
        }

        AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (audio == null) return null;
        RemoteVolumeServer next = new RemoteVolumeServer(address, port, readRaw(R.raw.remote_volume),
                readRaw(R.raw.remote_volume_script), level -> remoteVolumeState(audio, level),
                this::notifyRemoteVolumeChanged);
        try {
            next.start();
        } catch (RuntimeException error) {
            next.close();
            throw error;
        }
        remoteVolume = next;
        if (previous != null) previous.close();
        rememberRemoteVolumePort(port);
        notifyRemoteVolumeChanged();
        return next.url();
    }

    private void rememberRemoteVolumePort(int port) {
        if (remoteVolumePort(this) != port) {
            LegacyPreferences.apply(audioPreferences.edit().putInt(PREFERENCE_REMOTE_VOLUME_PORT, port));
        }
    }

    private synchronized void stopRemoteVolume() {
        if (remoteVolume != null) {
            remoteVolume.close();
            remoteVolume = null;
            notifyRemoteVolumeChanged();
        }
    }

    private void notifyRemoteVolumeChanged() {
        sendBroadcast(new Intent(ACTION_UPDATE).setPackage(getPackageName())
                .putExtra(EXTRA_REMOTE_VOLUME_CHANGED, true));
    }

    @SuppressWarnings("deprecation")
    private InetAddress remoteVolumeAddress() throws IOException {
        android.net.ConnectivityManager manager = (android.net.ConnectivityManager)
                getSystemService(CONNECTIVITY_SERVICE);
        if (manager == null) return null;
        if (android.os.Build.VERSION.SDK_INT >= 21) return Api21VolumeNetwork.findAddress(manager);

        android.net.NetworkInfo wifiNetwork =
                manager.getNetworkInfo(android.net.ConnectivityManager.TYPE_WIFI);
        if (wifiNetwork == null || !wifiNetwork.isConnected()) return null;
        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        DhcpInfo dhcp = wifi == null ? null : wifi.getDhcpInfo();
        if (dhcp == null) return null;
        int ip = dhcp.ipAddress;
        InetAddress address = InetAddress.getByAddress(new byte[]{
                (byte) ip, (byte) (ip >>> 8), (byte) (ip >>> 16), (byte) (ip >>> 24)
        });
        return address.isSiteLocalAddress() ? address : null;
    }

    private byte[] readRaw(int resource) throws IOException {
        InputStream input = getResources().openRawResource(resource);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[2048];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return output.toByteArray();
        } finally {
            input.close();
        }
    }

    private String remoteVolumeState(AudioManager audio, Integer level) {
        if (!running || sleepStopping || !playbackNotification.hasActivePlayback()) return null;
        int stream = AudioManager.STREAM_MUSIC;
        int min = android.os.Build.VERSION.SDK_INT >= 28 ? Api28Volume.minimum(audio) : 0;
        int max = audio.getStreamMaxVolume(stream);
        boolean fixed = android.os.Build.VERSION.SDK_INT >= 21 && Api21VolumeNetwork.isFixed(audio);
        if (level != null) {
            if (level < min || level > max) throw new IllegalArgumentException("Volume out of range");
            if (!fixed) audio.setStreamVolume(stream, level, 0);
        }
        return "{\"min\":" + min + ",\"max\":" + max + ",\"level\":"
                + audio.getStreamVolume(stream) + ",\"fixed\":" + fixed + "}";
    }

    @android.annotation.TargetApi(21)
    private static final class Api21VolumeNetwork {
        static InetAddress findAddress(android.net.ConnectivityManager manager) {
            for (android.net.Network network : manager.getAllNetworks()) {
                android.net.NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
                if (capabilities == null || !(capabilities.hasTransport(
                        android.net.NetworkCapabilities.TRANSPORT_WIFI) || capabilities.hasTransport(
                        android.net.NetworkCapabilities.TRANSPORT_ETHERNET))) continue;
                android.net.LinkProperties properties = manager.getLinkProperties(network);
                if (properties == null) continue;
                for (android.net.LinkAddress link : properties.getLinkAddresses()) {
                    InetAddress address = link.getAddress();
                    if (address instanceof Inet4Address && address.isSiteLocalAddress()) return address;
                }
            }
            return null;
        }

        static boolean isFixed(AudioManager audio) {
            return audio.isVolumeFixed();
        }
    }

    @android.annotation.TargetApi(28)
    private static final class Api28Volume {
        static int minimum(AudioManager audio) {
            return audio.getStreamMinVolume(AudioManager.STREAM_MUSIC);
        }
    }

    static boolean setReceiverSleepTimer(long deadline, boolean wallClock) {
        SpotifyConnectService service = instance;
        if (service == null || !service.running || service.sleepStopping) return false;
        if (deadline == 0L) {
            service.clearSleepTimer();
            return true;
        }
        service.sleepDeadline = deadline;
        service.sleepWallClock = wallClock;
        LegacyPreferences.apply(service.audioPreferences.edit().putLong(SLEEP_DEADLINE, deadline)
                .putBoolean(SLEEP_WALL_CLOCK, wallClock));
        service.armSleepTimer();
        return true;
    }

    static long receiverSleepEndTime() {
        SpotifyConnectService service = instance;
        if (service == null || !service.running || service.sleepDeadline == 0L || service.sleepStopping) {
            return 0L;
        }
        return service.sleepWallClock ? service.sleepDeadline
                : System.currentTimeMillis() + service.sleepRemainingMs();
    }

    private long sleepRemainingMs() {
        return sleepDeadline - (sleepWallClock
                ? System.currentTimeMillis() : android.os.SystemClock.elapsedRealtime());
    }

    private PendingIntent sleepAlarmIntent() {
        int flags = android.os.Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        return PendingIntent.getBroadcast(this, 0, new Intent(this, SleepTimerAlarmReceiver.class), flags);
    }

    @android.annotation.SuppressLint("ScheduleExactAlarm")
    private void armSleepTimer() {
        sleepHandler.removeCallbacks(sleepExpiry);
        sleepHandler.postDelayed(sleepExpiry, Math.max(0L, sleepRemainingMs()));

        android.app.AlarmManager alarms = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent alarm = sleepAlarmIntent();
        int type = sleepWallClock ? android.app.AlarmManager.RTC_WAKEUP
                : android.app.AlarmManager.ELAPSED_REALTIME_WAKEUP;
        int api = android.os.Build.VERSION.SDK_INT;
        // Android 12+ uses an inexact wakeup backup; the foreground handler remains the primary timer.
        if (api >= 31) {
            alarms.setAndAllowWhileIdle(type, sleepDeadline, alarm);
        } else if (api >= 23) {
            alarms.setExactAndAllowWhileIdle(type, sleepDeadline, alarm);
        } else if (api >= 19) {
            alarms.setExact(type, sleepDeadline, alarm);
        } else {
            alarms.set(type, sleepDeadline, alarm);
        }
    }

    private void clearSleepTimer() {
        sleepDeadline = 0L;
        LegacyPreferences.apply(audioPreferences.edit().remove(SLEEP_DEADLINE).remove(SLEEP_WALL_CLOCK));
        sleepHandler.removeCallbacks(sleepExpiry);
        android.app.AlarmManager alarms = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarms != null) alarms.cancel(sleepAlarmIntent());
    }

    private void checkSleepTimer() {
        if (!running || sleepDeadline == 0L || sleepStopping) return;
        long remaining = sleepRemainingMs();
        if (remaining > 0L) {
            // An alarm queued before a clock change or reschedule can still be delivered.
            sleepHandler.removeCallbacks(sleepExpiry);
            sleepHandler.postDelayed(sleepExpiry, remaining);
            return;
        }
        sleepStopping = true;
        sleepHandler.removeCallbacks(sleepExpiry);
        // Keep the expired deadline until onDestroy so a system restart also shuts down.
        appendLog("종료 타이머가 끝나 Soloist 리시버를 중지합니다.");
        if (playbackNotification.send(SoloistPlaybackNotification.PAUSE)) {
            // Give the WebSocket a short window to deliver pause before closing the receiver.
            sleepHandler.postDelayed(sleepShutdown, 500L);
        } else {
            stopSelf();
        }
    }

    public static final class SleepTimerAlarmReceiver extends android.content.BroadcastReceiver {
        @Override public void onReceive(Context context, Intent intent) {
            SpotifyConnectService service = instance;
            if (service != null) service.checkSleepTimer();
        }
    }

    void soloistAuthenticated() {
        restoringSoloistSession = false;
    }

    static boolean isRestoringSoloistSession() {
        SpotifyConnectService service = instance;
        return service != null && service.running && service.restoringSoloistSession;
    }

    static boolean hasRunningReceiver() {
        SpotifyConnectService service = instance;
        return service != null && service.isReceiverRunning();
    }

    boolean isReceiverRunning() {
        return running;
    }

    int savedSpotifyVolume() {
        int volume = audioPreferences.getInt(PREFERENCE_SPOTIFY_VOLUME, -1);
        return volume >= 0 && volume <= 100 ? volume : -1;
    }

    void rememberSpotifyVolume(int volume) {
        if (volume >= 0 && volume <= 100 && volume != savedSpotifyVolume()) {
            LegacyPreferences.apply(audioPreferences.edit().putInt(PREFERENCE_SPOTIFY_VOLUME, volume));
        }
    }

    static void refreshLanguage() {
        SpotifyConnectService service = instance;
        if (service == null || !service.running) return;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            Api26Notifications.ensureChannel(service, NOTIFICATION_CHANNEL_ID);
        }
        service.refreshPlaybackNotification();
    }

    void refreshPlaybackNotification() {
        if (!running) return;
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(1001, makeNotification());
    }

    PendingIntent playbackAction(String command) {
        Intent action = new Intent(this, SpotifyConnectService.class)
                .setAction(PLAYBACK_ACTION_PREFIX + command);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            flags = Api23Platform.addImmutablePendingIntentFlag(flags);
        }
        return PendingIntent.getService(this, 0, action, flags);
    }

    public static void clearLogs(Context context) {
        synchronized (LOG_LOCK) {
            LegacyPreferences.apply(context.getSharedPreferences(LOG_PREFERENCES_NAME, Context.MODE_PRIVATE)
                    .edit().remove(LOG_PREFERENCES_KEY));
        }
    }

    private void appendLog(String message) {
        String timestamp = android.text.format.DateFormat.format("HH:mm:ss", System.currentTimeMillis()).toString();
        String entry = timestamp + "  " + message;
        String snapshot;
        synchronized (LOG_LOCK) {
            SharedPreferences preferences = getSharedPreferences(LOG_PREFERENCES_NAME, MODE_PRIVATE);
            String previous = preferences.getString(LOG_PREFERENCES_KEY, "");
            snapshot = previous.length() == 0 ? entry : previous + "\n" + entry;
            if (snapshot.length() > MAX_LOG_CHARACTERS) {
                int start = snapshot.indexOf('\n', snapshot.length() - MAX_LOG_CHARACTERS);
                snapshot = start >= 0
                        ? snapshot.substring(start + 1)
                        : snapshot.substring(snapshot.length() - MAX_LOG_CHARACTERS);
            }
            LegacyPreferences.apply(preferences.edit().putString(LOG_PREFERENCES_KEY, snapshot));
        }
        Log.i(TAG, entry);
        Intent update = new Intent(ACTION_UPDATE);
        update.setPackage(getPackageName());
        update.putExtra(EXTRA_LOG, snapshot);
        sendBroadcast(update);
    }

    private String tr(int message, Object... args) {
        android.content.res.Resources strings = AppLanguage.resources(this);
        return args.length == 0 ? strings.getString(message) : strings.getString(message, args);
    }

    private void postState(String message, boolean active) {
        Intent update = new Intent(ACTION_UPDATE);
        update.setPackage(getPackageName());
        update.putExtra(EXTRA_STATE, message);
        update.putExtra(EXTRA_RUNNING, active);
        sendBroadcast(update);
    }

    private synchronized void stopReceiverResources() {
        running = false;
        stopRemoteVolume();
        playbackNotification.stop();
        Process current = process;
        process = null;
        if (current != null) current.destroy();
        Process artwork = artworkProcess;
        artworkProcess = null;
        if (artwork != null) artwork.destroy();
        Process pulse = pulseAudioProcess;
        pulseAudioProcess = null;
        if (pulse != null) pulse.destroy();
        wakePcmReader();
        AudioTrack track = audioTrack;
        audioTrack = null;
        if (track != null) {
            try { track.stop(); } catch (Exception ignored) { }
            track.release();
        }
        releaseLocks();
        stopForeground(true);
    }

    private void wakePcmReader() {
        File fifo = pcmFifo;
        Thread reader = pcmReader;
        Thread writer = pcmWriter;
        if (reader != null) reader.interrupt();
        if (writer != null) writer.interrupt();
        if (fifo == null || !fifo.exists() || reader == null || !reader.isAlive()) return;
        Thread wake = new Thread(() -> {
            try {
                FileOutputStream output = new FileOutputStream(fifo);
                output.close();
            } catch (Exception ignored) { }
        }, "SpotifyPcmReaderWake");
        wake.setDaemon(true);
        wake.start();
    }

    private void releaseLocks() {
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        if (wifiLock != null && wifiLock.isHeld()) wifiLock.release();
        if (multicastLock != null && multicastLock.isHeld()) multicastLock.release();
        wakeLock = null;
        wifiLock = null;
        multicastLock = null;
    }

    @Override public void onDestroy() {
        audioPreferences.unregisterOnSharedPreferenceChangeListener(equalizerListener);
        clearSleepTimer();
        sleepHandler.removeCallbacks(sleepShutdown);
        boolean wasRunning = running;
        stopReceiverResources();
        if (worker != null) worker.interrupt();
        if (instance == this) instance = null;
        if (wasRunning) postState(tr(R.string.stopped), false);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) {
        return null;
    }
}
