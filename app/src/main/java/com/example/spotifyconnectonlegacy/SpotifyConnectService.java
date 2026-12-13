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
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
    public static final String PREFERENCES_NAME = "receiver_settings";
    public static final String PREFERENCE_DEVICE_NAME = "receiver_name";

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
    private static final Object LOG_LOCK = new Object();
    private volatile boolean running;
    private volatile Process process;
    private volatile Process artworkProcess;
    private volatile Process pulseAudioProcess;
    private volatile boolean soloistMode;
    private volatile String soloistApiKey;
    private volatile AudioTrack audioTrack;
    private volatile Thread pcmReader;
    private volatile File pcmFifo;
    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;
    private WifiManager.MulticastLock multicastLock;
    private Thread worker;

    @Override public void onCreate() {
        super.onCreate();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || !ACTION_START_SOLOIST.equals(intent.getAction())) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        soloistMode = true;
        soloistApiKey = intent.getStringExtra(EXTRA_API_KEY);
        if (!running) {
            running = true;
            try {
                startForeground(1001, makeNotification());
                acquireLocks();
                worker = new Thread(this::runReceiver, "SpotifySoloistReceiver");
                worker.start();
            } catch (RuntimeException | LinkageError error) {
                running = false;
                Log.e(TAG, "Receiver service initialization failed", error);
                appendLog("리시버 서비스 초기화 오류:\n" + Log.getStackTraceString(error));
                postState("리시버 시작 실패: " + error, false);
                stopReceiverResources();
                stopSelf(startId);
            }
        }
        return START_NOT_STICKY;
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

        Notification.Builder builder = android.os.Build.VERSION.SDK_INT >= 26
                ? Api26Notifications.createBuilder(this, NOTIFICATION_CHANNEL_ID)
                : new Notification.Builder(this);
        builder.setContentTitle("Spotify Connect on Legacy")
                .setContentText("Connect 기기 요청을 기다리는 중")
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentIntent(content);
        return android.os.Build.VERSION.SDK_INT >= 16
                ? Api16Notifications.build(builder)
                : builder.getNotification();
    }

    private void runReceiver() {
        appendLog("리시버 초기화를 시작합니다.");
        try {
            File nativeDir = new File(getApplicationInfo().nativeLibraryDir);
            boolean arm64Runtime = isArm64Runtime(nativeDir);
            String runtimeAbi = arm64Runtime ? "arm64-v8a" : "armeabi-v7a";
            String rootfsAsset = arm64Runtime ? "rootfs-arm64.tar" : "rootfs.tar";
            // Termux PRoot provides Android-compatible network syscall emulation on ARM64.
            // Older Android kernels run it with PRoot seccomp disabled below.
            boolean useAndroidProot = arm64Runtime && android.os.Build.VERSION.SDK_INT >= 26;
            String prootName = useAndroidProot ? "libproot_termux.so" : "libproot.so";
            File proot = resolveProotBinary(nativeDir, runtimeAbi, prootName);
            File librespot = new File(nativeDir, "libgo-librespot.so");
            File root = new File(getFilesDir(), arm64Runtime ? "rootfs-arm64" : "rootfs");
            File marker = new File(root, arm64Runtime ? ".ready-musl-runtime" : ".ready");
            File configDir = new File(getFilesDir(), "go-librespot");
            File config = new File(configDir, "config.yml");

            appendLog("런타임 ABI: " + runtimeAbi);
            appendLog("PRoot 엔진: " + (useAndroidProot
                    ? "Android/Termux 5.1.107.102"
                    : (arm64Runtime ? "정적 호환 PRoot 5.5.0" : "정적 ARM32 PRoot 5.5.0")));
            if (android.os.Build.VERSION.SDK_INT <= 28) {
                appendLog("Android 9 이하 호환: 모든 PRoot 프로세스에서 seccomp 가속을 끕니다.");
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
                runSoloistReceiver(arm64Runtime, proot, root, soloistRoot, nativeDir, getFilesDir());
                return;
            }
            writeConfig(config);
            appendLog("Spotify Connect 표시 이름: " + configuredReceiverName());
            appendLog("Spotify 음질 설정: FLAC 우선 선택 끔, 최대 320 kbps (Very High).");
            verifyProotRuntime(proot, root, nativeDir, getFilesDir());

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

            pcmReader = new Thread(() -> playPcm(pcmFifo), "SpotifyPcmAudioTrack");
            pcmReader.setDaemon(true);
            pcmReader.start();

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

            postState("실행 중 · 같은 Wi-Fi의 Spotify 앱에서 “"
                    + configuredReceiverName() + "”을 선택하세요.", true);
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
                postState("Connect 리시버가 종료되었습니다. 로그를 확인해 주세요. (코드 "
                        + exitCode + exitDetail + ")", false);
            }
        } catch (Exception | LinkageError error) {
            Log.e(TAG, "Receiver startup failed", error);
            appendLog("리시버 시작 오류:\n" + Log.getStackTraceString(error));
            if (running) {
                String detail = error.getMessage();
                if (detail == null || detail.isEmpty()) detail = error.getClass().getSimpleName();
                postState("리시버 오류: " + detail, false);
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

    private void verifyProotRuntime(File proot, File root, File nativeDir, File filesDir)
            throws Exception {
        List<String> command = prootCommand(proot, root, nativeDir, filesDir);
        if ("libproot_termux.so".equals(proot.getName())) {
            command.add(1, "3");
            command.add(1, "-v");
        }
        Collections.addAll(command, "/bin/busybox", "true");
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
        appendLog("PRoot Alpine 실행 검사 종료 코드: " + exitCode
                + (details.isEmpty() ? "" : " · 출력: " + details));
        if (exitCode != 0) {
            throw new IOException("PRoot Alpine 실행 검사 실패 (종료 코드 " + exitCode + ")"
                    + (details.isEmpty() ? "" : ": " + details));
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

    private void runSoloistReceiver(boolean arm64, File proot, File root, File soloistRoot,
                                    File nativeDir, File filesDir) throws Exception {
        File dataDir = new File(filesDir, "soloist-data");
        if (!dataDir.isDirectory() && !dataDir.mkdirs()) {
            throw new IOException("Soloist 데이터 폴더를 만들 수 없습니다.");
        }
        for (String staleName : new String[] {"ws.addr", "ws.port", "soloist.pid"}) {
            File staleFile = new File(dataDir, staleName);
            if (staleFile.exists() && !staleFile.delete()) {
                throw new IOException("이전 Soloist 상태 파일을 정리할 수 없습니다: " + staleName);
            }
        }

        String apiKey = soloistApiKey == null ? "" : soloistApiKey.trim();
        if (apiKey.isEmpty()) throw new IOException("Spotify Soloist API 키를 입력하세요.");

        File binary = new File(filesDir, arm64 ? "soloist-arm64" : "soloist-arm32");
        if (!binary.isFile()) {
            String assetName = "soloist/" + binary.getName();
            if (!assetExists(assetName)) {
                throw new IOException((arm64 ? "ARM64" : "ARM32")
                        + " Soloist 실행 파일이 APK에서 누락되었습니다.");
            }
            appendLog((arm64 ? "ARM64" : "ARM32") + " Soloist 실행 파일을 APK에서 준비합니다.");
            copyAsset(assetName, binary);
        }
        if (!binary.canExecute() && !binary.setExecutable(true, false)) {
            throw new IOException("Soloist 실행 파일 권한을 설정할 수 없습니다.");
        }
        boolean walkmanArm32Profile = useWalkmanArm32Profile(arm64);
        boolean reducedLoadProfile = useReducedLoadProfile();
        appendLog("Spotify Soloist 실행 파일: " + binary.getName());
        appendLog("Spotify Connect 표시 이름: " + configuredReceiverName());
        if (reducedLoadProfile) {
            appendLog("구형 Android 저부하 프로필: Soloist 상세 로그와 캐시 사용량을 줄입니다.");
        }
        if (walkmanArm32Profile) {
            appendLog("Walkman ARM32 PCM 버퍼를 1초 이상 확보합니다.");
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
            int bufferMultiplier = android.os.Build.VERSION.SDK_INT <= 28 ? 12 : 4;
            int requestedBufferBytes = minBuffer * bufferMultiplier;
            if (walkmanArm32Profile) {
                requestedBufferBytes = Math.max(requestedBufferBytes, candidateRate * 4);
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
        audioTrack.play();
        long bufferDurationMs = trackBufferBytes * 1000L / (sampleRate * 4L);
        appendLog("Android AudioTrack PCM 출력 형식: " + sampleRate + "Hz, stereo, 16-bit");
        appendLog("AudioTrack 버퍼: " + trackBufferBytes + " bytes (약 "
                + bufferDurationMs + "ms)");

        File rootTmp = new File(root, "tmp");
        if (!rootTmp.isDirectory() && !rootTmp.mkdirs() && !rootTmp.isDirectory()) {
            throw new IOException("Alpine 임시 디렉터리를 만들 수 없습니다.");
        }
        String pulseInstance = "soloist-pulse-" + android.os.Process.myPid();
        File stalePulseSocket = new File(filesDir, pulseInstance);
        if (stalePulseSocket.exists() && !stalePulseSocket.delete()) {
            throw new IOException("이전 PulseAudio 소켓을 정리할 수 없습니다: "
                    + stalePulseSocket.getAbsolutePath());
        }
        new File(root, "host").mkdirs();
        pcmFifo = new File(filesDir, "pcm.fifo");
        createPcmFifo(proot, root, nativeDir, filesDir, pcmFifo);
        pcmReader = new Thread(() -> playPcm(pcmFifo), "SpotifySoloistAudioTrack");
        pcmReader.setDaemon(true);
        pcmReader.start();

        String pulseSocket = "/host/" + pulseInstance;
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

        // System mode makes PulseAudio change UID after startup. On some Android 9
        // kernels that transition triggers a PRoot assertion. Start as a normal
        // virtual guest user from the beginning instead.
        appendLog("PulseAudio를 PRoot 일반 사용자(1000:1000) 모드로 시작합니다.");
        List<String> pulseCommand = prootCommandAsUser(
                proot, root, nativeDir, filesDir, "1000:1000");
        Collections.addAll(pulseCommand, "/usr/bin/pulseaudio", "-n",
                "--daemonize=no", "--use-pid-file=no", "--exit-idle-time=-1", "--disable-shm",
                "--load=module-native-protocol-unix auth-anonymous=1 auth-cookie-enabled=0 socket=" + pulseSocket,
                "--load=module-pipe-sink file=/host/pcm.fifo format=s16le rate="
                        + sampleRate + " channels=2 sink_name=android_fifo");
        ProcessBuilder pulseBuilder = new ProcessBuilder(pulseCommand);
        pulseBuilder.redirectErrorStream(true);
        configureProotEnvironment(pulseBuilder, nativeDir, proot);
        pulseBuilder.environment().put("HOME", "/tmp/" + pulseInstance);
        pulseBuilder.environment().put("XDG_RUNTIME_DIR", "/tmp/" + pulseInstance);
        pulseBuilder.environment().put("PULSE_RUNTIME_PATH", "/tmp/" + pulseInstance);
        pulseBuilder.environment().put("PULSE_COOKIE", "/tmp/" + pulseInstance
                + "/.config/pulse/cookie");
        pulseAudioProcess = pulseBuilder.start();
        final Process currentPulse = pulseAudioProcess;
        final StringBuffer pulseOutput = new StringBuffer();
        Thread pulseLogs = new Thread(
                () -> drainComponentLogs(currentPulse, "PulseAudio", pulseOutput),
                "SoloistPulseLogs");
        pulseLogs.setDaemon(true);
        pulseLogs.start();

        long pulseDeadline = System.currentTimeMillis() + 15000L;
        boolean pulseReady = false;
        Integer pulseExitCode = null;
        while (running && System.currentTimeMillis() < pulseDeadline) {
            try {
                pulseExitCode = currentPulse.exitValue();
                break;
            } catch (IllegalThreadStateException stillRunning) {
                if (stalePulseSocket.exists()) {
                    pulseReady = true;
                    break;
                }
            }
            Thread.sleep(100L);
        }
        if (!running) return;
        if (pulseReady) {
            Thread.sleep(500L);
            if (!running) return;
            if (!stalePulseSocket.exists()) pulseReady = false;
            try {
                pulseExitCode = currentPulse.exitValue();
                pulseReady = false;
            } catch (IllegalThreadStateException stillRunning) {
                // The native protocol socket remained available while PulseAudio stayed alive.
            }
        }
        if (!pulseReady) {
            try {
                pulseExitCode = currentPulse.exitValue();
            } catch (IllegalThreadStateException stillRunning) {
                // Keep null to report the startup timeout.
            }
            pulseLogs.join(1000L);
            String details;
            synchronized (pulseOutput) {
                details = pulseOutput.toString().trim();
            }
            String failure = pulseExitCode == null
                    ? "15초 안에 PulseAudio 연결 소켓이 준비되지 않았습니다."
                    : "PulseAudio 프로세스가 종료되었습니다 (코드 " + pulseExitCode + ").";
            throw new IOException("PulseAudio PCM 출력 초기화에 실패했습니다. " + failure
                    + (details.isEmpty() ? "" : " 로그: " + details));
        }
        appendLog("Android AudioTrack용 PulseAudio PCM 소켓을 준비했습니다: " + pulseInstance);

        File cacheDir = new File(filesDir, "soloist-cache");
        if (!cacheDir.isDirectory() && !cacheDir.mkdirs()) {
            throw new IOException("Soloist 캐시 폴더를 만들 수 없습니다.");
        }
        File runtimeDir = new File(soloistRoot, "tmp/soloist-runtime");
        if (!runtimeDir.isDirectory()) runtimeDir.mkdirs();

        List<String> command = prootCommand(proot, soloistRoot, nativeDir, filesDir);
        Collections.addAll(command, "/host/" + binary.getName(),
                "--device-name", configuredReceiverName(),
                "--api-key", apiKey,
                "--data-dir", "/host/soloist-data",
                "--cache-dir", "/host/soloist-cache",
                "--cache-size", reducedLoadProfile ? "100" : "512",
                "--ws", "127.0.0.1:0");
        if (!reducedLoadProfile) {
            command.add("--verbose");
        }
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        configureProotEnvironment(builder, nativeDir, proot);
        builder.environment().put("HOME", "/root");
        builder.environment().put("PULSE_SERVER", "unix:" + pulseSocket);
        builder.environment().put("PULSE_SINK", "android_fifo");
        builder.environment().put("XDG_RUNTIME_DIR", "/tmp/soloist-runtime");
        builder.environment().put("SSL_CERT_FILE", "/etc/ssl/cert.pem");
        builder.environment().put("SSL_CERT_DIR", "/etc/ssl/certs");
        if (!running) return;
        process = builder.start();
        final Process current = process;
        postState("실행 중 · Spotify 앱의 기기 선택에서 “" + configuredReceiverName() + "”을 선택하세요.", true);
        Thread logs = new Thread(() -> drainComponentLogs(current, "Soloist", null), "SpotifySoloistLogs");
        logs.setDaemon(true);
        logs.start();
        appendLog("Soloist Connect 리시버를 시작했습니다. Soloist API 키는 출력하지 않습니다.");
        int exitCode = current.waitFor();
        if (running) {
            postState("Soloist가 종료되었습니다. 실행 로그를 확인해 주세요. (코드 "
                    + exitCode + describeProcessExit(exitCode) + ")", false);
        }
        appendLog("Soloist 종료 코드: " + exitCode + describeProcessExit(exitCode));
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
                    + (output.isEmpty() ? "" : ": " + output));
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
                    + (output.isEmpty() ? "" : ": " + output));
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
                            + (downloadOutput.isEmpty() ? "" : ": " + downloadOutput));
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
                        + (updateOutput.isEmpty() ? "" : ": " + updateOutput));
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
                        + (packageOutput.isEmpty() ? "" : ": " + packageOutput));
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
        File pulseBinary = new File(root, "usr/bin/pulseaudio");
        File pulseReadyMarker = new File(filesDir,
                "soloist-pulse-runtime-" + architecture + "-v2.ready");
        if (pulseReadyMarker.isFile() && pulseBinary.isFile()) {
            appendLog("앱에 포함된 Alpine PulseAudio 런타임 레이어를 확인했습니다.");
            return;
        }
        if (!assetExists(layerAsset)) {
            throw new IOException("APK에 포함된 Alpine PulseAudio 런타임 레이어가 없습니다: " + layerAsset);
        }

        appendLog("APK에 미리 포함된 Alpine PulseAudio 런타임 파일을 풉니다.");
        extractRootfs(root, layerAsset, true);
        if (!pulseBinary.isFile()) {
            throw new IOException("포함된 Alpine 런타임 레이어에 PulseAudio 실행 파일이 없습니다.");
        }
        if (!pulseReadyMarker.createNewFile() && !pulseReadyMarker.isFile()) {
            throw new IOException("PulseAudio 런타임 준비 완료 표시를 저장할 수 없습니다.");
        }
        appendLog("Alpine PulseAudio 런타임 파일을 오프라인으로 준비했습니다.");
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
            if (!directory.setReadable(true, false) && !directory.canRead()) {
                throw new IOException("PulseAudio 쿠키 폴더를 게스트에서 읽을 수 없습니다: "
                        + directory.getAbsolutePath());
            }
            if (!directory.setExecutable(true, false) && !directory.canExecute()) {
                throw new IOException("PulseAudio 쿠키 폴더를 게스트에서 탐색할 수 없습니다: "
                        + directory.getAbsolutePath());
            }
            directory = directory.getParentFile();
        }
        if (!target.setReadable(true, false) && !target.canRead()) {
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
        String packagedArchiveName = archiveName.substring(0, archiveName.length() - 3);
        String archiveAsset = assetRoot + "/" + packagedArchiveName;
        File baseMarker = new File(glibcRoot, ".ready-ubuntu-" + UBUNTU_BASE_VERSION + "-" + architecture);
        File packageMarker = new File(glibcRoot, ".ready-soloist-libraries-extracted-v3");

        if (!baseMarker.isFile()) {
            if (!assetExists(archiveAsset)) {
                throw new IOException("APK에 포함된 Ubuntu 런타임 아카이브가 없습니다: " + archiveAsset);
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
        if (!target.setExecutable(true, false) && !target.canExecute()) {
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
                    + (output.isEmpty() ? "" : ": " + output));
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
                    + configResult + ")" + (configOutput.isEmpty() ? "" : ": " + configOutput));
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
        if (!database.setWritable(true, true) && !database.canWrite()) {
            throw new IOException("Alpine APK 데이터베이스 폴더에 쓰기 권한을 설정할 수 없습니다: "
                    + database.getAbsolutePath());
        }
        File[] entries = database.listFiles();
        if (entries != null) {
            for (File entry : entries) {
                if (!entry.setWritable(true, true) && !entry.canWrite()) {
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
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(current.getInputStream(), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                String secret = soloistApiKey;
                String safeLine = secret == null || secret.isEmpty()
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

        List<String> command = prootCommand(proot, root, nativeDir, filesDir);
        Collections.addAll(command, "/bin/sh", "-c", "mkfifo /host/pcm.fifo");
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
                + (details.isEmpty() ? "" : " · 출력: " + details));
        if (result != 0 || !fifo.exists()) {
            throw new IOException("PRoot mkfifo 실패 (종료 코드 " + result + ")"
                    + (details.isEmpty() ? "" : ": " + details));
        }
        appendLog("PRoot로 PCM FIFO를 만들었습니다.");
    }

    private void playPcm(File fifo) {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
        byte[] buffer = new byte[32768];
        int pending = 0;
        int lastUnderrunCount = 0;
        long nextUnderrunCheckAt = 0L;
        try {
            InputStream input = new BufferedInputStream(new FileInputStream(fifo), 65536);
            try {
                int count;
                while (running && (count = input.read(buffer, pending, buffer.length - pending)) != -1) {
                    int available = pending + count;
                    int aligned = available & ~3;
                    AudioTrack track = audioTrack;
                    int offset = 0;
                    while (running && track != null && offset < aligned) {
                        int written = track.write(buffer, offset, aligned - offset);
                        if (written <= 0) throw new IOException("AudioTrack PCM 쓰기 실패: " + written);
                        offset += written;
                    }
                    pending = available - aligned;
                    if (pending > 0) System.arraycopy(buffer, aligned, buffer, 0, pending);

                    long now = System.currentTimeMillis();
                    if (android.os.Build.VERSION.SDK_INT >= 24 && track != null
                            && now >= nextUnderrunCheckAt) {
                        int underruns = track.getUnderrunCount();
                        if (underruns > lastUnderrunCount) {
                            appendLog("AudioTrack PCM 버퍼 언더런 누계: " + underruns);
                            lastUnderrunCount = underruns;
                        }
                        nextUnderrunCheckAt = now + 10000L;
                    }
                }
            } finally {
                input.close();
            }
        } catch (Exception error) {
            if (running) {
                Log.e(TAG, "PCM output stopped", error);
                appendLog("PCM 재생 오류: " + Log.getStackTraceString(error));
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
        if (name.trim().isEmpty()) return "Legacy Walkman";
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
    private File resolveProotBinary(File nativeDir, String runtimeAbi, String libraryName)
            throws IOException {
        File installedBinary = new File(nativeDir, libraryName);
        if (installedBinary.isFile()) return installedBinary;

        String apkEntry = "lib/" + runtimeAbi + "/" + libraryName;
        File restoredBinary = new File(getFilesDir(), "runtime-native/" + runtimeAbi + "/" + libraryName);
        if (restoredBinary.isFile() && restoredBinary.canExecute()) {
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
            throw new IOException("앱에서 PRoot를 찾거나 복구할 수 없습니다. ABI=" + runtimeAbi
                    + ", CPU_ABI=" + cpuAbi + ", nativeLibraryDir="
                    + nativeDir.getAbsolutePath() + ", APK 항목=" + apkEntry + ": "
                    + error.getMessage(), error);
        } finally {
            if (apk != null) {
                try { apk.close(); } catch (IOException ignored) { }
            }
        }

        if (!restoredBinary.setExecutable(true, false) && !restoredBinary.canExecute()) {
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

    private void copyAsset(String name, File target) throws Exception {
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
                    Process link = new ProcessBuilder("/system/bin/ln", "-s", entry.getLinkName(),
                            output.getAbsolutePath()).redirectErrorStream(true).start();
                    String linkOutput = readProcessOutput(link);
                    if (link.waitFor() != 0) {
                        throw new IOException("rootfs 심볼릭 링크를 만들 수 없습니다: " + entryName
                                + (linkOutput.isEmpty() ? "" : ": " + linkOutput));
                    }
                    continue;
                }
                String linkName = entry.getLinkName();
                if (linkName != null && !linkName.isEmpty()) {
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
                if ((entry.getMode() & 0100) != 0) output.setExecutable(true, false);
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
                    Process link = new ProcessBuilder("/system/bin/ln", "-f",
                            linkTarget.getAbsolutePath(), output.getAbsolutePath())
                            .redirectErrorStream(true).start();
                    readProcessOutput(link);
                    linked = link.waitFor() == 0;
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
        if (source.canExecute() && !target.setExecutable(true, false) && !target.canExecute()) {
            throw new IOException("rootfs 하드 링크 파일의 실행 권한을 설정할 수 없습니다: " + target.getAbsolutePath());
        }
    }

    private void setupDns(File root) throws Exception {
        StringBuilder resolvers = new StringBuilder();
        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        if (wifi != null) {
            DhcpInfo dhcp = wifi.getDhcpInfo();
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
            if (manager != null && manager.getNotificationChannel(channelId) == null) {
                manager.createNotificationChannel(new NotificationChannel(
                        channelId, "Spotify Connect 재생", NotificationManager.IMPORTANCE_LOW));
            }
        }

        static Notification.Builder createBuilder(Context context, String channelId) {
            return new Notification.Builder(context, channelId);
        }
    }

    @android.annotation.SuppressLint("NewApi")
    private static final class Api21FileOps {
        static boolean isSymbolicLink(File file) throws IOException {
            try {
                return android.system.OsConstants.S_ISLNK(
                        android.system.Os.lstat(file.getAbsolutePath()).st_mode);
            } catch (android.system.ErrnoException error) {
                if (error.errno == android.system.OsConstants.ENOENT) return false;
                throw new IOException("rootfs 항목을 확인할 수 없습니다: " + file.getAbsolutePath(), error);
            }
        }

        static void createHardLink(File source, File target) throws IOException {
            try {
                android.system.Os.link(source.getAbsolutePath(), target.getAbsolutePath());
            } catch (android.system.ErrnoException error) {
                throw new IOException("rootfs 하드 링크 오류 (errno=" + error.errno + "): "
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
                throw new IOException("rootfs 항목을 확인할 수 없습니다: " + path, error);
            }

            if (android.system.OsConstants.S_ISDIR(stat.st_mode)) {
                File[] children = file.listFiles();
                if (children == null) throw new IOException("임시 런타임 폴더를 읽을 수 없습니다: " + path);
                for (File child : children) deleteRecursively(child);
                try {
                    android.system.Os.remove(path);
                } catch (android.system.ErrnoException error) {
                    throw new IOException("임시 런타임 폴더를 지울 수 없습니다: " + path, error);
                }
            } else {
                try {
                    android.system.Os.remove(path);
                } catch (android.system.ErrnoException error) {
                    if (error.errno != android.system.OsConstants.ENOENT) {
                        throw new IOException("임시 런타임 파일을 지울 수 없습니다: " + path, error);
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

    public static void clearLogs(Context context) {
        synchronized (LOG_LOCK) {
            context.getSharedPreferences(LOG_PREFERENCES_NAME, Context.MODE_PRIVATE)
                    .edit().remove(LOG_PREFERENCES_KEY).apply();
        }
    }

    private void appendLog(String message) {
        String timestamp = android.text.format.DateFormat.format("HH:mm:ss", System.currentTimeMillis()).toString();
        String entry = timestamp + "  " + message;
        String snapshot;
        synchronized (LOG_LOCK) {
            SharedPreferences preferences = getSharedPreferences(LOG_PREFERENCES_NAME, MODE_PRIVATE);
            String previous = preferences.getString(LOG_PREFERENCES_KEY, "");
            snapshot = previous.isEmpty() ? entry : previous + "\n" + entry;
            if (snapshot.length() > MAX_LOG_CHARACTERS) {
                int start = snapshot.indexOf('\n', snapshot.length() - MAX_LOG_CHARACTERS);
                snapshot = start >= 0
                        ? snapshot.substring(start + 1)
                        : snapshot.substring(snapshot.length() - MAX_LOG_CHARACTERS);
            }
            preferences.edit().putString(LOG_PREFERENCES_KEY, snapshot).apply();
        }
        Log.i(TAG, entry);
        Intent update = new Intent(ACTION_UPDATE);
        update.setPackage(getPackageName());
        update.putExtra(EXTRA_LOG, snapshot);
        sendBroadcast(update);
    }

    private void postState(String message, boolean active) {
        Intent update = new Intent(ACTION_UPDATE);
        update.setPackage(getPackageName());
        update.putExtra(EXTRA_STATE, message);
        update.putExtra(EXTRA_RUNNING, active);
        sendBroadcast(update);
    }

    private void stopReceiverResources() {
        running = false;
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
        boolean wasRunning = running;
        stopReceiverResources();
        if (wasRunning) postState("중지됨", false);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) {
        return null;
    }
}
