package com.example.spotifyconnectonlegacy;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class SoloistMainActivity extends Activity {
    private static final int COLOR_GREEN = 0xFF1ED760;
    private static final int COLOR_BG = 0xFF121212;
    private static final int COLOR_CARD = 0xFF242424;
    private static final int REQUEST_ARM64 = 501;
    private static final int REQUEST_ARM32 = 502;
    private static final String STATE_PAGE_SCROLL_Y = "page_scroll_y";

    private final Handler handler = new Handler();
    private final OkHttpClient webSocketClient = new OkHttpClient();
    private final StringBuilder localDiagnostics = new StringBuilder();

    private TextView statusView;
    private TextView fileStatusView;
    private TextView titleView;
    private TextView artistView;
    private TextView albumView;
    private TextView logsView;
    private TextView apiKeyHintView;
    private EditText deviceNameInput;
    private EditText apiKeyInput;
    private ImageView artworkView;
    private ScrollView pageScroll;
    private ScrollView logsScroll;
    private Button startButton;
    private Button playPauseButton;
    private Button deleteSavedKeyButton;
    private boolean receiverRunning;
    private boolean trackPlaying;
    private boolean receiverRegistered;
    private boolean logsVisible;
    private String artworkUrl;
    private String connectedPort;
    private WebSocket webSocket;
    private int consecutiveWebSocketFailures;

    private final Runnable socketPoll = new Runnable() {
        @Override public void run() {
            if (!receiverRunning) return;
            connectToSoloistIfReady();
            handler.postDelayed(this, 1000);
        }
    };

    private final BroadcastReceiver updates = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            String state = intent.getStringExtra(SpotifyConnectService.EXTRA_STATE);
            if (state != null) {
                statusView.setText(state);
                receiverRunning = intent.getBooleanExtra(SpotifyConnectService.EXTRA_RUNNING, false);
                getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE).edit()
                        .putBoolean("soloist_running", receiverRunning).apply();
                startButton.setEnabled(!receiverRunning);
                startButton.setText(receiverRunning ? "리시버 실행 중" : "Soloist 리시버 시작");
                if (receiverRunning) startSocketPolling();
                else stopSocketPolling();
            }
            String snapshot = intent.getStringExtra(SpotifyConnectService.EXTRA_LOG);
            if (snapshot != null) displayLogs(snapshot);
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 21) {
            Api21Window.applySystemBarColors(getWindow(), COLOR_BG, 0xFF000000);
        }
        buildScreen();
        if (savedInstanceState != null) {
            int savedScrollY = savedInstanceState.getInt(STATE_PAGE_SCROLL_Y, 0);
            if (savedScrollY > 0) pageScroll.post(() -> pageScroll.scrollTo(0, savedScrollY));
        }
    }

    @SuppressWarnings("UnspecifiedRegisterReceiverFlag")
    @Override protected void onResume() {
        super.onResume();
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        IntentFilter filter = new IntentFilter(SpotifyConnectService.ACTION_UPDATE);
        if (Build.VERSION.SDK_INT >= 33) {
            Api33ReceiverRegistration.registerNotExported(this, updates, filter);
        } else {
            registerReceiver(updates, filter);
        }
        receiverRegistered = true;
        displayLogs(SpotifyConnectService.readLogs(this));
        if (getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                .getBoolean("soloist_running", false)) {
            receiverRunning = true;
            statusView.setText("Soloist 리시버 상태를 확인하는 중…");
            startSocketPolling();
        }
    }

    @Override protected void onPause() {
        if (receiverRegistered) {
            unregisterReceiver(updates);
            receiverRegistered = false;
        }
        stopSocketPolling();
        super.onPause();
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        if (pageScroll != null) outState.putInt(STATE_PAGE_SCROLL_Y, pageScroll.getScrollY());
        super.onSaveInstanceState(outState);
    }

    private void buildScreen() {
        pageScroll = new ScrollView(this);
        pageScroll.setFillViewport(true);
        pageScroll.setBackgroundColor(COLOR_BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int horizontalPadding = dp(22);
        int baseTopPadding = dp(18);
        int baseBottomPadding = dp(24);
        page.setPadding(horizontalPadding, baseTopPadding, horizontalPadding, baseBottomPadding);
        pageScroll.addView(page);
        if (Build.VERSION.SDK_INT >= 20) {
            Api20Insets.install(pageScroll, page, horizontalPadding, baseTopPadding,
                    baseBottomPadding);
        }

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text("●", 22, COLOR_GREEN, true);
        brand.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(36)));
        brand.addView(text("Spotify Connect", 19, 0xFFFFFFFF, true));
        page.addView(brand);
        TextView subtitle = text("ON LEGACY  ·  SPOTIFY SOLOIST", 11, 0xFFB3B3B3, true);
        LinearLayout.LayoutParams subtitleParams = params(-1, -2);
        subtitleParams.topMargin = dp(3);
        page.addView(subtitle, subtitleParams);

        artworkView = new ImageView(this);
        artworkView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        artworkView.setImageDrawable(roundDrawable(COLOR_CARD, dp(12)));
        artworkView.addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> {
            int measuredWidth = right - left;
            if (measuredWidth > 0 && bottom - top != measuredWidth) {
                android.view.ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                layoutParams.height = measuredWidth;
                view.setLayoutParams(layoutParams);
            }
        });
        LinearLayout.LayoutParams artworkParams = params(-1, -2);
        artworkParams.topMargin = dp(22);
        page.addView(artworkView, artworkParams);

        LinearLayout trackCard = card();
        LinearLayout.LayoutParams trackParams = params(-1, -2);
        trackParams.topMargin = dp(14);
        page.addView(trackCard, trackParams);
        trackCard.addView(text("현재 재생", 12, COLOR_GREEN, true));
        titleView = text("Spotify 앱에서 기기를 선택하세요", 20, 0xFFFFFFFF, true);
        LinearLayout.LayoutParams titleParams = params(-1, -2);
        titleParams.topMargin = dp(8);
        trackCard.addView(titleView, titleParams);
        artistView = text("아티스트 정보는 연결 후 표시됩니다", 15, 0xFFB3B3B3, false);
        LinearLayout.LayoutParams artistParams = params(-1, -2);
        artistParams.topMargin = dp(5);
        trackCard.addView(artistView, artistParams);
        albumView = text("앨범 정보 대기 중", 13, 0xFF808080, false);
        LinearLayout.LayoutParams albumParams = params(-1, -2);
        albumParams.topMargin = dp(3);
        trackCard.addView(albumView, albumParams);

        LinearLayout transport = new LinearLayout(this);
        transport.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams transportParams = params(-1, dp(48));
        transportParams.topMargin = dp(8);
        trackCard.addView(transport, transportParams);
        Button previous = smallButton("이전");
        playPauseButton = smallButton("재생");
        Button next = smallButton("다음");
        transport.addView(previous, new LinearLayout.LayoutParams(0, dp(44), 1f));
        LinearLayout.LayoutParams centerControl = new LinearLayout.LayoutParams(0, dp(44), 1.4f);
        centerControl.leftMargin = dp(6);
        centerControl.rightMargin = dp(6);
        transport.addView(playPauseButton, centerControl);
        transport.addView(next, new LinearLayout.LayoutParams(0, dp(44), 1f));
        previous.setOnClickListener(v -> sendCommand("skip_prev"));
        playPauseButton.setOnClickListener(v -> sendCommand(trackPlaying ? "pause" : "play"));
        next.setOnClickListener(v -> sendCommand("skip_next"));

        LinearLayout setupCard = card();
        LinearLayout.LayoutParams setupParams = params(-1, -2);
        setupParams.topMargin = dp(16);
        page.addView(setupCard, setupParams);
        setupCard.addView(text("기기 설정", 15, 0xFFFFFFFF, true));

        deviceNameInput = new EditText(this);
        deviceNameInput.setSingleLine(true);
        deviceNameInput.setTextSize(15);
        deviceNameInput.setTextColor(0xFFFFFFFF);
        deviceNameInput.setHintTextColor(0xFF888888);
        deviceNameInput.setHint("Spotify Connect에 표시할 이름");
        deviceNameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        deviceNameInput.setFilters(new InputFilter[] {new InputFilter.LengthFilter(40)});
        deviceNameInput.setText(getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                .getString(SpotifyConnectService.PREFERENCE_DEVICE_NAME, "Legacy Walkman"));
        deviceNameInput.setPadding(dp(12), dp(8), dp(12), dp(8));
        deviceNameInput.setBackgroundDrawable(roundDrawable(COLOR_BG, dp(8)));
        LinearLayout.LayoutParams inputParams = params(-1, dp(48));
        inputParams.topMargin = dp(10);
        setupCard.addView(deviceNameInput, inputParams);

        apiKeyInput = new EditText(this);
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setTextSize(14);
        apiKeyInput.setTextColor(0xFFFFFFFF);
        apiKeyInput.setHintTextColor(0xFF888888);
        apiKeyInput.setHint("본인 Spotify Soloist API 키");
        apiKeyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        apiKeyInput.setPadding(dp(12), dp(8), dp(12), dp(8));
        apiKeyInput.setBackgroundDrawable(roundDrawable(COLOR_BG, dp(8)));
        LinearLayout.LayoutParams keyParams = params(-1, dp(48));
        keyParams.topMargin = dp(8);
        setupCard.addView(apiKeyInput, keyParams);

        apiKeyHintView = text(apiKeyStorageHint(), 11, 0xFF888888, false);
        LinearLayout.LayoutParams keyHintParams = params(-1, -2);
        keyHintParams.topMargin = dp(6);
        setupCard.addView(apiKeyHintView, keyHintParams);

        deleteSavedKeyButton = smallButton("저장된 API 키 삭제");
        LinearLayout.LayoutParams deleteKeyParams = params(-1, dp(40));
        deleteKeyParams.topMargin = dp(6);
        setupCard.addView(deleteSavedKeyButton, deleteKeyParams);
        deleteSavedKeyButton.setEnabled(SoloistApiKeyStore.hasSavedKey(this));
        deleteSavedKeyButton.setOnClickListener(v -> {
            try {
                SoloistApiKeyStore.clear(this);
                apiKeyHintView.setText(apiKeyStorageHint());
                deleteSavedKeyButton.setEnabled(false);
                appendUiLog("저장된 Spotify Soloist API 키를 삭제했습니다.");
            } catch (Exception error) {
                showUiError("저장된 API 키를 삭제하지 못했습니다: " + error.getMessage());
            }
        });

        fileStatusView = text("", 12, 0xFFB3B3B3, false);
        LinearLayout.LayoutParams fileStatusParams = params(-1, -2);
        fileStatusParams.topMargin = dp(12);
        setupCard.addView(fileStatusView, fileStatusParams);

        Button importCurrent = smallButton("이 기기의 Soloist 파일 바꾸기");
        LinearLayout.LayoutParams importCurrentParams = params(-1, dp(46));
        importCurrentParams.topMargin = dp(8);
        setupCard.addView(importCurrent, importCurrentParams);
        importCurrent.setOnClickListener(v -> chooseSoloistFile(isArm64App() ? REQUEST_ARM64 : REQUEST_ARM32));

        LinearLayout otherAbiRow = new LinearLayout(this);
        LinearLayout.LayoutParams otherAbiParams = params(-1, dp(44));
        otherAbiParams.topMargin = dp(6);
        setupCard.addView(otherAbiRow, otherAbiParams);
        Button importArm64 = smallButton("ARM64 파일 바꾸기");
        Button importArm32 = smallButton("ARM32 파일 바꾸기");
        otherAbiRow.addView(importArm64, new LinearLayout.LayoutParams(0, -1, 1f));
        LinearLayout.LayoutParams arm32Params = new LinearLayout.LayoutParams(0, -1, 1f);
        arm32Params.leftMargin = dp(6);
        otherAbiRow.addView(importArm32, arm32Params);
        importArm64.setOnClickListener(v -> chooseSoloistFile(REQUEST_ARM64));
        importArm32.setOnClickListener(v -> chooseSoloistFile(REQUEST_ARM32));

        TextView importHint = text("이 개인용 APK에는 ARM64와 ARM32 Soloist가 포함되어 있습니다. 다른 버전을 쓰려면 압축을 푼 실행 파일로 교체하세요.",
                11, 0xFF888888, false);
        LinearLayout.LayoutParams importHintParams = params(-1, -2);
        importHintParams.topMargin = dp(7);
        setupCard.addView(importHint, importHintParams);

        statusView = text("같은 Wi-Fi에서 Spotify 앱을 열고 이 기기를 선택하세요.", 13, 0xFFB3B3B3, false);
        LinearLayout.LayoutParams statusParams = params(-1, -2);
        statusParams.topMargin = dp(14);
        page.addView(statusView, statusParams);

        startButton = primaryButton("Soloist 리시버 시작");
        LinearLayout.LayoutParams startParams = params(-1, dp(52));
        startParams.topMargin = dp(12);
        page.addView(startButton, startParams);
        startButton.setOnClickListener(v -> startSoloist());

        Button stopButton = smallButton("리시버 중지");
        LinearLayout.LayoutParams stopParams = params(-1, dp(46));
        stopParams.topMargin = dp(8);
        page.addView(stopButton, stopParams);
        stopButton.setOnClickListener(v -> {
            stopService(new Intent(this, SpotifyConnectService.class));
            receiverRunning = false;
            stopSocketPolling();
            statusView.setText("리시버 중지 요청을 보냈습니다.");
        });

        LinearLayout logCard = card();
        LinearLayout.LayoutParams logCardParams = params(-1, -2);
        logCardParams.topMargin = dp(16);
        page.addView(logCard, logCardParams);
        LinearLayout logHeader = new LinearLayout(this);
        logHeader.setGravity(Gravity.CENTER_VERTICAL);
        logCard.addView(logHeader, params(-1, dp(40)));
        logHeader.addView(text("실행 로그", 14, 0xFFFFFFFF, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        Button clearLogs = smallButton("지우기");
        logHeader.addView(clearLogs, params(dp(76), dp(38)));
        clearLogs.setOnClickListener(v -> {
            SpotifyConnectService.clearLogs(this);
            localDiagnostics.setLength(0);
            displayLogs("");
        });
        Button toggleLogs = primaryButton("로그 보기");
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(dp(92), dp(38));
        toggleParams.leftMargin = dp(6);
        logHeader.addView(toggleLogs, toggleParams);

        logsScroll = new ScrollView(this);
        logsScroll.setVisibility(View.GONE);
        logsScroll.setBackgroundDrawable(roundDrawable(COLOR_BG, dp(8)));
        logsView = text("로그가 없습니다.", 11, 0xFFD1D5DB, false);
        logsView.setTypeface(Typeface.MONOSPACE);
        logsView.setTextIsSelectable(true);
        logsView.setPadding(dp(10), dp(10), dp(10), dp(10));
        logsScroll.addView(logsView);
        LinearLayout.LayoutParams logsParams = params(-1, dp(190));
        logsParams.topMargin = dp(8);
        logCard.addView(logsScroll, logsParams);
        toggleLogs.setOnClickListener(v -> {
            logsVisible = !logsVisible;
            logsScroll.setVisibility(logsVisible ? View.VISIBLE : View.GONE);
            toggleLogs.setText(logsVisible ? "로그 숨기기" : "로그 보기");
            if (logsVisible) displayLogs(SpotifyConnectService.readLogs(this));
        });

        TextView limitation = text("Android에서 실행하는 Soloist는 Spotify 공식 지원 대상이 아닙니다. Android 오디오 믹서는 16-bit PCM으로 출력하므로 무손실 bit-perfect 재생은 보장되지 않습니다.",
                11, 0xFF888888, false);
        LinearLayout.LayoutParams limitationParams = params(-1, -2);
        limitationParams.topMargin = dp(14);
        page.addView(limitation, limitationParams);

        setContentView(pageScroll);
        if (Build.VERSION.SDK_INT >= 20) Api20Insets.request(pageScroll);
        updateFileStatus();
    }

    private void chooseSoloistFile(int requestCode) {
        Intent picker = new Intent(Intent.ACTION_GET_CONTENT);
        picker.setType("*/*");
        picker.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(picker, "Spotify Soloist 실행 파일 선택"), requestCode);
        } catch (Exception error) {
            showUiError("파일 선택기를 열 수 없습니다: " + error.getMessage());
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode != REQUEST_ARM64 && requestCode != REQUEST_ARM32)
                || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        final boolean arm64 = requestCode == REQUEST_ARM64;
        final Uri uri = data.getData();
        try {
            File target = new File(getFilesDir(), arm64 ? "soloist-arm64" : "soloist-arm32");
            File temporary = new File(getFilesDir(), target.getName() + ".importing");
            copyImportedFile(uri, temporary);
            validateElf(temporary, arm64);
            if (target.exists() && !target.delete()) throw new java.io.IOException("기존 실행 파일을 교체할 수 없습니다.");
            if (!temporary.renameTo(target)) throw new java.io.IOException("가져온 실행 파일을 저장할 수 없습니다.");
            if (!target.setExecutable(true, false)) throw new java.io.IOException("실행 권한을 설정할 수 없습니다.");
            appendUiLog((arm64 ? "ARM64" : "ARM32") + " Soloist 실행 파일을 가져왔습니다.");
            updateFileStatus();
        } catch (Exception error) {
            new File(getFilesDir(), arm64 ? "soloist-arm64.importing" : "soloist-arm32.importing").delete();
            showUiError("Soloist 파일 가져오기 실패: " + error.getMessage());
        }
    }

    private void copyImportedFile(Uri uri, File target) throws Exception {
        InputStream input = getContentResolver().openInputStream(uri);
        if (input == null) throw new java.io.IOException("파일을 읽을 수 없습니다.");
        FileOutputStream output = new FileOutputStream(target);
        try {
            byte[] buffer = new byte[16384];
            long total = 0;
            int count;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > 120L * 1024L * 1024L) throw new java.io.IOException("실행 파일 크기가 120 MB 제한을 넘었습니다.");
                output.write(buffer, 0, count);
            }
        } finally {
            try { input.close(); } catch (Exception ignored) { }
            output.close();
        }
    }

    private void validateElf(File file, boolean arm64) throws Exception {
        java.io.RandomAccessFile input = new java.io.RandomAccessFile(file, "r");
        try {
            if (input.length() < 20 || input.readUnsignedByte() != 0x7f
                    || input.readUnsignedByte() != 'E' || input.readUnsignedByte() != 'L'
                    || input.readUnsignedByte() != 'F') {
                throw new java.io.IOException("선택한 파일은 Linux ELF 실행 파일이 아닙니다.");
            }
            int elfClass = input.readUnsignedByte();
            input.seek(18);
            int machine = input.readUnsignedByte() | (input.readUnsignedByte() << 8);
            if (arm64 && (elfClass != 2 || machine != 183)) {
                throw new java.io.IOException("이 파일은 ARM64/AArch64 Soloist가 아닙니다.");
            }
            if (!arm64 && (elfClass != 1 || machine != 40)) {
                throw new java.io.IOException("이 파일은 ARMv7/ARM32 Soloist가 아닙니다.");
            }
        } finally {
            input.close();
        }
    }

    private void startSoloist() {
        String cpuAbi = currentCpuAbi();
        if (!cpuAbi.startsWith("arm") && !cpuAbi.startsWith("armeabi")) {
            String message = "이 앱의 Soloist 실행 파일은 ARM 기기용입니다. 현재 환경 ABI는 "
                    + cpuAbi + "라서 Galaxy Nexus x86 에뮬레이터에서는 실행할 수 없습니다."
                    + " 실제 ARMv7 기기에서 사용하거나 ARM 시스템 이미지로 에뮬레이터를 실행하세요.";
            showUiError(message);
            return;
        }
        String name = deviceNameInput.getText().toString().replace('\n', ' ').replace('\r', ' ').trim();
        if (name.isEmpty()) {
            deviceNameInput.setError("기기 이름을 입력하세요.");
            return;
        }
        String enteredKey = apiKeyInput.getText().toString().trim();
        String key;
        try {
            if (!enteredKey.isEmpty()) {
                key = enteredKey;
                SoloistApiKeyStore.save(this, key);
            } else {
                key = SoloistApiKeyStore.read(this);
            }
        } catch (Exception error) {
            showUiError("API 키를 안전하게 저장하거나 읽지 못했습니다: " + error.getMessage());
            return;
        }
        if (key.isEmpty()) {
            apiKeyInput.setError("본인의 Spotify Soloist API 키를 입력하거나 저장된 키를 사용하세요.");
            return;
        }
        apiKeyHintView.setText(apiKeyStorageHint());
        deleteSavedKeyButton.setEnabled(SoloistApiKeyStore.hasSavedKey(this));
        boolean arm64 = isArm64App();
        File binary = new File(getFilesDir(), arm64 ? "soloist-arm64" : "soloist-arm32");
        if (!binary.isFile() && !hasBundledBinary(arm64)) {
            statusView.setText((arm64 ? "ARM64" : "ARM32") + " Soloist 파일이 APK에 없습니다.");
            return;
        }
        getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                .edit()
                .putString(SpotifyConnectService.PREFERENCE_DEVICE_NAME, name)
                .putBoolean("soloist_running", true)
                .apply();
        Intent service = new Intent(this, SpotifyConnectService.class)
                .setAction(SpotifyConnectService.ACTION_START_SOLOIST)
                .putExtra(SpotifyConnectService.EXTRA_API_KEY, key);
        try {
            if (Build.VERSION.SDK_INT >= 26) Api26ServiceStarter.startForeground(this, service);
            else startService(service);
            apiKeyInput.setText("");
            startButton.setEnabled(false);
            statusView.setText("Soloist와 Android 오디오 경로를 초기화하는 중…");
        } catch (RuntimeException | LinkageError error) {
            getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                    .edit().putBoolean("soloist_running", false).apply();
            startButton.setEnabled(true);
            showUiError("리시버 서비스를 시작하지 못했습니다: " + error);
        }
    }

    private String apiKeyStorageHint() {
        if (SoloistApiKeyStore.hasSavedKey(this)) {
            return "API 키가 이 기기에 저장되어 있습니다. 입력란을 비워두면 저장된 키를 사용합니다.";
        }
        return Build.VERSION.SDK_INT >= 23
                ? "입력한 API 키는 Android Keystore로 암호화해 저장합니다."
                : "입력한 API 키는 앱 전용 저장소에 보관합니다. Spotify for Developers에서 본인 키를 발급하세요.";
    }

    private String currentCpuAbi() {
        if (Build.VERSION.SDK_INT >= 21) return Api21Platform.primaryAbi();
        String abi = Build.CPU_ABI;
        return abi == null ? "unknown" : abi.toLowerCase(java.util.Locale.US);
    }

    private boolean isArm64App() {
        if (Build.VERSION.SDK_INT >= 23) return Api23Process.is64Bit();
        String arch = System.getProperty("os.arch", "");
        return "aarch64".equalsIgnoreCase(arch) || "arm64".equalsIgnoreCase(arch);
    }

    private boolean hasBundledBinary(boolean arm64) {
        try {
            InputStream input = getAssets().open("soloist/" + (arm64 ? "soloist-arm64" : "soloist-arm32"));
            input.close();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void updateFileStatus() {
        File arm64 = new File(getFilesDir(), "soloist-arm64");
        File arm32 = new File(getFilesDir(), "soloist-arm32");
        boolean arm64Ready = arm64.isFile() || hasBundledBinary(true);
        boolean arm32Ready = arm32.isFile() || hasBundledBinary(false);
        String current = isArm64App() ? "ARM64" : "ARM32";
        boolean selectedReady = isArm64App() ? arm64Ready : arm32Ready;
        fileStatusView.setText("현재 앱 ABI: " + current + " · "
                + (selectedReady ? "Soloist 포함됨" : "해당 ABI 실행 파일 없음")
                + "\nARM64: " + (arm64Ready ? "준비됨" : "없음")
                + "    ARM32: " + (arm32Ready ? "준비됨" : "없음"));
    }

    private void startSocketPolling() {
        handler.removeCallbacks(socketPoll);
        handler.post(socketPoll);
    }

    private void stopSocketPolling() {
        handler.removeCallbacks(socketPoll);
        WebSocket old = webSocket;
        webSocket = null;
        connectedPort = null;
        if (old != null) old.close(1000, "activity paused");
    }

    private void connectToSoloistIfReady() {
        if (webSocket != null) return;
        File dataDir = new File(getFilesDir(), "soloist-data");
        File portFile = new File(dataDir, "ws.port");
        if (!portFile.isFile()) return;
        try {
            String port = readSmallFile(portFile).trim();
            int portNumber = Integer.parseInt(port);
            if (portNumber < 1 || portNumber > 65535) return;
            if (port.equals(connectedPort)) return;
            connectedPort = port;
            Request request = new Request.Builder().url("ws://127.0.0.1:" + portNumber).build();
            webSocket = webSocketClient.newWebSocket(request, new WebSocketListener() {
                @Override public void onOpen(WebSocket socket, Response response) {
                    consecutiveWebSocketFailures = 0;
                    socket.send("{\"type\":\"command\",\"command\":\"get_auth_state\"}");
                    socket.send("{\"type\":\"command\",\"command\":\"get_state\"}");
                    appendUiLog("Soloist WebSocket에 연결했습니다.");
                }

                @Override public void onMessage(WebSocket socket, String text) {
                    try {
                        handleSoloistEvent(new JSONObject(text));
                    } catch (Exception error) {
                        appendUiLog("Soloist 상태 메시지를 읽을 수 없습니다: " + error.getMessage());
                    }
                }

                @Override public void onFailure(WebSocket socket, Throwable error, Response response) {
                    if (webSocket == socket) webSocket = null;
                    connectedPort = null;
                    consecutiveWebSocketFailures++;
                    if (receiverRunning && consecutiveWebSocketFailures >= 5) {
                        appendUiLog("Soloist WebSocket이 5회 연결되지 않았습니다: "
                                + error.getMessage());
                        consecutiveWebSocketFailures = 0;
                    }
                }

                @Override public void onClosed(WebSocket socket, int code, String reason) {
                    if (webSocket == socket) webSocket = null;
                    connectedPort = null;
                }
            });
        } catch (Exception error) {
            appendUiLog("Soloist WebSocket 준비 오류: " + error.getMessage());
        }
    }

    private String readSmallFile(File file) throws Exception {
        InputStream input = new java.io.FileInputStream(file);
        try {
            StringBuilder value = new StringBuilder();
            byte[] bytes = new byte[128];
            int count;
            while ((count = input.read(bytes)) != -1) {
                for (int i = 0; i < count; i++) value.append((char) (bytes[i] & 0xff));
            }
            return value.toString();
        } finally {
            input.close();
        }
    }

    private void handleSoloistEvent(JSONObject event) {
        String type = event.optString("type", "");
        if ("auth_state".equals(type)) {
            boolean loggedIn = event.optBoolean("logged_in", false);
            runOnUiThread(() -> statusView.setText(loggedIn
                    ? "Spotify에 연결됨 · Spotify 앱에서 재생을 선택하세요."
                    : "같은 Wi-Fi의 Spotify 앱에서 이 기기를 선택해 페어링하세요."));
        } else if ("playback_state".equals(type) || "track_changed".equals(type)) {
            JSONObject item = event.optJSONObject("item");
            if (item != null) updateTrack(item, event.optString("status", ""));
        } else if ("playback_changed".equals(type)) {
            String state = event.optString("status", "");
            trackPlaying = "playing".equals(state);
            runOnUiThread(() -> {
                statusView.setText("재생 상태: " + state);
                if (playPauseButton != null) playPauseButton.setText(trackPlaying ? "일시정지" : "재생");
            });
        }
    }

    private void updateTrack(JSONObject item, String playbackStatus) {
        JSONObject decorations = item.optJSONObject("decorations");
        JSONObject identity = decorations == null ? null : decorations.optJSONObject("identity");
        String title = identity == null ? "" : identity.optString("name", "");
        String artists = joinCreators(item.optJSONArray("creators"));
        String album = "";
        String cover = "";
        if (decorations != null) {
            JSONObject parent = decorations.optJSONObject("parent");
            JSONObject parentEntity = parent == null ? null : parent.optJSONObject("entity");
            JSONObject albumDecorations = parentEntity == null ? null : parentEntity.optJSONObject("decorations");
            JSONObject albumIdentity = albumDecorations == null ? null : albumDecorations.optJSONObject("identity");
            if (albumIdentity != null) album = albumIdentity.optString("name", "");
            JSONObject visual = decorations.optJSONObject("visual_identity");
            JSONArray covers = visual == null ? null : visual.optJSONArray("cover");
            cover = selectBestCover(covers);
            if (cover.isEmpty() && albumDecorations != null) {
                JSONObject albumVisual = albumDecorations.optJSONObject("visual_identity");
                if (albumVisual != null) cover = selectBestCover(albumVisual.optJSONArray("cover"));
            }
        }
        final String finalTitle = title;
        final String finalArtists = artists;
        final String finalAlbum = album;
        final String finalCover = cover;
        trackPlaying = "playing".equals(playbackStatus);
        runOnUiThread(() -> {
            if (playPauseButton != null) playPauseButton.setText(trackPlaying ? "일시정지" : "재생");
            titleView.setText(finalTitle.isEmpty() ? "제목 정보 없음" : finalTitle);
            artistView.setText(finalArtists.isEmpty() ? "아티스트 정보 없음" : finalArtists);
            albumView.setText(finalAlbum.isEmpty() ? playbackStatus : finalAlbum);
            if (!finalCover.isEmpty() && !finalCover.equals(artworkUrl)) loadArtwork(finalCover);
            else if (finalCover.isEmpty()) {
                artworkUrl = null;
                artworkView.setImageDrawable(roundDrawable(COLOR_CARD, dp(12)));
            }
            if (!playbackStatus.isEmpty()) statusView.setText("Soloist · " + playbackStatus);
        });
    }

    private String selectBestCover(JSONArray covers) {
        if (covers == null) return "";
        String bestUrl = "";
        int bestRank = -1;
        for (int i = 0; i < covers.length(); i++) {
            JSONObject candidate = covers.optJSONObject(i);
            if (candidate == null) continue;
            String url = candidate.optString("url", "");
            if (url.isEmpty()) continue;
            String size = candidate.optString("size", "");
            int rank;
            if ("xlarge".equalsIgnoreCase(size) || "extra_large".equalsIgnoreCase(size)) rank = 4;
            else if ("large".equalsIgnoreCase(size)) rank = 3;
            else if ("default".equalsIgnoreCase(size)) rank = 2;
            else if ("small".equalsIgnoreCase(size)) rank = 1;
            else rank = 0;
            if (rank > bestRank) {
                bestRank = rank;
                bestUrl = url;
            }
        }
        return bestUrl;
    }

    private String joinCreators(JSONArray creators) {
        if (creators == null) return "";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < creators.length(); i++) {
            JSONObject entry = creators.optJSONObject(i);
            JSONObject entity = entry == null ? null : entry.optJSONObject("entity");
            JSONObject decorations = entity == null ? null : entity.optJSONObject("decorations");
            JSONObject identity = decorations == null ? null : decorations.optJSONObject("identity");
            String name = identity == null ? "" : identity.optString("name", "");
            if (name.isEmpty()) continue;
            if (result.length() > 0) result.append(", ");
            result.append(name);
        }
        return result.toString();
    }

    private void loadArtwork(String url) {
        artworkUrl = url;
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setUseCaches(true);
                InputStream input = connection.getInputStream();
                Bitmap bitmap;
                try { bitmap = BitmapFactory.decodeStream(input); } finally { input.close(); }
                if (bitmap != null && url.equals(artworkUrl)) {
                    runOnUiThread(() -> {
                        if (url.equals(artworkUrl)) artworkView.setImageBitmap(bitmap);
                    });
                }
            } catch (Exception error) {
                appendUiLog("앨범 아트 다운로드 실패: " + error.getMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }
        }, "SoloistArtwork").start();
    }

    private void sendCommand(String command) {
        WebSocket socket = webSocket;
        if (socket == null) {
            statusView.setText("Soloist 연결을 기다리는 중입니다.");
            return;
        }
        socket.send("{\"type\":\"command\",\"command\":\"" + command + "\"}");
    }

    private void displayLogs(String serviceLog) {
        if (logsView == null) return;
        StringBuilder text = new StringBuilder();
        if (serviceLog != null && !serviceLog.isEmpty()) text.append(serviceLog);
        if (localDiagnostics.length() > 0) {
            if (text.length() > 0) text.append('\n');
            text.append(localDiagnostics);
        }
        logsView.setText(text.length() == 0 ? "로그가 없습니다." : text.toString());
        if (logsVisible && logsScroll != null) logsScroll.post(() -> logsScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void appendUiLog(String message) {
        String entry = android.text.format.DateFormat.format("HH:mm:ss", System.currentTimeMillis())
                + "  " + message;
        if (localDiagnostics.length() > 8000) localDiagnostics.delete(0, localDiagnostics.length() - 6000);
        localDiagnostics.append(entry).append('\n');
        runOnUiThread(() -> displayLogs(SpotifyConnectService.readLogs(this)));
    }

    private void showUiError(String message) {
        appendUiLog(message);
        statusView.setText(message);
    }

    private LinearLayout card() {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setPadding(dp(15), dp(14), dp(15), dp(15));
        view.setBackgroundDrawable(roundDrawable(COLOR_CARD, dp(12)));
        return view;
    }

    private Button primaryButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(0xFF000000);
        button.setTextSize(13);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackgroundDrawable(roundDrawable(COLOR_GREEN, dp(24)));
        return button;
    }

    private Button smallButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(12);
        button.setBackgroundDrawable(roundDrawable(COLOR_BG, dp(20)));
        return button;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return view;
    }

    private GradientDrawable roundDrawable(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        return background;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @android.annotation.TargetApi(20)
    private static final class Api20Insets {
        static void install(ScrollView scrollView, final View content, final int horizontalPadding,
                            final int topPadding, final int bottomPadding) {
            scrollView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override public android.view.WindowInsets onApplyWindowInsets(
                        View view, android.view.WindowInsets insets) {
                    content.setPadding(horizontalPadding,
                            topPadding + insets.getSystemWindowInsetTop(),
                            horizontalPadding,
                            bottomPadding + insets.getSystemWindowInsetBottom());
                    return insets;
                }
            });
        }

        static void request(View view) {
            view.requestApplyInsets();
        }
    }

    @android.annotation.TargetApi(21)
    private static final class Api21Window {
        static void applySystemBarColors(android.view.Window window, int statusColor,
                                         int navigationColor) {
            window.setStatusBarColor(statusColor);
            window.setNavigationBarColor(navigationColor);
        }
    }

    @android.annotation.TargetApi(23)
    private static final class Api23Process {
        static boolean is64Bit() {
            return android.os.Process.is64Bit();
        }
    }

    @android.annotation.TargetApi(21)
    private static final class Api21Platform {
        static String primaryAbi() {
            String[] abis = Build.SUPPORTED_ABIS;
            return abis.length == 0 ? "unknown" : abis[0].toLowerCase(java.util.Locale.US);
        }
    }

    @android.annotation.TargetApi(26)
    private static final class Api26ServiceStarter {
        static void startForeground(Context context, Intent service) {
            context.startForegroundService(service);
        }
    }

    @android.annotation.TargetApi(33)
    private static final class Api33ReceiverRegistration {
        static void registerNotExported(SoloistMainActivity activity,
                                        BroadcastReceiver receiver, IntentFilter filter) {
            activity.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

}
