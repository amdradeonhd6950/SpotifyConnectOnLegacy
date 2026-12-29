package com.example.spotifyconnectonlegacy;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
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
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class SoloistMainActivity extends Activity {
    private static final int COLOR_GREEN = 0xFF1ED760;
    private static final int COLOR_BG = 0xFF121212;
    private static final int COLOR_CARD = 0xFF242424;
    private static final String QUEUE_LIMIT_KEY = "queue_display_limit";
    private static final int MAX_QUEUE_LIMIT = 50;
    private static final int QUEUE_BROADCAST_LIMIT = 10;
    private static final int REQUEST_ARM64 = 501;
    private static final int REQUEST_ARM32 = 502;
    private static final int REQUEST_SOLOIST_KEY_QR = 503;
    private static final int REQUEST_APP_FONT = 504;
    private static final Executor SOLOIST_IMPORTS = Executors.newSingleThreadExecutor();
    private static final Executor FONT_CHANGES = Executors.newSingleThreadExecutor();
    private static final int[] MAIN_MENU_LABELS = {
            R.string.fullscreen, R.string.visualizer_only, R.string.dock_background,
            R.string.graphics_test, R.string.visualizer_settings, R.string.equalizer,
            R.string.sleep_timer, R.string.scan_api_key, R.string.language, R.string.remote_volume,
            R.string.app_font
    };
    private static final String STATE_PAGE_SCROLL_Y = "page_scroll_y";
    private static final String STATE_DOCK_MODE = "dock_mode";
    private static final String STATE_VISUALIZER_ONLY = "dock_visualizer_only";
    private static final long DOCK_BACK_WINDOW_MS = 2500L;
    private static final String DOCK_BACKGROUND_KEY = "dock_background";
    private static final String DOCK_VISUALIZER_BACKGROUND_KEY = "dock_visualizer_background";
    private static final String DOCK_VIGNETTE_KEY = "dock_vignette";
    private static final String DOCK_TRANSPARENCY_KEY = "dock_transparency";
    private static final String DOCK_PANEL_TRANSPARENCY_KEY = "dock_panel_transparency";
    private static final int[] DOCK_BACKGROUNDS = {R.string.black, R.string.gray, R.string.afterimage,
            R.string.alchemy_random, R.string.artwork_blur, R.string.artwork_colors};
    private static final int DOCK_AFTERIMAGE = 2;
    private static final int DOCK_ALCHEMY = 3;
    private static final int DOCK_ALBUM_BLUR = 4;
    private static final int DOCK_ALBUM_COLOR = 5;
    private static final Wmp8Preset[] WMP8_EFFECTS = Wmp8Preset.values();
    private static final String DOCK_WMP8_PRESET_PREFIX = "dock_wmp8_preset_";
    private static final String DOCK_RENDER_FPS_KEY = "dock_render_fps";
    private static final String DOCK_FPS_LIMIT_KEY = "dock_fps_limit";
    private static final String DOCK_FPS_OVERLAY_KEY = "dock_fps_overlay";
    private static final String DOCK_REMOTE_VOLUME_ADDRESS_KEY = "dock_remote_volume_address";

    private VisualizerQuality visualizerQuality = VisualizerQuality.STANDARD;
    private SettingsDialog graphicsDialog;
    private Typeface appTypeface;
    private boolean changingFont;
    private boolean fontReloadRequested;

    private final Handler handler = new Handler();
    private final OkHttpClient webSocketClient = Build.VERSION.SDK_INT >= 9 ? new OkHttpClient() : null;
    private final StringBuilder localDiagnostics = new StringBuilder();

    private TextView statusView;
    private TextView fileStatusView;
    private boolean destroyed;
    private boolean importingSoloist;
    private TextView titleView;
    private TextView artistView;
    private TextView albumView;
    private TextView elapsedTimeView;
    private TextView durationTimeView;
    private WaveProgressBar playbackProgress;
    private TextView queueView;
    private Button queueLimitButton;
    private LinearLayout nextTrackRow;
    private TextView nextTrackTitle;
    private TextView nextTrackArtist;
    private ImageView nextTrackArtwork;
    private Bitmap nextTrackBitmap;
    private String nextTrackName = "";
    private JSONArray upcomingQueue;
    private int queueLimit;
    private int requestedQueueLimit;
    private boolean queueReplyPending;
    private boolean queueRequested;
    private String nextArtworkUrl = "";
    private ArtworkRequest nextArtworkCall;
    private ArtworkRequest currentArtworkCall;
    private String playbackUri = "";
    private long durationMs;
    private long positionMs;
    private long positionElapsedMs;
    private double positionSpeed;
    private final Runnable playbackTick = this::renderPlaybackProgress;
    private TextView logsView;
    private TextView apiKeyHintView;
    private EditText deviceNameInput;
    private EditText apiKeyInput;
    private ImageView artworkView;
    private Bitmap currentArtwork;
    private FrameLayout screenRoot;
    private FrameLayout dockContainer;
    private LinearLayout dockLayout;
    private LinearLayout dockControls;
    private LinearLayout dockMetadata;
    private LinearLayout dockTransport;
    private LinearLayout dockRhythmHeader;
    private ScrollView dockControlScroll;
    private boolean dockUsesRhythmLayout;
    private DockVisualizer dockVisualizer;
    private Wmp8Visualizer dockWmp8Visualizer;
    private EnergyBlissVisualizer dockEnergyBliss;
    private RhythmWavesVisualizer dockRhythmWaves;
    private SonyVisualizer dockSonyVisualizer;
    private boolean sonyVisualizerAvailable;
    private boolean energyBlissAvailable;
    private boolean rhythmWavesAvailable;
    private TextView dockFpsView;
    private TextView remoteVolumeLink;
    private TextView dockRemoteVolumeLink;
    private SettingsDialog remotePairingDialog;
    private RemoteVolumeServer.Pairing shownRemotePairing;
    private final Runnable checkRemotePairing = this::refreshRemotePairing;
    private View dockFpsSource;
    private final Runnable dockFpsUpdate = this::updateDockFps;
    private int dockFpsLimit;
    private boolean showDockFps;
    private boolean showDockRemoteVolumeAddress;
    private long lastFpsCount;
    private long lastFpsTime;
    private boolean dockRefreshRequested;
    private float previousRefreshRate;
    private FrameLayout dockBackdrop;

    private View dockBackgroundDimmer;
    private DockCoverBackdrop dockCoverBackdrop;
    private DockCoverBackdrop.Vignette dockVignette;
    private int dockBackground;
    private int dockVisualizerBackground;
    private int dockTransparency;
    private int dockPanelTransparency;
    private boolean dockVignetteEnabled;
    private boolean activityResumed;
    private TextView dockTitle;
    private TextView dockArtist;
    private TextView dockAlbum;
    private String currentAlbumName = "";
    private ImageView dockArtwork;
    private LinearLayout dockNextCard;
    private ImageView dockNextArtwork;
    private TextView dockNextTitle;
    private TextView dockNextArtist;
    private WaveProgressBar dockProgress;
    private TextView dockElapsedTime;
    private TextView dockDurationTime;
    private android.widget.ImageButton dockPrevious;
    private android.widget.ImageButton dockPlayPause;
    private android.widget.ImageButton dockNext;
    private boolean dockMode;
    private boolean dockVisualizerOnly;
    private long lastDockBack = -1L;
    private int normalSystemUiVisibility;
    private Runnable unregisterDockBack;
    private ScrollView pageScroll;
    private ScrollView logsScroll;
    private boolean draggingLogs;
    private Button startButton;
    private android.widget.ImageButton playPauseButton;
    private Bitmap playIcon;
    private Bitmap pauseIcon;
    private Button deleteSavedKeyButton;
    private boolean receiverRunning;
    private boolean trackPlaying;
    private boolean receiverRegistered;
    private boolean logsVisible;
    private String artworkUrl;
    private long artworkRetryAfter;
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
            if (intent.hasExtra(AppFont.EXTRA_CHANGED) && refreshAppFont()) return;
            String state = intent.getStringExtra(SpotifyConnectService.EXTRA_STATE);
            if (state != null) {
                statusView.setText(state);
                receiverRunning = intent.getBooleanExtra(SpotifyConnectService.EXTRA_RUNNING, false);
                updateDockKeepScreenOn();
                startButton.setEnabled(!receiverRunning);
                startButton.setText(receiverRunning ? tr(R.string.receiver_running) : tr(R.string.start_receiver));
                if (receiverRunning) startSocketPolling();
                else {
                    stopSocketPolling();
                    resetPlaybackProgress();
                    showQueue(null);
                }
            }
            if (state != null || intent.hasExtra(SpotifyConnectService.EXTRA_REMOTE_VOLUME_CHANGED)) {
                refreshRemoteVolumeLinks();
                refreshRemotePairing();
            }
            String snapshot = intent.getStringExtra(SpotifyConnectService.EXTRA_LOG);
            if (snapshot != null) displayLogs(snapshot);
        }
    };

    private android.content.res.Resources languageResources;

    private String tr(int message, Object... args) {
        return args.length == 0 ? languageResources.getString(message)
                : languageResources.getString(message, args);
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        languageResources = AppLanguage.resources(this);
        appTypeface = AppFont.current(this);
        if (Build.VERSION.SDK_INT >= 21) {
            Api21Window.applySystemBarColors(getWindow(), COLOR_BG, 0xFF000000);
        }
        android.content.SharedPreferences preferences =
                getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE);
        try (InputStream ignored = getAssets().open("energy-bliss/sky.png")) {
            energyBlissAvailable = true;
        } catch (java.io.IOException missingLocalAssets) {
            energyBlissAvailable = false;
        }
        rhythmWavesAvailable = Build.VERSION.SDK_INT >= 9 && RhythmWavesVisualizer.isSupported(this);
        sonyVisualizerAvailable = SonyVisualizer.isSupported(this);
        int savedBackground = preferences.getInt(DOCK_BACKGROUND_KEY, 0);
        dockBackground = isDockBackgroundAvailable(savedBackground) ? savedBackground : 0;
        int savedVisualizer = preferences.getInt(DOCK_VISUALIZER_BACKGROUND_KEY, dockBackground);
        dockVisualizerBackground = isVisualizerBackground(savedVisualizer) ? savedVisualizer : DOCK_ALCHEMY;
        dockTransparency = Math.max(0, Math.min(100, preferences.getInt(DOCK_TRANSPARENCY_KEY, 0)));
        dockPanelTransparency = Math.max(-1, Math.min(100,
                preferences.getInt(DOCK_PANEL_TRANSPARENCY_KEY, -1)));
        dockVignetteEnabled = preferences.getBoolean(DOCK_VIGNETTE_KEY, false);
        visualizerQuality = VisualizerQuality.fromFps(
                preferences.getInt(DOCK_RENDER_FPS_KEY, VisualizerQuality.STANDARD.fps));
        dockFpsLimit = VisualizerQuality.normalizeFrameLimit(preferences.getInt(DOCK_FPS_LIMIT_KEY, 0));
        showDockFps = preferences.getBoolean(DOCK_FPS_OVERLAY_KEY, false);
        showDockRemoteVolumeAddress = preferences.getBoolean(DOCK_REMOTE_VOLUME_ADDRESS_KEY, true);
        buildScreen();
        DraftInputs draft = (DraftInputs) getLastNonConfigurationInstance();
        if (draft != null) {
            deviceNameInput.setText(draft.deviceName);
            apiKeyInput.setText(draft.apiKey);
            if (draft.importingSoloist) {
                importingSoloist = true;
                SOLOIST_IMPORTS.execute(() -> handler.post(() -> {
                    if (destroyed) return;
                    importingSoloist = false;
                    updateFileStatus();
                }));
            }
        }
        SpotifyConnectService.refreshLanguage();
        if (savedInstanceState != null) {
            int savedScrollY = savedInstanceState.getInt(STATE_PAGE_SCROLL_Y, 0);
            if (savedScrollY > 0) pageScroll.post(() -> pageScroll.scrollTo(0, savedScrollY));
            if (savedInstanceState.getBoolean(STATE_DOCK_MODE)) {
                enterDockMode(savedInstanceState.getBoolean(STATE_VISUALIZER_ONLY));
            }
        }
    }

    @SuppressWarnings("UnspecifiedRegisterReceiverFlag")
    @Override protected void onResume() {
        super.onResume();
        if (refreshAppFont()) return;
        activityResumed = true;
        sonyVisualizerAvailable = SonyVisualizer.isSupported(this);
        applyDockBackground();
        updateTitleMarquees();
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        IntentFilter filter = new IntentFilter(SpotifyConnectService.ACTION_UPDATE);
        if (Build.VERSION.SDK_INT >= 33) {
            Api33ReceiverRegistration.registerNotExported(this, updates, filter);
        } else {
            registerReceiver(updates, filter);
        }
        receiverRegistered = true;
        displayLogs(SpotifyConnectService.readLogs(this));
        boolean wasRunning = receiverRunning;
        receiverRunning = SpotifyConnectService.hasRunningReceiver();
        refreshRemoteVolumeLinks();
        refreshRemotePairing();
        updateDockKeepScreenOn();
        startButton.setEnabled(!receiverRunning);
        startButton.setText(receiverRunning ? tr(R.string.receiver_running) : tr(R.string.start_receiver));
        if (receiverRunning) {
            statusView.setText(tr(R.string.checking_receiver));
            startSocketPolling();
        } else if (wasRunning) {
            statusView.setText(tr(R.string.stopped));
            resetPlaybackProgress();
        }
    }

    @Override protected void onPause() {
        activityResumed = false;
        dismissRemotePairing();
        if (graphicsDialog != null) graphicsDialog.dismiss();
        applyDockBackground();
        updateTitleMarquees();
        lastDockBack = -1L;
        if (receiverRegistered) {
            unregisterReceiver(updates);
            receiverRegistered = false;
        }
        stopSocketPolling();
        super.onPause();
    }

    private static final class DraftInputs {
        final String deviceName;
        final String apiKey;
        final boolean importingSoloist;

        DraftInputs(String deviceName, String apiKey, boolean importingSoloist) {
            this.deviceName = deviceName;
            this.apiKey = apiKey;
            this.importingSoloist = importingSoloist;
        }
    }

    @Override public Object onRetainNonConfigurationInstance() {
        // Keep edits in memory across recreation, especially the unsaved API key.
        return new DraftInputs(deviceNameInput.getText().toString(),
                apiKeyInput.getText().toString(), importingSoloist);
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        if (pageScroll != null) outState.putInt(STATE_PAGE_SCROLL_Y, pageScroll.getScrollY());
        outState.putBoolean(STATE_DOCK_MODE, dockMode);
        outState.putBoolean(STATE_VISUALIZER_ONLY, dockVisualizerOnly);
        super.onSaveInstanceState(outState);
    }

    private void buildScreen() {
        pageScroll = new ScrollView(this);
        pageScroll.setFillViewport(true);
        pageScroll.setBackgroundColor(COLOR_BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        // Keep initial focus on the page so the device-name input does not summon
        // the keyboard just because it is the first focusable control on screen.
        page.setFocusableInTouchMode(true);
        int horizontalPadding = dp(22);
        int baseTopPadding = dp(18);
        int baseBottomPadding = dp(24);
        page.setPadding(horizontalPadding, baseTopPadding, horizontalPadding, baseBottomPadding);
        pageScroll.addView(page);
        if (Build.VERSION.SDK_INT >= 35) {
            Api30PageInsets.install(pageScroll);
        } else if (Build.VERSION.SDK_INT >= 20) {
            Api20Insets.install(pageScroll, page, horizontalPadding, baseTopPadding,
                    baseBottomPadding);
        }

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text("●", 22, COLOR_GREEN, true);
        brand.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(36)));
        brand.addView(text("Spotify Connect", 19, 0xFFFFFFFF, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        android.widget.ImageButton overflow = transportButton(tr(R.string.menu), createOverflowIcon());
        brand.addView(overflow, params(dp(48), dp(48)));
        overflow.setOnClickListener(this::showMainMenu);
        page.addView(brand);
        TextView subtitle = text("ON LEGACY  ·  SPOTIFY SOLOIST", 11, 0xFFB3B3B3, true);
        LinearLayout.LayoutParams subtitleParams = params(-1, -2);
        subtitleParams.topMargin = dp(3);
        page.addView(subtitle, subtitleParams);

        artworkView = new ImageView(this) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                if (MeasureSpec.getMode(widthSpec) == MeasureSpec.EXACTLY) {
                    int width = MeasureSpec.getSize(widthSpec);
                    super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY));
                } else {
                    super.onMeasure(widthSpec, heightSpec);
                }
            }
        };
        artworkView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        artworkView.setImageDrawable(roundDrawable(COLOR_CARD, dp(12)));
        LinearLayout.LayoutParams artworkParams = params(-1, -2);
        artworkParams.topMargin = dp(22);
        page.addView(artworkView, artworkParams);

        LinearLayout trackCard = card();
        LinearLayout.LayoutParams trackParams = params(-1, -2);
        trackParams.topMargin = dp(14);
        page.addView(trackCard, trackParams);
        trackCard.addView(text(tr(R.string.now_playing), 12, COLOR_GREEN, true));
        titleView = text(tr(R.string.select_spotify_device), 20, 0xFFFFFFFF, true);
        configureTitleMarquee(titleView);
        LinearLayout.LayoutParams titleParams = params(-1, -2);
        titleParams.topMargin = dp(8);
        trackCard.addView(titleView, titleParams);
        artistView = text(tr(R.string.artist_pending), 15, 0xFFB3B3B3, false);
        LinearLayout.LayoutParams artistParams = params(-1, -2);
        artistParams.topMargin = dp(5);
        trackCard.addView(artistView, artistParams);
        albumView = text(tr(R.string.album_pending), 13, 0xFF808080, false);
        LinearLayout.LayoutParams albumParams = params(-1, -2);
        albumParams.topMargin = dp(3);
        trackCard.addView(albumView, albumParams);

        playbackProgress = new WaveProgressBar(this, COLOR_GREEN);
        playbackProgress.setMax(1000);
        playbackProgress.setContentDescription(tr(R.string.playback_progress));
        LinearLayout.LayoutParams progressParams = params(-1, dp(12));
        progressParams.topMargin = dp(16);
        trackCard.addView(playbackProgress, progressParams);

        LinearLayout times = new LinearLayout(this);
        LinearLayout.LayoutParams timeParams = params(-1, -2);
        timeParams.topMargin = dp(5);
        trackCard.addView(times, timeParams);
        elapsedTimeView = text("0:00", 12, 0xFFB3B3B3, false);
        durationTimeView = text("--:--", 12, 0xFFB3B3B3, false);
        durationTimeView.setGravity(Gravity.RIGHT);
        times.addView(elapsedTimeView, new LinearLayout.LayoutParams(0, -2, 1f));
        times.addView(durationTimeView, new LinearLayout.LayoutParams(0, -2, 1f));

        LinearLayout transport = new LinearLayout(this);
        transport.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams transportParams = params(-1, dp(64));
        transportParams.topMargin = dp(6);
        trackCard.addView(transport, transportParams);
        android.widget.ImageButton previous = transportButton(tr(R.string.previous_track),
                PlaybackIcons.load(this, R.drawable.transport_previous, 27));
        playIcon = PlaybackIcons.load(this, R.drawable.transport_play, 56);
        pauseIcon = PlaybackIcons.load(this, R.drawable.transport_pause, 56);
        playPauseButton = transportButton(tr(R.string.play), playIcon);
        android.widget.ImageButton next = transportButton(tr(R.string.next_track),
                PlaybackIcons.load(this, R.drawable.transport_next, 27));
        transport.addView(previous, params(dp(48), dp(48)));
        LinearLayout.LayoutParams centerControl = params(dp(64), dp(64));
        centerControl.leftMargin = dp(13);
        centerControl.rightMargin = dp(13);
        transport.addView(playPauseButton, centerControl);
        transport.addView(next, params(dp(48), dp(48)));
        previous.setOnClickListener(v -> sendCommand("skip_prev"));
        playPauseButton.setOnClickListener(v -> sendCommand(trackPlaying ? "pause" : "play"));
        next.setOnClickListener(v -> sendCommand("skip_next"));

        addQueueSection(trackCard);

        remoteVolumeLink = createRemoteVolumeLink();
        LinearLayout.LayoutParams remoteLinkParams = params(-2, -2);
        remoteLinkParams.topMargin = dp(6);
        page.addView(remoteVolumeLink, remoteLinkParams);

        LinearLayout setupCard = card();
        LinearLayout.LayoutParams setupParams = params(-1, -2);
        setupParams.topMargin = dp(16);
        page.addView(setupCard, setupParams);
        setupCard.addView(text(tr(R.string.device_settings), 15, 0xFFFFFFFF, true));

        deviceNameInput = new EditText(this);
        deviceNameInput.setSingleLine(true);
        deviceNameInput.setTextSize(15);
        deviceNameInput.setTextColor(0xFFFFFFFF);
        deviceNameInput.setHintTextColor(0xFF888888);
        deviceNameInput.setHint(tr(R.string.device_name_hint));
        deviceNameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        AppFont.apply(deviceNameInput, appTypeface);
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
        apiKeyInput.setHint(tr(R.string.api_key_hint));
        apiKeyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AppFont.apply(apiKeyInput, appTypeface);
        apiKeyInput.setSaveEnabled(false);
        if (Build.VERSION.SDK_INT >= 26) {
            apiKeyInput.setImeOptions(apiKeyInput.getImeOptions()
                    | android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        }
        apiKeyInput.setPadding(dp(12), dp(8), dp(12), dp(8));
        apiKeyInput.setBackgroundDrawable(roundDrawable(COLOR_BG, dp(8)));
        LinearLayout.LayoutParams keyParams = params(-1, dp(48));
        keyParams.topMargin = dp(8);
        setupCard.addView(apiKeyInput, keyParams);

        Button scanKeyButton = smallButton(tr(R.string.scan_api_key));
        LinearLayout.LayoutParams scanKeyParams = params(-1, dp(44));
        scanKeyParams.topMargin = dp(6);
        if (Build.VERSION.SDK_INT >= 9) setupCard.addView(scanKeyButton, scanKeyParams);
        scanKeyButton.setOnClickListener(v -> scanSoloistKey());

        apiKeyHintView = text(apiKeyStorageHint(), 11, 0xFF888888, false);
        LinearLayout.LayoutParams keyHintParams = params(-1, -2);
        keyHintParams.topMargin = dp(6);
        setupCard.addView(apiKeyHintView, keyHintParams);

        deleteSavedKeyButton = smallButton(tr(R.string.delete_key));
        LinearLayout.LayoutParams deleteKeyParams = params(-1, dp(40));
        deleteKeyParams.topMargin = dp(6);
        setupCard.addView(deleteSavedKeyButton, deleteKeyParams);
        deleteSavedKeyButton.setEnabled(SoloistApiKeyStore.hasSavedKey(this));
        deleteSavedKeyButton.setOnClickListener(v -> {
            try {
                SoloistApiKeyStore.clear(this);
                apiKeyHintView.setText(apiKeyStorageHint());
                deleteSavedKeyButton.setEnabled(false);
                appendUiLog(tr(R.string.key_deleted));
            } catch (Exception error) {
                showUiError(tr(R.string.key_delete_error, error.getMessage()));
            }
        });

        fileStatusView = text("", 12, 0xFFB3B3B3, false);
        LinearLayout.LayoutParams fileStatusParams = params(-1, -2);
        fileStatusParams.topMargin = dp(12);
        setupCard.addView(fileStatusView, fileStatusParams);

        Button importCurrent = smallButton(tr(R.string.import_soloist));
        LinearLayout.LayoutParams importCurrentParams = params(-1, dp(46));
        importCurrentParams.topMargin = dp(8);
        setupCard.addView(importCurrent, importCurrentParams);
        importCurrent.setOnClickListener(v -> chooseSoloistFile(isArm64App() ? REQUEST_ARM64 : REQUEST_ARM32));

        LinearLayout otherAbiRow = new LinearLayout(this);
        LinearLayout.LayoutParams otherAbiParams = params(-1, dp(44));
        otherAbiParams.topMargin = dp(6);
        setupCard.addView(otherAbiRow, otherAbiParams);
        Button importArm64 = smallButton(tr(R.string.replace_arm64));
        Button importArm32 = smallButton(tr(R.string.replace_arm32));
        otherAbiRow.addView(importArm64, new LinearLayout.LayoutParams(0, -1, 1f));
        LinearLayout.LayoutParams arm32Params = new LinearLayout.LayoutParams(0, -1, 1f);
        arm32Params.leftMargin = dp(6);
        otherAbiRow.addView(importArm32, arm32Params);
        importArm64.setOnClickListener(v -> chooseSoloistFile(REQUEST_ARM64));
        importArm32.setOnClickListener(v -> chooseSoloistFile(REQUEST_ARM32));

        TextView importHint = text(tr(R.string.import_hint),
                11, 0xFF888888, false);
        LinearLayout.LayoutParams importHintParams = params(-1, -2);
        importHintParams.topMargin = dp(7);
        setupCard.addView(importHint, importHintParams);

        statusView = text(tr(R.string.same_wifi), 13, 0xFFB3B3B3, false);
        LinearLayout.LayoutParams statusParams = params(-1, -2);
        statusParams.topMargin = dp(14);
        page.addView(statusView, statusParams);

        startButton = primaryButton(tr(R.string.start_receiver));
        LinearLayout.LayoutParams startParams = params(-1, dp(52));
        startParams.topMargin = dp(12);
        page.addView(startButton, startParams);
        startButton.setOnClickListener(v -> startSoloist());

        Button stopButton = smallButton(tr(R.string.stop_receiver));
        LinearLayout.LayoutParams stopParams = params(-1, dp(46));
        stopParams.topMargin = dp(8);
        page.addView(stopButton, stopParams);
        stopButton.setOnClickListener(v -> {
            stopService(new Intent(this, SpotifyConnectService.class));
            receiverRunning = false;
            stopSocketPolling();
            statusView.setText(tr(R.string.stop_requested));
        });

        LinearLayout logCard = card();
        LinearLayout.LayoutParams logCardParams = params(-1, -2);
        logCardParams.topMargin = dp(16);
        page.addView(logCard, logCardParams);
        LinearLayout logHeader = new LinearLayout(this);
        logHeader.setGravity(Gravity.CENTER_VERTICAL);
        logCard.addView(logHeader, params(-1, dp(40)));
        logHeader.addView(text(tr(R.string.run_logs), 14, 0xFFFFFFFF, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        Button clearLogs = smallButton(tr(R.string.clear));
        logHeader.addView(clearLogs, params(dp(76), dp(38)));
        clearLogs.setOnClickListener(v -> {
            SpotifyConnectService.clearLogs(this);
            localDiagnostics.setLength(0);
            displayLogs("");
        });
        Button copyLogs = smallButton(tr(R.string.copy));
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(dp(62), dp(38));
        copyParams.leftMargin = dp(6);
        logHeader.addView(copyLogs, copyParams);
        copyLogs.setOnClickListener(v -> {
            String logText = logsView == null ? "" : logsView.getText().toString();
            if (logText.length() == 0 || tr(R.string.no_logs).contentEquals(logText)) {
                Toast.makeText(this, tr(R.string.no_logs_copy), Toast.LENGTH_SHORT).show();
                return;
            }
            if (copyLogsToClipboard(logText)) {
                Toast.makeText(this, tr(R.string.logs_copied), Toast.LENGTH_SHORT).show();
            }
        });
        Button toggleLogs = primaryButton(tr(R.string.view_logs));
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(dp(92), dp(38));
        toggleParams.leftMargin = dp(6);
        logHeader.addView(toggleLogs, toggleParams);

        logsScroll = new ScrollView(this) {
            @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
                int action = event.getActionMasked();
                if (action == android.view.MotionEvent.ACTION_DOWN
                        && getChildCount() > 0 && getChildAt(0).getHeight() > getHeight()) {
                    draggingLogs = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                boolean handled = super.dispatchTouchEvent(event);
                if (!handled || action == android.view.MotionEvent.ACTION_UP
                        || action == android.view.MotionEvent.ACTION_CANCEL) {
                    draggingLogs = false;
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return handled;
            }
        };
        logsScroll.setVisibility(View.GONE);
        logsScroll.setBackgroundDrawable(roundDrawable(COLOR_BG, dp(8)));
        logsView = text(tr(R.string.no_logs), 11, 0xFFD1D5DB, false);
        logsView.setTypeface(appTypeface == null ? Typeface.MONOSPACE : appTypeface);
        // Keep selection disabled so background log refreshes do not steal focus on
        // old Android; the header's copy button copies the complete visible log.
        if (Build.VERSION.SDK_INT >= 11) logsView.setTextIsSelectable(false);
        logsView.setFocusable(false);
        logsView.setFocusableInTouchMode(false);
        logsView.setPadding(dp(10), dp(10), dp(10), dp(10));
        logsScroll.addView(logsView);
        LinearLayout.LayoutParams logsParams = params(-1, dp(190));
        logsParams.topMargin = dp(8);
        logCard.addView(logsScroll, logsParams);
        toggleLogs.setOnClickListener(v -> {
            logsVisible = !logsVisible;
            logsScroll.setVisibility(logsVisible ? View.VISIBLE : View.GONE);
            toggleLogs.setText(logsVisible ? tr(R.string.hide_logs) : tr(R.string.view_logs));
            if (logsVisible) displayLogs(SpotifyConnectService.readLogs(this));
        });

        TextView limitation = text(tr(R.string.playback_limitation),
                11, 0xFF888888, false);
        LinearLayout.LayoutParams limitationParams = params(-1, -2);
        limitationParams.topMargin = dp(14);
        page.addView(limitation, limitationParams);

        screenRoot = new FrameLayout(this);
        screenRoot.addView(pageScroll, new FrameLayout.LayoutParams(-1, -1));
        setContentView(screenRoot);
        page.requestFocus();
        getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        if (Build.VERSION.SDK_INT >= 20) Api20Insets.request(pageScroll);
        updateFileStatus();
    }

    @SuppressWarnings("deprecation")
    private boolean copyLogsToClipboard(String logText) {
        if (Build.VERSION.SDK_INT >= 11) {
            return Api11Clipboard.copy(this, tr(R.string.soloist_logs), logText);
        }
        android.text.ClipboardManager clipboard =
                (android.text.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard == null) return false;
        clipboard.setText(logText);
        return true;
    }

    @android.annotation.TargetApi(11)
    private static final class Api11Clipboard {
        static boolean copy(Context context, String label, String text) {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(CLIPBOARD_SERVICE);
            if (clipboard == null) return false;
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text));
            return true;
        }
    }

    private void showMainMenu(View anchor) {
        if (Build.VERSION.SDK_INT >= 11) {
            showPopupMenu(anchor);
            return;
        }
        final int[] actions = Build.VERSION.SDK_INT >= 9
                ? new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11}
                : new int[]{1, 2, 3, 5, 6, 7, 9, 11};
        CharSequence[] choices = new CharSequence[actions.length];
        for (int index = 0; index < actions.length; index++) {
            choices[index] = AppFont.menuTitle(tr(MAIN_MENU_LABELS[actions[index] - 1]), appTypeface);
        }
        new android.app.AlertDialog.Builder(this)
                .setItems(choices, (dialog, index) -> selectMainMenuAction(actions[index]))
                .show();
    }

    @android.annotation.TargetApi(11)
    private void showPopupMenu(View anchor) {
        android.widget.PopupMenu menu = new android.widget.PopupMenu(this, anchor);
        for (int index = 0; index < MAIN_MENU_LABELS.length; index++) {
            menu.getMenu().add(0, index + 1, index,
                    AppFont.menuTitle(tr(MAIN_MENU_LABELS[index]), appTypeface));
        }
        menu.setOnMenuItemClickListener(item -> selectMainMenuAction(item.getItemId()));
        menu.show();
    }

    private boolean selectMainMenuAction(int id) {
        switch (id) {
            case 1: enterDockMode(false); return true;
            case 2: enterDockMode(true); return true;
            case 3: chooseDockBackground(); return true;
            case 4:
                if (Build.VERSION.SDK_INT >= 9) showGraphicsPerformance();
                return true;
            case 5: showVisualizerSettings(); return true;
            case 6: showEqualizerSettings(); return true;
            case 7: showSleepTimer(); return true;
            case 8:
                if (Build.VERSION.SDK_INT >= 9) scanSoloistKey();
                return true;
            case 9: showLanguageSettings(); return true;
            case 10: showRemoteVolume(); return true;
            case 11: showAppFontSettings(); return true;
            default: return false;
        }
    }

    private void scanSoloistKey() {
        startActivityForResult(new Intent(this, SoloistKeyScannerActivity.class),
                REQUEST_SOLOIST_KEY_QR);
    }

    private void showLanguageSettings() {
        int selected = AppLanguage.selection(this);
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.language));
        dialog.addChoices(AppLanguage.choices(languageResources), selected, (picker, choice) -> {
            picker.dismiss();
            if (choice != selected) {
                AppLanguage.select(this, choice);
                reloadActivity();
            }
        });
        dialog.addCloseAction(tr(R.string.close));
        dialog.show();
    }

    private void reloadActivity() {
        if (Build.VERSION.SDK_INT >= 11) {
            recreate();
        } else {
            Intent restart = getIntent();
            finish();
            startActivity(restart);
        }
    }

    private boolean refreshAppFont() {
        if (appTypeface == AppFont.current(this)) return false;
        if (!fontReloadRequested) {
            fontReloadRequested = true;
            reloadActivity();
        }
        return true;
    }

    private void showAppFontSettings() {
        if (changingFont) return;
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.app_font));
        boolean custom = appTypeface != null;
        dialog.addLabel(tr(custom ? R.string.app_font_custom : R.string.app_font_system), 0);
        dialog.addChoices(new String[]{tr(R.string.app_font_choose)}, -1, (picker, choice) -> {
            picker.dismiss();
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            try {
                startActivityForResult(Intent.createChooser(intent, tr(R.string.app_font_choose)),
                        REQUEST_APP_FONT);
            } catch (android.content.ActivityNotFoundException error) {
                showUiError(tr(R.string.file_picker_error, error.getMessage()));
            }
        });
        if (custom) {
            dialog.addAction(tr(R.string.app_font_reset), false, view -> {
                dialog.dismiss();
                changeAppFont(null);
            });
        }
        dialog.addCloseAction(tr(R.string.close));
        dialog.show();
    }

    private void changeAppFont(Uri uri) {
        changingFont = true;
        Context app = getApplicationContext();
        FONT_CHANGES.execute(() -> {
            try {
                if (uri == null) AppFont.reset(app);
                else AppFont.install(app, uri);
            } catch (IOException | RuntimeException error) {
                handler.post(() -> {
                    changingFont = false;
                    if (!destroyed) {
                        showUiError(tr(uri == null ? R.string.app_font_reset_error
                                : R.string.app_font_import_error));
                    }
                });
                return;
            }
            handler.post(() -> changingFont = false);
            app.sendBroadcast(new Intent(SpotifyConnectService.ACTION_UPDATE)
                    .setPackage(app.getPackageName()).putExtra(AppFont.EXTRA_CHANGED, true));
        });
    }

    private TextView createRemoteVolumeLink() {
        TextView link = text("", 14, COLOR_GREEN, true);
        link.setPaintFlags(link.getPaintFlags() | android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        link.setPadding(dp(10), dp(6), dp(10), dp(6));
        link.setMinHeight(dp(48));
        link.setGravity(Gravity.CENTER_VERTICAL);
        link.setVisibility(View.GONE);
        link.setFocusable(true);
        link.setOnClickListener(view -> {
            String url = SpotifyConnectService.remoteVolumeUrl();
            if (url == null) {
                refreshRemoteVolumeLinks();
                return;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (android.content.ActivityNotFoundException ignored) {
                showRemoteVolume();
            }
        });
        link.setOnLongClickListener(view -> {
            showRemoteVolume();
            return true;
        });
        return link;
    }

    private void refreshRemoteVolumeLinks() {
        String url = SpotifyConnectService.remoteVolumeUrl();
        String address = url == null ? null : "http://" + Uri.parse(url).getAuthority();
        updateRemoteVolumeLink(remoteVolumeLink, address);
        updateRemoteVolumeLink(dockRemoteVolumeLink, showDockRemoteVolumeAddress ? address : null);
    }

    private void updateRemoteVolumeLink(TextView link, String address) {
        if (link == null) return;
        link.setText(address);
        link.setContentDescription(address == null ? null : tr(R.string.remote_volume) + " " + address);
        link.setVisibility(address == null ? View.GONE : View.VISIBLE);
    }

    private void refreshRemotePairing() {
        RemoteVolumeServer.Pairing request = activityResumed && !isFinishing()
                ? SpotifyConnectService.remoteVolumePairing() : null;
        if (request == shownRemotePairing) return;
        dismissRemotePairing();
        if (request == null) return;

        shownRemotePairing = request;
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.remote_volume));
        remotePairingDialog = dialog;
        dialog.addLabel(tr(R.string.remote_volume_pair_request, request.code), 0);
        dialog.addAction(tr(R.string.remote_volume_pair_deny), false,
                view -> resolveRemotePairing(request, false));
        dialog.addAction(tr(R.string.remote_volume_pair_approve), true,
                view -> resolveRemotePairing(request, true));
        dialog.setOnCancelListener(ignored -> resolveRemotePairing(request, false));
        dialog.show();
        handler.postDelayed(checkRemotePairing, request.remainingMillis() + 1L);
    }

    private void resolveRemotePairing(RemoteVolumeServer.Pairing request, boolean approved) {
        SpotifyConnectService.resolveRemoteVolumePairing(request, approved);
        refreshRemotePairing();
    }

    private void dismissRemotePairing() {
        handler.removeCallbacks(checkRemotePairing);
        shownRemotePairing = null;
        if (remotePairingDialog != null) {
            remotePairingDialog.dismiss();
            remotePairingDialog = null;
        }
    }

    private void showRemoteVolume() {
        if (!SpotifyConnectService.hasRunningReceiver()) {
            Toast.makeText(this, tr(R.string.remote_volume_requires_receiver), Toast.LENGTH_SHORT).show();
            return;
        }
        String url = SpotifyConnectService.remoteVolumeUrl();
        if (url == null) {
            showRemoteVolumePort(false);
            return;
        }

        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.remote_volume));
        dialog.addLabel(tr(R.string.remote_volume_open), 0);
        addRemoteVolumeQr(dialog, url);
        dialog.addLabel(url, 8);
        dialog.addChoices(new String[]{tr(R.string.remote_volume_change_port)}, -1, (picker, choice) -> {
            picker.dismiss();
            showRemoteVolumePort(true);
        });
        dialog.addAction(tr(R.string.copy), true, view -> {
            if (Build.VERSION.SDK_INT >= 11) {
                Api11Clipboard.copy(this, tr(R.string.remote_volume), url);
            } else {
                android.text.ClipboardManager clipboard =
                        (android.text.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null) clipboard.setText(url);
            }
        });
        dialog.addAction(tr(R.string.remote_volume_disable), false, view -> {
            SpotifyConnectService.disableRemoteVolume();
            dialog.dismiss();
        });
        dialog.addCloseAction(tr(R.string.close));
        dialog.show();
    }

    private void showRemoteVolumePort(boolean enabled) {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.remote_volume));
        if (!enabled) dialog.addLabel(tr(R.string.remote_volume_setup), 0);
        dialog.addLabel(tr(R.string.remote_volume_port_hint), enabled ? 0 : 8);
        EditText input = new EditText(dialog.getContext());
        dialog.styleInput(input);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setText(Integer.toString(SpotifyConnectService.remoteVolumePort(this)));
        input.setSelectAllOnFocus(true);
        dialog.addControl(input, 4);
        dialog.addAction(tr(enabled ? R.string.set : R.string.remote_volume_enable), true, button -> {
            int port;
            try {
                port = Integer.parseInt(input.getText().toString().trim());
            } catch (NumberFormatException invalid) {
                port = -1;
            }
            if (port < 0 || port > 65535) {
                input.setError(tr(R.string.remote_volume_port_hint));
                return;
            }
            button.setEnabled(false);
            input.setEnabled(false);
            int requestedPort = port;
            new Thread(() -> {
                String address = null;
                int errorMessage = R.string.remote_volume_unavailable;
                try {
                    address = SpotifyConnectService.enableRemoteVolume(requestedPort);
                } catch (java.net.BindException error) {
                    errorMessage = R.string.remote_volume_port_unavailable;
                } catch (java.io.IOException | RuntimeException ignored) {
                    // The previous listener is kept if the new one cannot start.
                }
                boolean started = address != null;
                int failure = errorMessage;
                runOnUiThread(() -> {
                    if (destroyed || isFinishing() || !dialog.isShowing()) return;
                    if (!started) {
                        input.setEnabled(true);
                        input.setError(tr(failure));
                        button.setEnabled(true);
                        return;
                    }
                    dialog.dismiss();
                    showRemoteVolume();
                });
            }, "StartRemoteVolume").start();
        });
        dialog.addCloseAction(tr(R.string.close));
        dialog.show();
    }

    private void addRemoteVolumeQr(SettingsDialog dialog, String url) {
        try {
            int size = 256;
            com.google.zxing.common.BitMatrix matrix = new com.google.zxing.qrcode.QRCodeWriter()
                    .encode(url, com.google.zxing.BarcodeFormat.QR_CODE, size, size);
            int[] pixels = new int[size * size];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    pixels[y * size + x] = matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
                }
            }
            ImageView qr = new ImageView(dialog.getContext());
            qr.setImageBitmap(Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888));
            qr.setContentDescription(tr(R.string.remote_volume_qr));
            qr.setScaleType(ImageView.ScaleType.FIT_CENTER);
            qr.setAdjustViewBounds(true);
            qr.setMaxHeight(dp(192));
            dialog.addControl(qr, 8);
        } catch (com.google.zxing.WriterException | LinkageError ignored) {
            // The URL remains available on devices that cannot generate a QR code.
        }
    }

    private void showSleepTimer() {
        if (!SpotifyConnectService.hasRunningReceiver()) {
            android.widget.Toast.makeText(this, tr(R.string.sleep_requires_receiver),
                    android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.sleep_timer));
        long endTime = SpotifyConnectService.receiverSleepEndTime();
        if (endTime > 0L) dialog.addLabel(tr(R.string.sleep_scheduled, formatSleepEndTime(endTime)), 0);
        dialog.addChoices(new String[]{tr(R.string.sleep_at_time), tr(R.string.sleep_after_minutes)}, -1, (picker, choice) -> {
            dialog.dismiss();
            if (choice == 0) chooseSleepTime();
            else chooseSleepMinutes();
        });
        if (endTime > 0L) {
            dialog.addAction(tr(R.string.cancel_schedule), false, view -> {
                SpotifyConnectService.setReceiverSleepTimer(0L, false);
                dialog.dismiss();
            });
        }
        dialog.addCloseAction(tr(R.string.close));
        dialog.show();
    }

    @SuppressWarnings("deprecation")
    private void chooseSleepTime() {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.sleep_time));
        android.widget.TimePicker picker = new android.widget.TimePicker(dialog.getContext());
        picker.setIs24HourView(android.text.format.DateFormat.is24HourFormat(this));
        dialog.addControl(picker, 0);
        dialog.addLabel(tr(R.string.sleep_tomorrow), 6);
        dialog.addCloseAction(tr(R.string.cancel));
        dialog.addAction(tr(R.string.set), true, view -> {
            picker.clearFocus();
            setSleepTimer(nextSleepTime(java.util.Calendar.getInstance(),
                    picker.getCurrentHour(), picker.getCurrentMinute()), true);
            dialog.dismiss();
        });
        dialog.show();
    }

    private static long nextSleepTime(java.util.Calendar current, int hour, int minute) {
        java.util.Calendar target = (java.util.Calendar) current.clone();
        target.set(java.util.Calendar.HOUR_OF_DAY, hour);
        target.set(java.util.Calendar.MINUTE, minute);
        target.set(java.util.Calendar.SECOND, 0);
        target.set(java.util.Calendar.MILLISECOND, 0);
        if (!target.after(current)) {
            target.add(java.util.Calendar.DAY_OF_MONTH, 1);
            target.set(java.util.Calendar.HOUR_OF_DAY, hour);
            target.set(java.util.Calendar.MINUTE, minute);
        }
        return target.getTimeInMillis();
    }

    private void chooseSleepMinutes() {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.sleep_after_minutes));
        dialog.addLabel(tr(R.string.sleep_delay_hint), 0);
        EditText input = new EditText(dialog.getContext());
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setText("30");
        input.setSelectAllOnFocus(true);
        dialog.addControl(input, 4);
        dialog.addCloseAction(tr(R.string.cancel));
        dialog.addAction(tr(R.string.set), true, view -> {
            int minutes;
            try {
                minutes = Integer.parseInt(input.getText().toString().trim());
            } catch (NumberFormatException invalid) {
                minutes = 0;
            }
            if (minutes <= 0) {
                input.setError(tr(R.string.minimum_minute));
                return;
            }
            setSleepTimer(android.os.SystemClock.elapsedRealtime() + minutes * 60000L, false);
            dialog.dismiss();
        });
        dialog.show();
    }

    private void setSleepTimer(long deadline, boolean wallClock) {
        boolean scheduled = SpotifyConnectService.setReceiverSleepTimer(deadline, wallClock);
        String message = scheduled ? tr(R.string.sleep_scheduled,
                formatSleepEndTime(SpotifyConnectService.receiverSleepEndTime()))
                : tr(R.string.receiver_has_stopped);
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    private String formatSleepEndTime(long time) {
        java.util.Date date = new java.util.Date(time);
        return java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM,
                languageResources.getConfiguration().locale).format(date) + " "
                + android.text.format.DateFormat.getTimeFormat(this).format(date);
    }

    private void showEqualizerSettings() {
        android.content.SharedPreferences preferences =
                getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE);
        PlaybackEqualizer.Settings settings = new PlaybackEqualizer.Settings(preferences);
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.equalizer_nine));
        android.widget.CheckBox enabled = dialog.addToggle(tr(R.string.enable_equalizer), settings.enabled, 0);
        int[] frequencies = PlaybackEqualizer.FREQUENCIES_HZ;
        int maxGain = PlaybackEqualizer.MAX_GAIN_DB;
        android.widget.SeekBar[] bands = new android.widget.SeekBar[frequencies.length];
        for (int band = 0; band < bands.length; band++) {
            String frequency = frequencies[band] < 1000
                    ? frequencies[band] + " Hz" : (frequencies[band] / 1000) + " kHz";
            TextView level = dialog.addLabel(frequency + "   " + formatEqGain(settings.gain(band)), 6);
            android.widget.SeekBar slider = new android.widget.SeekBar(dialog.getContext());
            slider.setMax(maxGain * 2);
            slider.setProgress(settings.gain(band) + maxGain);
            slider.setContentDescription(frequency);
            slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(android.widget.SeekBar bar, int progress,
                                                        boolean fromUser) {
                    level.setText(frequency + "   " + formatEqGain(progress - maxGain));
                }
                @Override public void onStartTrackingTouch(android.widget.SeekBar bar) { }
                @Override public void onStopTrackingTouch(android.widget.SeekBar bar) { }
            });
            bands[band] = slider;
            dialog.addControl(slider, 0);
        }
        dialog.addAction(tr(R.string.flatten_equalizer), false, view -> {
            for (android.widget.SeekBar band : bands) band.setProgress(maxGain);
        });
        dialog.addAction(tr(R.string.save), true, view -> {
            android.content.SharedPreferences.Editor editor =
                    preferences.edit().putBoolean(PlaybackEqualizer.ENABLED, enabled.isChecked());
            for (int band = 0; band < bands.length; band++) {
                editor.putInt(PlaybackEqualizer.bandKey(band), bands[band].getProgress() - maxGain);
            }
            LegacyPreferences.apply(editor);
            dialog.dismiss();
        });
        dialog.show();
    }

    private static String formatEqGain(int decibels) {
        return (decibels > 0 ? "+" : "") + decibels + " dB";
    }

    private void showVisualizerSettings() {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.visualizer_settings));
        dialog.addLabel(tr(R.string.max_fps), 0);
        int[] limits = VisualizerQuality.frameLimits();
        String[] labels = new String[limits.length];
        int selected = 0;
        for (int index = 0; index < limits.length; index++) {
            labels[index] = limits[index] == 0 ? tr(R.string.auto) : Integer.toString(limits[index]);
            if (limits[index] == dockFpsLimit) selected = index;
        }
        android.widget.RadioButton[] frameChoices = dialog.addChoiceGrid(labels, selected);
        for (int index = 1; index < limits.length; index++) {
            frameChoices[index].setContentDescription(labels[index] + " FPS");
        }
        android.widget.CheckBox displayFps = dialog.addToggle(tr(R.string.live_fps), showDockFps, 14);
        dialog.addCloseAction(tr(R.string.cancel));
        dialog.addAction(tr(R.string.save), true, view -> {
            for (int index = 0; index < limits.length; index++) {
                if (frameChoices[index].isChecked()) {
                    dockFpsLimit = limits[index];
                    break;
                }
            }
            showDockFps = displayFps.isChecked();
            LegacyPreferences.apply(getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE).edit()
                    .putInt(DOCK_FPS_LIMIT_KEY, dockFpsLimit)
                    .putBoolean(DOCK_FPS_OVERLAY_KEY, showDockFps));
            applyDockBackground();
            dialog.dismiss();
        });
        dialog.show();
    }

    private int visualizerTargetFps() {
        int displayFps = 60;
        if (Build.VERSION.SDK_INT >= 21) {
            displayFps = Api21Window.displayFps(getWindowManager().getDefaultDisplay());
        }
        return visualizerQuality.targetFps(Build.VERSION.SDK_INT, displayFps, dockFpsLimit);
    }

    @android.annotation.TargetApi(9)
    private void showGraphicsPerformance() {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.graphics_test));
        String testInfo = tr(R.string.graphics_info, VisualizerBenchmark.WIDTH,
                VisualizerBenchmark.HEIGHT, VisualizerBenchmark.DURATION_SECONDS);
        dialog.addLabel(testInfo, 0);
        android.widget.ProgressBar progress = new android.widget.ProgressBar(
                dialog.getContext(), null, android.R.attr.progressBarStyleHorizontal);
        dialog.styleProgress(progress);
        progress.setMax(VisualizerBenchmark.DURATION_SECONDS);
        dialog.addControl(progress, 10);
        TextView result = dialog.addLabel(tr(R.string.graphics_preparing), 6);
        Button close = dialog.addAction(tr(R.string.cancel), false, view -> dialog.dismiss());
        VisualizerBenchmark benchmark = new VisualizerBenchmark(new VisualizerBenchmark.Listener() {
            @Override public void onProgress(int seconds, int frames) {
                if (!dialog.isShowing()) return;
                progress.setProgress(seconds);
                result.setText(tr(R.string.graphics_progress,
                        seconds, VisualizerBenchmark.DURATION_SECONDS, frames));
            }

            @Override public void onMeasured(int frames, double fps) {
                if (!dialog.isShowing()) return;
                VisualizerQuality quality = VisualizerQuality.fromBenchmark(fps);
                visualizerQuality = quality;
                LegacyPreferences.apply(getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                        .edit().putInt(DOCK_RENDER_FPS_KEY, quality.fps));
                applyDockBackground();
                progress.setProgress(progress.getMax());
                int sdk = Build.VERSION.SDK_INT;
                int targetFps = visualizerTargetFps();
                String message = tr(R.string.graphics_result,
                        frames, fps, tr(quality.label), targetFps);
                if (sdk < 19) {
                    int legacyFps = VisualizerQuality.wmp8Fps(sdk, targetFps);
                    message += "\n" + tr(R.string.graphics_wmp_target, legacyFps);
                }
                result.setText(message);
                close.setText(tr(R.string.close));
            }

            @Override public void onFailed(int message) {
                if (!dialog.isShowing()) return;
                progress.setVisibility(View.GONE);
                result.setText(tr(message));
                close.setText(tr(R.string.close));
            }
        });
        dialog.setOnDismissListener(ignored -> {
            benchmark.stop();
            if (graphicsDialog == dialog) graphicsDialog = null;
        });
        graphicsDialog = dialog;
        dialog.show();
        benchmark.start();
    }

    private void chooseDockBackground() {
        ArrayList<Integer> backgrounds = new ArrayList<>();
        int count = dockBackgroundCount();
        final String[] names = new String[count];
        for (int background = 0; background < count; background++) {
            if (!isDockBackgroundAvailable(background)
                    || (dockVisualizerOnly && !isVisualizerBackground(background))) continue;
            Wmp8Preset effect = dockWmp8Effect(background);
            names[background] = effect == null ? tr(DOCK_BACKGROUNDS[background]) : effect.displayName();
            backgrounds.add(background);
        }
        java.text.Collator korean = java.text.Collator.getInstance(java.util.Locale.KOREAN);
        java.util.Collections.sort(backgrounds, (left, right) -> {
            char first = names[left].charAt(0);
            char second = names[right].charAt(0);
            boolean leftHangul = first >= '가' && first <= '힣';
            boolean rightHangul = second >= '가' && second <= '힣';
            if (leftHangul != rightHangul) return leftHangul ? -1 : 1;
            return korean.compare(names[left], names[right]);
        });

        int selectedBackground = currentDockBackground();
        int checked = backgrounds.indexOf(selectedBackground);
        String[] choices = new String[backgrounds.size()];
        for (int index = 0; index < choices.length; index++) {
            int background = backgrounds.get(index);
            String name = names[background];
            Wmp8Preset effect = dockWmp8Effect(background);
            if (index == checked && effect != null && effect.names.length > 1) {
                name += " · " + effect.names[readWmp8Preset(effect)];
            }
            choices[index] = name;
        }
        SettingsDialog picker = new SettingsDialog(this,
                dockVisualizerOnly ? tr(R.string.choose_visualizer) : tr(R.string.dock_background));
        picker.addChoices(choices, checked, (dialog, choice) -> {
            dialog.dismiss();
            int background = backgrounds.get(choice);
            Wmp8Preset effect = dockWmp8Effect(background);
            if (effect != null && effect.names.length > 1) chooseWmp8Preset(background, effect);
            else saveDockBackground(background, 0);
        });
        if (!dockVisualizerOnly) {
            picker.addAction(tr(R.string.vignette_opacity), false, view -> {
                picker.dismiss();
                chooseDockAppearance();
            });
        }
        picker.addCloseAction(tr(R.string.close));
        picker.show();
    }

    private void chooseWmp8Preset(int background, Wmp8Preset effect) {
        SettingsDialog picker = new SettingsDialog(this, effect.displayName());
        String[] labels = effect == Wmp8Preset.DOT_PLANE
                ? new String[]{tr(R.string.quality_standard), tr(R.string.rotation)} : effect.names;
        picker.addChoices(labels, readWmp8Preset(effect), (dialog, choice) -> {
            saveDockBackground(background, choice);
            dialog.dismiss();
        });
        picker.addAction(tr(R.string.back), false, view -> {
            picker.dismiss();
            chooseDockBackground();
        });
        picker.show();
    }

    private void saveDockBackground(int background, int preset) {
        android.content.SharedPreferences.Editor editor =
                getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE).edit();
        if (!dockVisualizerOnly) {
            dockBackground = background;
            editor.putInt(DOCK_BACKGROUND_KEY, background);
        }
        if (isVisualizerBackground(background)) {
            dockVisualizerBackground = background;
            editor.putInt(DOCK_VISUALIZER_BACKGROUND_KEY, background);
        }
        Wmp8Preset effect = dockWmp8Effect(background);
        if (effect != null) editor.putInt(DOCK_WMP8_PRESET_PREFIX + effect.name(), preset);
        LegacyPreferences.apply(editor);
        applyDockBackground();
    }

    private int currentDockBackground() {
        return dockVisualizerOnly ? dockVisualizerBackground : dockBackground;
    }

    private boolean isVisualizerBackground(int background) {
        return background == DOCK_AFTERIMAGE || background == DOCK_ALCHEMY || dockWmp8Effect(background) != null;
    }

    private int dockBackgroundCount() {
        return DOCK_BACKGROUNDS.length + WMP8_EFFECTS.length;
    }

    private boolean isDockBackgroundAvailable(int background) {
        return background >= 0
                && (background < DOCK_BACKGROUNDS.length || dockWmp8Effect(background) != null);
    }

    private Wmp8Preset dockWmp8Effect(int background) {
        if (background < DOCK_BACKGROUNDS.length || background >= dockBackgroundCount()) return null;
        Wmp8Preset effect = WMP8_EFFECTS[background - DOCK_BACKGROUNDS.length];
        if (effect == Wmp8Preset.ENERGY_BLISS && !energyBlissAvailable) return null;
        if (effect == Wmp8Preset.RHYTHM_WAVES && !rhythmWavesAvailable) return null;
        if (effect == Wmp8Preset.SONY && !sonyVisualizerAvailable) return null;
        return effect;
    }

    private int readWmp8Preset(Wmp8Preset effect) {
        int saved = getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                .getInt(DOCK_WMP8_PRESET_PREFIX + effect.name(), 0);
        return Math.max(0, Math.min(effect.names.length - 1, saved));
    }

    private void chooseDockAppearance() {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.dock_effects));
        android.widget.CheckBox vignette = dialog.addToggle(
                tr(R.string.vignette), dockVignetteEnabled, 0);
        android.widget.SeekBar transparency = addDockTransparencySlider(
                dialog, tr(R.string.background_transparency), dockTransparency);
        int initialPanelTransparency = getDockPanelTransparency();
        android.widget.SeekBar panelTransparency = addDockTransparencySlider(
                dialog, tr(R.string.panel_transparency), initialPanelTransparency);
        dialog.addCloseAction(tr(R.string.cancel));
        dialog.addAction(tr(R.string.save), true, view -> {
            dockVignetteEnabled = vignette.isChecked();
            dockTransparency = transparency.getProgress();
            android.content.SharedPreferences.Editor editor =
                    getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                            .edit().putBoolean(DOCK_VIGNETTE_KEY, dockVignetteEnabled)
                            .putInt(DOCK_TRANSPARENCY_KEY, dockTransparency);
            if (panelTransparency.getProgress() != initialPanelTransparency) {
                dockPanelTransparency = panelTransparency.getProgress();
                editor.putInt(DOCK_PANEL_TRANSPARENCY_KEY, dockPanelTransparency);
            }
            LegacyPreferences.apply(editor);
            applyDockBackground();
            dialog.dismiss();
        });
        dialog.show();
    }

    private android.widget.SeekBar addDockTransparencySlider(
            SettingsDialog dialog, String label, int value) {
        TextView amount = dialog.addLabel(label + " " + value + "%", 12);
        android.widget.SeekBar slider = new android.widget.SeekBar(dialog.getContext());
        dialog.styleProgress(slider);
        slider.setMax(100);
        slider.setProgress(value);
        slider.setContentDescription(label);
        dialog.addControl(slider, 0, dp(48));
        slider.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                amount.setText(label + " " + progress + "%");
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar bar) { }
            @Override public void onStopTrackingTouch(android.widget.SeekBar bar) { }
        });
        return slider;
    }

    private void applyDockBackground() {
        if (dockVisualizer == null) return;
        int background = currentDockBackground();
        Wmp8Preset effect = dockWmp8Effect(background);
        boolean rhythmPlayback = !dockVisualizerOnly && effect == Wmp8Preset.RHYTHM_WAVES;
        if (dockMode && rhythmPlayback != dockUsesRhythmLayout) {
            arrangeDock(getResources().getConfiguration().orientation);
        }
        boolean visualizer = background == DOCK_AFTERIMAGE || background == DOCK_ALCHEMY;
        boolean cover = usesAlbumBackdrop(background);
        int transparency = dockVisualizerOnly ? 0 : dockTransparency;
        int targetFps = visualizerTargetFps();
        float refresh = getWindowManager().getDefaultDisplay().getRefreshRate();
        if (targetFps > 60 && Build.VERSION.SDK_INT >= 21) {
            refresh = Api21Window.refreshForTarget(getWindowManager().getDefaultDisplay(), targetFps);
        }
        dockVisualizer.setRenderSettings(visualizerQuality, targetFps, refresh);
        dockVisualizer.setAlchemy(background == DOCK_ALCHEMY);
        dockBackdrop.setBackgroundColor(background == 1 ? 0xFF393C41 : 0xFF000000);
        dockBackdrop.setVisibility(transparency == 100 ? View.GONE : View.VISIBLE);
        // Fade the background toward black without compositing a separate full-screen alpha layer.
        dockBackgroundDimmer.setBackgroundColor((transparency * 255 / 100) << 24);
        dockBackgroundDimmer.setVisibility(transparency == 0 ? View.GONE : View.VISIBLE);
        if (!dockVisualizerOnly) {
            int panelAlpha = Math.round((100 - getDockPanelTransparency()) * 255 / 100f);
            GradientDrawable panel = null;
            if (panelAlpha > 0) {
                int color = rhythmPlayback ? 0x000A2038 : 0x00171820;
                panel = roundDrawable((panelAlpha << 24) | color, dp(rhythmPlayback ? 18 : 12));
                if (rhythmPlayback) panel.setStroke(dp(1), ((panelAlpha / 2) << 24) | 0x007CCBFF);
            }
            dockControls.setBackgroundDrawable(panel);
        }
        dockCoverBackdrop.setVisibility(cover ? View.VISIBLE : View.GONE);
        dockCoverBackdrop.show(cover ? currentArtwork : null, background == DOCK_ALBUM_BLUR);
        dockVignette.setVisibility(!dockVisualizerOnly && dockVignetteEnabled ? View.VISIBLE : View.GONE);
        dockLayout.setVisibility(dockVisualizerOnly ? View.GONE : View.VISIBLE);
        dockContainer.setLongClickable(dockVisualizerOnly);
        dockContainer.setContentDescription(dockVisualizerOnly ? tr(R.string.visualizer_description) : null);
        boolean showBackdrop = dockMode && activityResumed && transparency < 100;
        boolean rendering = showBackdrop && (visualizer || effect != null);

        dockVisualizer.setVisibility(visualizer ? View.VISIBLE : View.GONE);
        dockVisualizer.setActive(visualizer && showBackdrop);

        boolean showRhythm = showBackdrop && effect == Wmp8Preset.RHYTHM_WAVES;
        boolean showSony = showBackdrop && effect == Wmp8Preset.SONY;
        if (!showRhythm) closeRhythmWavesVisualizer();
        if (!showSony) closeSonyVisualizer();
        boolean showEnergy = showBackdrop && effect == Wmp8Preset.ENERGY_BLISS;
        if (!showEnergy && dockEnergyBliss != null) {
            dockBackdrop.removeView(dockEnergyBliss);
            dockEnergyBliss.close();
            dockEnergyBliss = null;
        }
        if (effect != null && showBackdrop && !showRhythm && !showSony && !showEnergy) {
            if (dockWmp8Visualizer == null) {
                dockWmp8Visualizer = new Wmp8Visualizer(this);
                dockBackdrop.addView(dockWmp8Visualizer, new FrameLayout.LayoutParams(-1, -1));
            }
            dockWmp8Visualizer.showPreset(effect, readWmp8Preset(effect),
                    visualizerQuality, targetFps, refresh);
        } else {
            closeWmp8Visualizer();
        }
        if (showEnergy) {
            if (dockEnergyBliss == null) {
                dockEnergyBliss = new EnergyBlissVisualizer(this);
                dockBackdrop.addView(dockEnergyBliss, new FrameLayout.LayoutParams(-1, -1));
            }
            dockEnergyBliss.setRenderSettings(visualizerQuality, targetFps, refresh, showDockFps);
            updateEnergyBlissTrack();
        }
        if (showRhythm) {
            if (dockRhythmWaves == null) {
                dockRhythmWaves = new RhythmWavesVisualizer(this);
                dockBackdrop.addView(dockRhythmWaves, new FrameLayout.LayoutParams(-1, -1));
            }
            dockRhythmWaves.setRenderSettings(targetFps, refresh);
        }
        if (showSony) {
            if (dockSonyVisualizer == null) {
                dockSonyVisualizer = new SonyVisualizer(this);
                dockBackdrop.addView(dockSonyVisualizer, new FrameLayout.LayoutParams(-1, -1));
            }
            updateSonyTrack();
            dockSonyVisualizer.setRenderSettings(readWmp8Preset(effect), targetFps, refresh);
        }
        int refreshTarget = showSony ? Math.min(30, targetFps) : targetFps;
        updateDockRefreshRate(rendering ? refreshTarget : 0);
        View fpsSource = showEnergy ? dockEnergyBliss : dockWmp8Visualizer;
        if (visualizer) fpsSource = dockVisualizer;
        if (showRhythm) fpsSource = dockRhythmWaves;
        if (showSony) fpsSource = dockSonyVisualizer;
        updateDockFpsSource(rendering && showDockFps ? fpsSource : null);
    }



    private void updateDockRefreshRate(int targetFps) {
        if (Build.VERSION.SDK_INT < 21) return;
        android.view.Window window = getWindow();
        if (targetFps > 60) {
            if (!dockRefreshRequested) {
                previousRefreshRate = Api21Window.preferredRefreshRate(window);
                dockRefreshRequested = true;
            }
            Api21Window.requestRefreshRate(window, getWindowManager().getDefaultDisplay(), targetFps);
        } else if (dockRefreshRequested) {
            Api21Window.setRefreshRate(window, previousRefreshRate);
            dockRefreshRequested = false;
        }
    }

    private void updateDockFpsSource(View source) {
        if (dockFpsSource == source) return;
        dockFpsView.removeCallbacks(dockFpsUpdate);
        dockFpsSource = source;
        dockFpsView.setVisibility(source == null ? View.GONE : View.VISIBLE);
        if (source == null) return;
        dockFpsView.setText("— FPS");
        lastFpsCount = dockRenderedFrames();

        lastFpsTime = android.os.SystemClock.uptimeMillis();
        dockFpsView.postDelayed(dockFpsUpdate, 1000L);
    }

    private void updateDockFps() {
        if (dockFpsSource == null) return;
        long now = android.os.SystemClock.uptimeMillis();
        long count = dockRenderedFrames();
        long elapsed = Math.max(1L, now - lastFpsTime);
        int fps = dockFpsSource instanceof EnergyBlissVisualizer
                ? ((EnergyBlissVisualizer) dockFpsSource).measuredFps(now)
                : Math.round((count - lastFpsCount) * 1000f / elapsed);
        lastFpsCount = count;
        lastFpsTime = now;
        String label = fps + " FPS";
        if (!android.text.TextUtils.equals(dockFpsView.getText(), label)) dockFpsView.setText(label);
        dockFpsView.postDelayed(dockFpsUpdate, 1000L);
    }

    private long dockRenderedFrames() {
        if (dockFpsSource instanceof Wmp8Visualizer) {
            return ((Wmp8Visualizer) dockFpsSource).renderedFrames();
        }
        if (dockFpsSource instanceof SonyVisualizer) {
            return ((SonyVisualizer) dockFpsSource).renderedFrames();
        }
        if (dockFpsSource instanceof RhythmWavesVisualizer) {
            return ((RhythmWavesVisualizer) dockFpsSource).renderedFrames();
        }
        return dockVisualizer.renderedFrames();
    }

    private void closeSonyVisualizer() {
        if (dockSonyVisualizer == null) return;
        dockSonyVisualizer.close();
        dockBackdrop.removeView(dockSonyVisualizer);
        dockSonyVisualizer = null;
    }

    private void closeRhythmWavesVisualizer() {
        if (dockRhythmWaves == null) return;
        dockRhythmWaves.close();
        dockBackdrop.removeView(dockRhythmWaves);
        dockRhythmWaves = null;
    }

    private void closeWmp8Visualizer() {
        if (dockWmp8Visualizer == null) return;
        dockBackdrop.removeView(dockWmp8Visualizer);
        dockWmp8Visualizer.close();
        dockWmp8Visualizer = null;
    }

    private int getDockPanelTransparency() {
        if (dockPanelTransparency >= 0) return dockPanelTransparency;
        boolean hasArtworkBackground = isVisualizerBackground(dockBackground) || usesAlbumBackdrop(dockBackground);
        return hasArtworkBackground ? 20 : 100;
    }

    private boolean usesAlbumBackdrop(int background) {
        return background == DOCK_ALBUM_BLUR || background == DOCK_ALBUM_COLOR;
    }

    private void showDockOptions() {
        String[] choices = dockVisualizerOnly
                ? new String[] {tr(R.string.choose_visualizer), tr(R.string.show_playback_screen), tr(R.string.visualizer_settings)}
                : new String[] {tr(R.string.dock_background), tr(R.string.visualizer_only), tr(R.string.visualizer_settings)};
        SettingsDialog options = new SettingsDialog(this, tr(R.string.fullscreen_options));
        options.addChoices(choices, -1, (dialog, choice) -> {
            dialog.dismiss();
            if (choice == 0) {
                chooseDockBackground();
            } else if (choice == 2) {
                showVisualizerSettings();
            } else {
                dockVisualizerOnly = !dockVisualizerOnly;
                applyDockBackground();
                if (!dockVisualizerOnly) dockLayout.requestFocus();
                updateTitleMarquees();
                renderPlaybackProgress();
            }
        });
        if (Build.VERSION.SDK_INT >= 9) {
            options.addToggle(tr(R.string.dock_show_remote_volume_address), showDockRemoteVolumeAddress, 8)
                    .setOnCheckedChangeListener((button, checked) -> {
                        showDockRemoteVolumeAddress = checked;
                        LegacyPreferences.apply(getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME,
                                MODE_PRIVATE).edit().putBoolean(DOCK_REMOTE_VOLUME_ADDRESS_KEY, checked));
                        refreshRemoteVolumeLinks();
                    });
        }
        options.addCloseAction(tr(R.string.close));
        options.show();
    }

    private void enterDockMode(boolean visualizerOnly) {
        if (dockMode) return;
        dockMode = true;
        dockVisualizerOnly = visualizerOnly;
        lastDockBack = -1L;
        android.view.Window window = getWindow();
        normalSystemUiVisibility = Build.VERSION.SDK_INT >= 11
                ? window.getDecorView().getSystemUiVisibility() : 0;
        View focused = getCurrentFocus();
        if (focused != null) {
            android.view.inputmethod.InputMethodManager keyboard =
                    (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(focused.getWindowToken(), 0);
            focused.clearFocus();
        }
        if (dockLayout == null) buildDockScreen();
        arrangeDock(getResources().getConfiguration().orientation);
        pageScroll.setVisibility(View.INVISIBLE);
        dockContainer.setVisibility(View.VISIBLE);
        updateTitleMarquees();
        applyDockBackground();
        if (!dockVisualizerOnly) dockLayout.requestFocus();
        updateDockArtwork();
        updateDockNowPlaying();
        updateDockNextTrack();
        updateDockNextArtwork();
        updatePlayPauseAppearance();
        renderPlaybackProgress();
        updateDockKeepScreenOn();
        setDockBarsHidden(true);
        if (Build.VERSION.SDK_INT >= 33) {
            unregisterDockBack = Api33DockBack.register(this, this::handleDockBack);
        }
    }

    private void buildDockScreen() {
        dockContainer = new FrameLayout(this);
        dockContainer.setBackgroundColor(0xFF000000);
        dockContainer.setOnLongClickListener(view -> {
            if (!dockVisualizerOnly) return false;
            showDockOptions();
            return true;
        });
        screenRoot.addView(dockContainer, new FrameLayout.LayoutParams(-1, -1));
        dockBackdrop = new FrameLayout(this);

        dockContainer.addView(dockBackdrop, new FrameLayout.LayoutParams(-1, -1));
        if (Build.VERSION.SDK_INT >= 30) {
            Api30DockBars.installViewport(dockBackdrop);
        } else if (Build.VERSION.SDK_INT >= 28) {
            Api28DockInsets.install(dockBackdrop, 0);
        }
        dockCoverBackdrop = new DockCoverBackdrop(this);
        dockBackdrop.addView(dockCoverBackdrop, new FrameLayout.LayoutParams(-1, -1));
        dockVisualizer = new DockVisualizer(this);
        dockBackdrop.addView(dockVisualizer, new FrameLayout.LayoutParams(-1, -1));
        dockBackgroundDimmer = new View(this);
        dockContainer.addView(dockBackgroundDimmer, new FrameLayout.LayoutParams(-1, -1));
        dockVignette = new DockCoverBackdrop.Vignette(this);
        dockContainer.addView(dockVignette, new FrameLayout.LayoutParams(-1, -1));
        dockLayout = new LinearLayout(this);
        dockLayout.setGravity(Gravity.CENTER);
        dockLayout.setFocusableInTouchMode(true);
        int padding = dp(16);
        dockLayout.setPadding(padding, padding, padding, padding);
        if (Build.VERSION.SDK_INT >= 28) Api28DockInsets.install(dockLayout, padding);
        dockContainer.addView(dockLayout, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout overlay = new FrameLayout(this);
        overlay.setPadding(dp(12), dp(12), dp(12), dp(12));
        if (Build.VERSION.SDK_INT >= 28) Api28DockInsets.install(overlay, dp(12));
        dockContainer.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout overlays = new LinearLayout(this);
        overlays.setOrientation(LinearLayout.VERTICAL);
        overlays.setGravity(Gravity.RIGHT);
        overlay.addView(overlays, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT));
        dockRemoteVolumeLink = createRemoteVolumeLink();
        dockRemoteVolumeLink.setBackgroundDrawable(roundDrawable(0xCC000000, dp(6)));
        LinearLayout.LayoutParams dockLinkParams = params(-2, -2);
        dockLinkParams.bottomMargin = dp(4);
        overlays.addView(dockRemoteVolumeLink, dockLinkParams);
        dockFpsView = text("— FPS", 12, 0xFFFFFFFF, true);
        dockFpsView.setPadding(dp(8), dp(4), dp(8), dp(4));
        dockFpsView.setBackgroundDrawable(roundDrawable(0xBB000000, dp(6)));
        dockFpsView.setVisibility(View.GONE);
        overlays.addView(dockFpsView, params(-2, -2));
        refreshRemoteVolumeLinks();
        dockArtwork = new ImageView(this);
        dockArtwork.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dockArtwork.setContentDescription(tr(R.string.artwork_description));
        dockArtwork.setOnLongClickListener(view -> {
            showDockOptions();
            return true;
        });

        dockControlScroll = new ScrollView(this);
        dockControlScroll.setFillViewport(true);
        dockControls = new LinearLayout(this);
        dockControlScroll.addView(dockControls, new FrameLayout.LayoutParams(-1, -2));
        dockControls.setOrientation(LinearLayout.VERTICAL);
        dockMetadata = new LinearLayout(this);
        dockMetadata.setOrientation(LinearLayout.VERTICAL);
        dockRhythmHeader = new LinearLayout(this);
        dockRhythmHeader.setGravity(Gravity.CENTER_VERTICAL);
        dockTitle = addDockMetadataLine(20, 0xFFFFFFFF, true);
        configureTitleMarquee(dockTitle);
        dockArtist = addDockMetadataLine(14, 0xFFD5D5D5, false);
        dockAlbum = addDockMetadataLine(12, 0xFFB3B3B3, false);
        dockProgress = new WaveProgressBar(this, COLOR_GREEN);
        dockProgress.setMax(1000);
        LinearLayout.LayoutParams progressRow = params(-1, dp(14));
        progressRow.topMargin = dp(9);
        dockMetadata.addView(dockProgress, progressRow);
        LinearLayout times = new LinearLayout(this);
        dockElapsedTime = text("0:00", 12, 0xFFDDDDDD, false);
        dockDurationTime = text("--:--", 12, 0xFFDDDDDD, false);
        dockDurationTime.setGravity(Gravity.RIGHT);
        times.addView(dockElapsedTime, new LinearLayout.LayoutParams(0, -2, 1f));
        times.addView(dockDurationTime, new LinearLayout.LayoutParams(0, -2, 1f));
        dockMetadata.addView(times, params(-1, -2));

        dockTransport = new LinearLayout(this);
        dockTransport.setGravity(Gravity.CENTER);
        dockPrevious = transportButton(tr(R.string.previous_track),
                PlaybackIcons.load(this, R.drawable.transport_previous, 27));
        dockPlayPause = transportButton(tr(R.string.play), playIcon);
        dockNext = transportButton(tr(R.string.next_track),
                PlaybackIcons.load(this, R.drawable.transport_next, 27));
        dockTransport.addView(dockPrevious);
        dockTransport.addView(dockPlayPause);
        dockTransport.addView(dockNext);
        dockPrevious.setOnClickListener(view -> sendCommand("skip_prev"));
        dockPlayPause.setOnClickListener(view -> sendCommand(trackPlaying ? "pause" : "play"));
        dockNext.setOnClickListener(view -> sendCommand("skip_next"));
        addDockNextTrackCard();
    }

    private TextView addDockMetadataLine(int size, int color, boolean bold) {
        TextView line = text("", size, color, bold);
        line.setGravity(Gravity.CENTER);
        line.setMaxLines(1);
        line.setEllipsize(android.text.TextUtils.TruncateAt.END);
        dockMetadata.addView(line, params(-1, -2));
        return line;
    }

    private void updateDockNowPlaying() {
        if (dockTitle == null) return;
        setTrackTitle(dockTitle, titleView.getText());
        dockArtist.setText(artistView.getText());
        dockAlbum.setText(currentAlbumName.length() == 0 ? tr(R.string.album_unknown) : currentAlbumName);
        updateEnergyBlissTrack();
        updateSonyTrack();
    }

    private void updateSonyTrack() {
        if (dockSonyVisualizer == null) return;
        dockSonyVisualizer.setTrack(playbackUri, titleView.getText().toString(),
                artistView.getText().toString(), currentAlbumName, durationMs, currentArtwork);
        dockSonyVisualizer.setNextArtwork(nextTrackBitmap);
        dockSonyVisualizer.setPlayback(currentPlaybackPosition(), trackPlaying);
    }

    private void updateEnergyBlissTrack() {
        if (dockEnergyBliss != null) {
            dockEnergyBliss.updateEnergyBlissTrack(titleView.getText(), artistView.getText(),
                    currentAlbumName, currentArtwork);
        }
    }

    private void addDockNextTrackCard() {
        dockNextCard = new LinearLayout(this);
        dockNextCard.setGravity(Gravity.CENTER_VERTICAL);
        dockNextCard.setPadding(dp(10), dp(8), dp(10), dp(8));
        dockNextCard.setBackgroundDrawable(roundDrawable(COLOR_CARD, dp(10)));
        dockNextCard.setVisibility(View.GONE);
        dockNextArtwork = new ImageView(this);
        dockNextArtwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        dockNextArtwork.setContentDescription(tr(R.string.next_artwork));
        dockNextCard.addView(dockNextArtwork, params(dp(44), dp(44)));
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(0, -2, 1f);
        detailsParams.leftMargin = dp(10);
        dockNextCard.addView(details, detailsParams);

        details.addView(text(tr(R.string.next_track), 10, COLOR_GREEN, true));
        dockNextTitle = text("", 14, 0xFFFFFFFF, true);
        dockNextArtist = text("", 11, 0xFFB3B3B3, false);
        configureTitleMarquee(dockNextTitle);
        dockNextArtist.setMaxLines(1);
        dockNextArtist.setEllipsize(android.text.TextUtils.TruncateAt.END);
        details.addView(dockNextTitle, params(-1, -2));
        details.addView(dockNextArtist, params(-1, -2));
    }

    private void updateDockNextTrack() {
        if (dockNextCard == null) return;
        boolean hasNextTrack = nextTrackName.length() != 0;
        dockNextCard.setVisibility(hasNextTrack ? View.VISIBLE : View.GONE);
        if (hasNextTrack) {
            setTrackTitle(dockNextTitle, nextTrackName);
            CharSequence artist = nextTrackArtist.getText();
            dockNextArtist.setText(artist);
            dockNextArtist.setVisibility(artist.length() == 0 ? View.GONE : View.VISIBLE);
        }
    }

    private void updateDockNextArtwork() {
        if (dockSonyVisualizer != null) dockSonyVisualizer.setNextArtwork(nextTrackBitmap);
        if (dockNextArtwork == null) return;
        if (nextTrackBitmap == null) dockNextArtwork.setImageResource(R.mipmap.cassette_launcher);
        else dockNextArtwork.setImageBitmap(nextTrackBitmap);
    }

    private void arrangeDock(int orientation) {
        dockLayout.removeAllViews();
        dockControls.removeAllViews();
        dockRhythmHeader.removeAllViews();
        boolean landscape = orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        boolean rhythm = !dockVisualizerOnly && dockWmp8Effect(dockBackground) == Wmp8Preset.RHYTHM_WAVES;
        dockUsesRhythmLayout = rhythm;
        styleDockPlayback(rhythm, landscape);

        if (rhythm) {
            arrangeRhythmDock(landscape);
        } else {
            dockControls.addView(dockMetadata, params(-1, -2));
            LinearLayout.LayoutParams transport = params(-1, dp(68));
            transport.topMargin = dp(8);
            dockControls.addView(dockTransport, transport);

            dockLayout.setGravity(Gravity.CENTER);
            dockLayout.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
            if (landscape) {
                dockLayout.addView(dockArtwork, new LinearLayout.LayoutParams(0, -1, 1f));
                LinearLayout.LayoutParams controls = new LinearLayout.LayoutParams(0, -1, 0.9f);
                controls.leftMargin = dp(16);
                dockLayout.addView(dockControlScroll, controls);
            } else {
                dockLayout.addView(dockArtwork, new LinearLayout.LayoutParams(-1, 0, 1f));
                LinearLayout.LayoutParams controls = params(-1, -2);
                controls.topMargin = dp(14);
                dockLayout.addView(dockControlScroll, controls);
            }
        }

        LinearLayout.LayoutParams upNext = params(-1, -2);
        upNext.topMargin = dp(rhythm ? 6 : 8);
        dockControls.addView(dockNextCard, upNext);
    }

    private void arrangeRhythmDock(boolean landscape) {
        int width = getResources().getDisplayMetrics().widthPixels;
        boolean inlineTransport = landscape && width >= dp(480);
        int coverSize = dp(inlineTransport && width >= dp(560) ? 84 : 68);
        LinearLayout.LayoutParams cover = params(coverSize, coverSize);
        cover.rightMargin = dp(12);
        dockRhythmHeader.addView(dockArtwork, cover);
        dockRhythmHeader.addView(dockMetadata, new LinearLayout.LayoutParams(0, -2, 1f));

        if (inlineTransport) {
            LinearLayout.LayoutParams transport = params(-2, dp(56));
            transport.leftMargin = dp(12);
            dockRhythmHeader.addView(dockTransport, transport);
        }
        dockControls.addView(dockRhythmHeader, params(-1, -2));
        if (!inlineTransport) {
            LinearLayout.LayoutParams transport = params(-1, dp(56));
            transport.topMargin = dp(4);
            dockControls.addView(dockTransport, transport);
        }

        dockLayout.setOrientation(LinearLayout.VERTICAL);
        dockLayout.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        dockLayout.addView(dockControlScroll, params(-1, -2));
    }

    private void styleDockPlayback(boolean rhythm, boolean landscape) {
        dockControlScroll.setFillViewport(!rhythm);
        dockControls.setGravity(rhythm ? Gravity.CENTER_HORIZONTAL : Gravity.CENTER);
        dockControls.setPadding(dp(rhythm ? 12 : 10), dp(rhythm ? 10 : 8),
                dp(rhythm ? 12 : 10), dp(8));
        dockArtwork.setScaleType(rhythm ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
        dockTitle.setTextSize(rhythm ? (landscape ? 23 : 21) : 20);
        int metadataGravity = rhythm ? Gravity.LEFT | Gravity.CENTER_VERTICAL : Gravity.CENTER;
        dockTitle.setGravity(metadataGravity);
        dockArtist.setGravity(metadataGravity);
        dockAlbum.setGravity(metadataGravity);

        int skipSize = dp(48);
        int playSize = dp(rhythm ? 56 : 68);
        dockPrevious.setLayoutParams(rhythm ? params(skipSize, skipSize)
                : new LinearLayout.LayoutParams(0, skipSize, 1f));
        dockNext.setLayoutParams(rhythm ? params(skipSize, skipSize)
                : new LinearLayout.LayoutParams(0, skipSize, 1f));
        LinearLayout.LayoutParams play = params(playSize, playSize);
        play.leftMargin = play.rightMargin = dp(rhythm ? 3 : 0);
        dockPlayPause.setLayoutParams(play);
        int iconPadding = dp(rhythm ? 9 : 0);
        dockPlayPause.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);
        dockPlayPause.setBackgroundDrawable(rhythm
                ? buttonBackground(0xFF185687, 0xFF267BB2, 0xFF213F58)
                : buttonBackground(0x00000000, 0xFF3A3A3A, 0x00000000));
        int nextCover = dp(rhythm ? 34 : 44);
        dockNextArtwork.setLayoutParams(params(nextCover, nextCover));
    }

    private void exitDockMode() {
        dockMode = false;
        dockVisualizerOnly = false;
        lastDockBack = -1L;
        if (unregisterDockBack != null) {
            unregisterDockBack.run();
            unregisterDockBack = null;
        }
        dockProgress.setMoving(false);
        applyDockBackground();
        dockContainer.setVisibility(View.GONE);
        pageScroll.setVisibility(View.VISIBLE);
        updateTitleMarquees();
        renderPlaybackProgress();
        setDockBarsHidden(false);
        artworkView.requestLayout();
        pageScroll.requestLayout();
        updateDockKeepScreenOn();
        if (Build.VERSION.SDK_INT >= 20) Api20Insets.request(screenRoot);
    }

    private void updateDockKeepScreenOn() {
        int flag = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        if (dockMode && receiverRunning) {
            getWindow().addFlags(flag);
        } else {
            getWindow().clearFlags(flag);
        }
    }

    private void handleDockBack() {
        long now = android.os.SystemClock.elapsedRealtime();
        if (lastDockBack >= 0 && now - lastDockBack <= DOCK_BACK_WINDOW_MS) {
            exitDockMode();
        } else {
            lastDockBack = now;
            Toast.makeText(this, tr(R.string.back_exit_fullscreen),
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Android 13 and later use Api33DockBack for system back gestures.
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed() {
        if (dockMode) handleDockBack();
        else super.onBackPressed();
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration configuration) {
        super.onConfigurationChanged(configuration);
        languageResources = AppLanguage.resources(this);
        if (dockMode) arrangeDock(configuration.orientation);
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && dockMode) setDockBarsHidden(true);
    }

    @Override protected void onDestroy() {
        destroyed = true;
        if (currentArtworkCall != null) currentArtworkCall.stop();
        if (nextArtworkCall != null) nextArtworkCall.stop();
        closeSonyVisualizer();
        closeRhythmWavesVisualizer();
        if (unregisterDockBack != null) unregisterDockBack.run();
        if (dockVisualizer != null) {
            dockVisualizer.setActive(false);
            updateDockFpsSource(null);
        }

        updateDockRefreshRate(0);
        super.onDestroy();
    }

    private void setDockBarsHidden(boolean hidden) {
        android.view.Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            Api30DockBars.setHidden(window, hidden);
        } else {
            int fullscreen = android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN;
            if (hidden) window.addFlags(fullscreen);
            else window.clearFlags(fullscreen);
            if (Build.VERSION.SDK_INT >= 19) {
                int immersive = View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                window.getDecorView().setSystemUiVisibility(hidden
                        ? normalSystemUiVisibility | immersive : normalSystemUiVisibility);
            }
        }
    }

    private void updateDockArtwork() {
        if (dockArtwork == null) return;
        if (currentArtwork == null) dockArtwork.setImageResource(R.mipmap.cassette_launcher);
        else dockArtwork.setImageBitmap(currentArtwork);
        updateEnergyBlissTrack();
        updateSonyTrack();
        if (!dockVisualizerOnly && usesAlbumBackdrop(dockBackground)) {
            dockCoverBackdrop.show(currentArtwork, dockBackground == DOCK_ALBUM_BLUR);
        }
    }

    @android.annotation.TargetApi(28)
    private static final class Api28DockInsets {
        static void install(View view, int padding) {
            view.setOnApplyWindowInsetsListener((target, insets) -> {
                android.view.DisplayCutout cutout = insets.getDisplayCutout();
                target.setPadding(padding + (cutout == null ? 0 : cutout.getSafeInsetLeft()),
                        padding + (cutout == null ? 0 : cutout.getSafeInsetTop()),
                        padding + (cutout == null ? 0 : cutout.getSafeInsetRight()),
                        padding + (cutout == null ? 0 : cutout.getSafeInsetBottom()));
                return insets;
            });
        }
    }

    @android.annotation.TargetApi(30)
    private static final class Api30DockBars {
        static void installViewport(View backdrop) {
            backdrop.setOnApplyWindowInsetsListener((target, insets) -> {
                android.graphics.Insets safe = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout());
                target.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
        }

        static void setHidden(android.view.Window window, boolean hidden) {
            android.view.WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return;
            int bars = android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars();
            if (hidden) {
                controller.setSystemBarsBehavior(android.view.WindowInsetsController
                        .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(bars);
            } else {
                controller.show(bars);
            }
        }
    }

    @android.annotation.TargetApi(33)
    private static final class Api33DockBack {
        static Runnable register(Activity activity, Runnable action) {
            android.window.OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
            android.window.OnBackInvokedCallback callback = action::run;
            dispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    callback);
            return () -> dispatcher.unregisterOnBackInvokedCallback(callback);
        }
    }

    private void chooseSoloistFile(int requestCode) {
        if (importingSoloist) return;
        Intent picker = new Intent(Intent.ACTION_GET_CONTENT);
        picker.setType("*/*");
        picker.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(picker, tr(R.string.choose_soloist_file)), requestCode);
        } catch (Exception error) {
            showUiError(tr(R.string.file_picker_error, error.getMessage()));
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_APP_FONT) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                changeAppFont(data.getData());
            }
            return;
        }
        if (requestCode == REQUEST_SOLOIST_KEY_QR) {
            if (resultCode == RESULT_OK && data != null) {
                String scannedKey = data.getStringExtra(SoloistKeyScannerActivity.EXTRA_KEY);
                if (scannedKey != null && scannedKey.length() != 0) {
                    apiKeyInput.setText(scannedKey);
                    apiKeyInput.setError(null);
                    Toast.makeText(this, tr(R.string.key_scanned),
                            Toast.LENGTH_SHORT).show();
                }
            }
            return;
        }
        if ((requestCode != REQUEST_ARM64 && requestCode != REQUEST_ARM32)
                || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        boolean arm64 = requestCode == REQUEST_ARM64;
        Uri uri = data.getData();
        String abi = arm64 ? "ARM64" : "ARM32";
        File target = new File(getFilesDir(), arm64 ? "soloist-arm64" : "soloist-arm32");
        importingSoloist = true;
        fileStatusView.setText(tr(R.string.importing_soloist, abi));
        SOLOIST_IMPORTS.execute(() -> {
            String errorMessage = null;
            try {
                InputStream input = getContentResolver().openInputStream(uri);
                if (input == null) throw new IOException(tr(R.string.file_read_error));
                SoloistFileImporter.install(input, target, arm64, languageResources);
            } catch (Exception error) {
                errorMessage = error.getMessage();
                if (errorMessage == null) errorMessage = error.getClass().getSimpleName();
            }
            String failure = errorMessage;
            handler.post(() -> {
                if (destroyed) return;
                importingSoloist = false;
                updateFileStatus();
                if (failure == null) appendUiLog(tr(R.string.imported_soloist, abi));
                else showUiError(tr(R.string.import_error, failure));
            });
        });
    }

    private void startSoloist() {
        String cpuAbi = currentCpuAbi();
        if (!cpuAbi.startsWith("arm") && !cpuAbi.startsWith("armeabi")) {
            String message = tr(R.string.unsupported_cpu, cpuAbi);
            showUiError(message);
            return;
        }
        String name = deviceNameInput.getText().toString().replace('\n', ' ').replace('\r', ' ').trim();
        if (name.length() == 0) {
            deviceNameInput.setError(tr(R.string.device_name_required));
            return;
        }
        String enteredKey = apiKeyInput.getText().toString().trim();
        String key;
        try {
            if (enteredKey.length() != 0) {
                key = enteredKey;
                SoloistApiKeyStore.save(this, key);
            } else {
                key = SoloistApiKeyStore.read(this);
            }
        } catch (Exception error) {
            showUiError(tr(R.string.key_access_error, error.getMessage()));
            return;
        }
        if (key.length() == 0) {
            apiKeyInput.setError(tr(R.string.key_required));
            return;
        }
        apiKeyHintView.setText(apiKeyStorageHint());
        deleteSavedKeyButton.setEnabled(SoloistApiKeyStore.hasSavedKey(this));
        boolean arm64 = isArm64App();
        File binary = new File(getFilesDir(), arm64 ? "soloist-arm64" : "soloist-arm32");
        if (!binary.isFile() && !hasBundledBinary(arm64)) {
            statusView.setText(tr(R.string.import_required, arm64 ? "ARM64" : "ARM32"));
            return;
        }
        LegacyPreferences.apply(getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                .edit().putString(SpotifyConnectService.PREFERENCE_DEVICE_NAME, name));
        Intent service = new Intent(this, SpotifyConnectService.class)
                .setAction(SpotifyConnectService.ACTION_START_SOLOIST)
                .putExtra(SpotifyConnectService.EXTRA_API_KEY, key);
        try {
            if (Build.VERSION.SDK_INT >= 26) Api26ServiceStarter.startForeground(this, service);
            else startService(service);
            apiKeyInput.setText("");
            startButton.setEnabled(false);
            statusView.setText(tr(R.string.initializing_audio));
        } catch (RuntimeException | LinkageError error) {
            startButton.setEnabled(true);
            showUiError(tr(R.string.service_start_error, error));
        }
    }

    private String apiKeyStorageHint() {
        if (SoloistApiKeyStore.hasSavedKey(this)) {
            return tr(R.string.stored_key_hint);
        }
        return Build.VERSION.SDK_INT >= 23
                ? tr(R.string.key_keystore_hint)
                : tr(R.string.key_private_hint);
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
        fileStatusView.setText(tr(R.string.abi_status, current,
                tr(selectedReady ? R.string.soloist_ready : R.string.abi_executable_missing),
                tr(arm64Ready ? R.string.ready : R.string.missing),
                tr(arm32Ready ? R.string.ready : R.string.missing)));
    }

    private void startSocketPolling() {
        handler.removeCallbacks(socketPoll);
        handler.post(socketPoll);
    }

    private void stopSocketPolling() {
        handler.removeCallbacks(socketPoll);
        freezePlaybackProgress();
        showQueue(null);
        WebSocket old = webSocket;
        webSocket = null;
        connectedPort = null;
        if (old != null) old.close(1000, "activity paused");
    }

    private void connectToSoloistIfReady() {
        if (webSocketClient == null) return;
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
            queueRequested = false;
            queueReplyPending = false;
            Request request = new Request.Builder().url("ws://127.0.0.1:" + portNumber).build();
            webSocket = webSocketClient.newWebSocket(request, new WebSocketListener() {
                @Override public void onOpen(WebSocket socket, Response response) {
                    consecutiveWebSocketFailures = 0;
                    socket.send("{\"type\":\"command\",\"command\":\"get_auth_state\"}");
                    appendUiLog(tr(R.string.websocket_connected));
                }

                @Override public void onMessage(WebSocket socket, String text) {
                    handler.post(() -> {
                        if (webSocket != socket) return;
                        try {
                            handleSoloistEvent(new JSONObject(text));
                        } catch (Exception error) {
                            appendUiLog(tr(R.string.websocket_message_error, error.getMessage()));
                        }
                    });
                }

                @Override public void onFailure(WebSocket socket, Throwable error, Response response) {
                    handler.post(() -> {
                        if (!clearDisconnectedSocket(socket)) return;
                        if (receiverRunning && ++consecutiveWebSocketFailures >= 5) {
                            appendUiLog(tr(R.string.websocket_retry_error, error.getMessage()));
                            consecutiveWebSocketFailures = 0;
                        }
                    });
                }

                @Override public void onClosed(WebSocket socket, int code, String reason) {
                    handler.post(() -> clearDisconnectedSocket(socket));
                }
            });
        } catch (Exception error) {
            appendUiLog(tr(R.string.websocket_prep_error, error.getMessage()));
        }
    }

    private boolean clearDisconnectedSocket(WebSocket socket) {
        if (webSocket != socket) return false;
        webSocket = null;
        connectedPort = null;
        freezePlaybackProgress();
        showQueue(null);
        return true;
    }

    static String readSmallFile(File file) throws Exception {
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
            if (!loggedIn) {
                resetPlaybackProgress();
                queueRequested = false;
                queueReplyPending = false;
                showQueue(null);
            } else if (!queueRequested) {
                queueRequested = true;
                sendCommand("get_state");
                requestQueue();
            }
            if (loggedIn) {
                statusView.setText(tr(R.string.spotify_connected));
            } else if (SpotifyConnectService.isRestoringSoloistSession()) {
                statusView.setText(tr(R.string.restoring_session));
            } else {
                statusView.setText(tr(R.string.pair_spotify));
            }
        } else if ("playback_state".equals(type) || "track_changed".equals(type)) {
            JSONObject item = event.optJSONObject("item");
            String state = event.optString("status", "");
            if (item != null) updateTrack(item, state);
            else if ("playback_state".equals(type)) resetPlaybackProgress();
            applyPlaybackPosition(event.optJSONObject("position"));
        } else if ("queue_changed".equals(type)) {
            handleQueueUpdate(event.optJSONArray("upcoming"));
        } else if ("position_sync".equals(type)) {
            applyPlaybackPosition(event.optJSONObject("position"));
        } else if ("playback_changed".equals(type)) {
            String state = event.optString("status", "");
            trackPlaying = "playing".equals(state);
            if (!trackPlaying) freezePlaybackProgress();
            runOnUiThread(() -> {
                statusView.setText(tr(R.string.playback_state, playbackLabel(state)));
                updatePlayPauseAppearance();
            });
        }
    }

    private String playbackLabel(String state) {
        switch (state) {
            case "playing": return tr(R.string.playing);
            case "paused": return tr(R.string.paused);
            case "stopped": return tr(R.string.stopped);
            default: return state;
        }
    }

    private void addQueueSection(LinearLayout trackCard) {
        queueLimit = Math.max(1, Math.min(MAX_QUEUE_LIMIT,
                getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                        .getInt(QUEUE_LIMIT_KEY, 10)));
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headingParams = params(-1, -2);
        headingParams.topMargin = dp(12);
        trackCard.addView(header, headingParams);
        header.addView(text(tr(R.string.up_next), 14, 0xFFFFFFFF, true),
                new LinearLayout.LayoutParams(0, -2, 1f));
        queueLimitButton = smallButton(languageResources.getQuantityString(R.plurals.track_count, queueLimit, queueLimit));
        queueLimitButton.setContentDescription(tr(R.string.queue_limit_settings));
        header.addView(queueLimitButton, params(-2, dp(44)));
        queueLimitButton.setOnClickListener(v -> chooseQueueLimit());

        nextTrackRow = new LinearLayout(this);
        nextTrackRow.setGravity(Gravity.CENTER_VERTICAL);
        nextTrackRow.setVisibility(View.GONE);
        trackCard.addView(nextTrackRow, params(-1, -2));
        nextTrackArtwork = new ImageView(this);
        nextTrackArtwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        nextTrackArtwork.setContentDescription(tr(R.string.next_artwork));
        nextTrackRow.addView(nextTrackArtwork, params(dp(48), dp(48)));
        LinearLayout nextTrackDetails = new LinearLayout(this);
        nextTrackDetails.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams nextTextParams = new LinearLayout.LayoutParams(0, -2, 1f);
        nextTextParams.leftMargin = dp(10);
        nextTrackRow.addView(nextTrackDetails, nextTextParams);
        nextTrackTitle = text("", 16, 0xFFFFFFFF, true);
        configureTitleMarquee(nextTrackTitle);
        nextTrackDetails.addView(nextTrackTitle, params(-1, -2));
        nextTrackArtist = text("", 12, 0xFFB3B3B3, false);
        nextTrackDetails.addView(nextTrackArtist, params(-1, -2));

        queueView = text(tr(R.string.queue_waiting), 13, 0xFFB3B3B3, false);
        queueView.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams queueParams = params(-1, -2);
        queueParams.topMargin = dp(6);
        trackCard.addView(queueView, queueParams);
    }

    private void chooseQueueLimit() {
        SettingsDialog dialog = new SettingsDialog(this, tr(R.string.queue_limit_title));
        dialog.addLabel(tr(R.string.queue_limit_hint, MAX_QUEUE_LIMIT), 0);
        EditText input = new EditText(dialog.getContext());
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setContentDescription(tr(R.string.queue_count_label));
        input.setText(Integer.toString(queueLimit));
        input.selectAll();
        dialog.styleInput(input);
        dialog.addControl(input, 10);
        dialog.addCloseAction(tr(R.string.cancel));
        dialog.addAction(tr(R.string.save), true, view -> {
            int limit;
            try {
                limit = Integer.parseInt(input.getText().toString().trim());
            } catch (NumberFormatException error) {
                limit = 0;
            }
            if (limit < 1 || limit > MAX_QUEUE_LIMIT) {
                input.setError(tr(R.string.queue_count_error, MAX_QUEUE_LIMIT));
                return;
            }
            queueLimit = limit;
            LegacyPreferences.apply(getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, MODE_PRIVATE)
                    .edit().putInt(QUEUE_LIMIT_KEY, limit));
            queueLimitButton.setText(languageResources.getQuantityString(R.plurals.track_count, limit, limit));
            showQueue(upcomingQueue);
            requestQueue();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void requestQueue() {
        WebSocket socket = webSocket;
        if (socket == null || !queueRequested || queueReplyPending) return;
        requestedQueueLimit = queueLimit;
        queueReplyPending = socket.send("{\"type\":\"command\",\"command\":\"get_queue\",\"limit\":"
                + requestedQueueLimit + "}");
    }

    private void handleQueueUpdate(JSONArray upcoming) {
        boolean wasWaiting = queueReplyPending;
        queueReplyPending = false;
        showQueue(upcoming);
        if (wasWaiting && requestedQueueLimit != queueLimit) {
            requestQueue();
        } else if (!wasWaiting && queueLimit > QUEUE_BROADCAST_LIMIT && upcoming != null
                && upcoming.length() == QUEUE_BROADCAST_LIMIT) {
            // Broadcasts include only the first ten entries. Ask for the rest once.
            requestQueue();
        }
    }

    private void showQueue(JSONArray upcoming) {
        upcomingQueue = upcoming;
        StringBuilder rows = new StringBuilder();
        int displayed = 0;
        String cover = "";
        nextTrackName = "";
        nextTrackRow.setVisibility(View.GONE);
        if (upcoming != null) {
            for (int i = 0; i < upcoming.length() && displayed < queueLimit; i++) {
                JSONObject entry = upcoming.optJSONObject(i);
                JSONObject item = entry == null ? null : entry.optJSONObject("item");
                if (item == null) continue;
                JSONObject decorations = item.optJSONObject("decorations");
                JSONObject identity = decorations == null ? null : decorations.optJSONObject("identity");
                String title = identity == null ? "" : identity.optString("name", "");
                if (title.length() == 0) title = tr(R.string.title_unknown);
                String artists = trackArtists(item, decorations);
                if (++displayed == 1) {
                    nextTrackRow.setVisibility(View.VISIBLE);
                    String prefix = queueLimit == 1 ? "" : "1. ";
                    nextTrackName = title;
                    setTrackTitle(nextTrackTitle, prefix + title);
                    nextTrackArtist.setText(artists);
                    nextTrackArtist.setVisibility(artists.length() == 0 ? View.GONE : View.VISIBLE);
                    cover = nextTrackCover(decorations);
                } else {
                    if (rows.length() > 0) rows.append('\n');
                    rows.append(displayed).append(". ").append(title);
                    if (artists.length() != 0) rows.append(" · ").append(artists);
                }
            }
        }
        updateNextTrackArtwork(cover);
        updateDockNextTrack();
        queueView.setVisibility(displayed == 1 ? View.GONE : View.VISIBLE);
        queueView.setText(upcoming == null ? tr(R.string.queue_waiting)
                : displayed == 0 ? tr(R.string.queue_empty) : rows.toString());
    }

    private static String nextTrackCover(JSONObject decorations) {
        if (decorations == null) return "";
        JSONObject visual = decorations.optJSONObject("visual_identity");
        JSONObject parent = decorations.optJSONObject("parent");
        JSONObject album = parent == null ? null : parent.optJSONObject("entity");
        JSONObject albumDetails = album == null ? null : album.optJSONObject("decorations");
        JSONObject albumVisual = albumDetails == null ? null : albumDetails.optJSONObject("visual_identity");
        return selectBestCover(visual == null ? null : visual.optJSONArray("cover"),
                albumVisual == null ? null : albumVisual.optJSONArray("cover"));
    }

    private void updateNextTrackArtwork(String url) {
        if (url.equals(nextArtworkUrl) && url.length() != 0) return;
        nextArtworkUrl = url;
        if (nextArtworkCall != null) nextArtworkCall.stop();
        nextArtworkCall = null;
        nextTrackBitmap = null;
        nextTrackArtwork.setImageResource(R.mipmap.cassette_launcher);
        updateDockNextArtwork();
        if (!url.startsWith("https://")) return;
        nextArtworkCall = ArtworkRequest.start(this, url, Build.VERSION.SDK_INT < 16 ? 2 : 1, (thumbnail, error) -> {
            if (thumbnail != null && url.equals(nextArtworkUrl)) {
                nextTrackBitmap = thumbnail;
                nextTrackArtwork.setImageBitmap(thumbnail);
                updateDockNextArtwork();
            }
        });
    }

    private void updateTrack(JSONObject item, String playbackStatus) {
        JSONObject decorations = item.optJSONObject("decorations");
        JSONObject identity = decorations == null ? null : decorations.optJSONObject("identity");
        String uri = item.optString("uri", "");
        if (!uri.equals(playbackUri)) {
            resetPlaybackProgress();
            playbackUri = uri;
        }
        JSONObject playback = decorations == null ? null : decorations.optJSONObject("playback");
        durationMs = playback == null ? 0 : Math.max(0L, playback.optLong("duration_ms"));
        if (playbackStatus.length() != 0 && !"playing".equals(playbackStatus)) freezePlaybackProgress();
        else renderPlaybackProgress();
        String title = identity == null ? "" : identity.optString("name", "");
        String artists = trackArtists(item, decorations);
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
            if (cover.length() == 0 && albumDecorations != null) {
                JSONObject albumVisual = albumDecorations.optJSONObject("visual_identity");
                if (albumVisual != null) cover = selectBestCover(albumVisual.optJSONArray("cover"));
            }
        }
        final String finalTitle = title;
        final String finalArtists = artists;
        final String finalAlbum = album;
        final String finalCover = cover;
        if (playbackStatus.length() != 0) trackPlaying = "playing".equals(playbackStatus);
        runOnUiThread(() -> {
            updatePlayPauseAppearance();
            setTrackTitle(titleView, finalTitle.length() == 0 ? tr(R.string.title_unknown) : finalTitle);
            artistView.setText(finalArtists.length() == 0 ? tr(R.string.artist_unknown) : finalArtists);
            albumView.setText(finalAlbum.length() == 0 ? playbackLabel(playbackStatus) : finalAlbum);
            currentAlbumName = finalAlbum;
            updateDockNowPlaying();
            if (finalCover.length() != 0 && (!finalCover.equals(artworkUrl)
                    || (artworkRetryAfter != 0 && android.os.SystemClock.elapsedRealtime() >= artworkRetryAfter))) {
                loadArtwork(finalCover);
            }
            else if (finalCover.length() == 0) {
                artworkUrl = null;
                currentArtwork = null;
                artworkView.setImageDrawable(roundDrawable(COLOR_CARD, dp(12)));
                updateDockArtwork();
            }
            if (playbackStatus.length() != 0) statusView.setText(tr(R.string.playback_state, playbackLabel(playbackStatus)));
        });
    }

    private void applyPlaybackPosition(JSONObject position) {
        if (position == null || !position.has("position_ms")) return;
        long now = System.currentTimeMillis();
        long timestamp = position.optLong("timestamp_ms", now);
        positionSpeed = Math.max(0, position.optDouble("speed", 0));
        if (Double.isNaN(positionSpeed) || Double.isInfinite(positionSpeed)) positionSpeed = 0;
        positionMs = Math.max(0L, position.optLong("position_ms"))
                + (long) (Math.max(0L, now - timestamp) * positionSpeed);
        positionElapsedMs = android.os.SystemClock.elapsedRealtime();
        renderPlaybackProgress();
    }

    private long currentPlaybackPosition() {
        long elapsed = android.os.SystemClock.elapsedRealtime() - positionElapsedMs;
        long current = positionMs + (long) (elapsed * positionSpeed);
        return durationMs > 0 ? Math.min(current, durationMs) : current;
    }

    private void freezePlaybackProgress() {
        positionMs = currentPlaybackPosition();
        positionSpeed = 0;
        renderPlaybackProgress();
    }

    private void resetPlaybackProgress() {
        playbackUri = "";
        durationMs = positionMs = 0;
        positionSpeed = 0;
        renderPlaybackProgress();
    }

    private void renderPlaybackProgress() {
        handler.removeCallbacks(playbackTick);
        long position = currentPlaybackPosition();
        if (dockSonyVisualizer != null) dockSonyVisualizer.setPlayback(position, trackPlaying);
        int progress = durationMs > 0 ? (int) (1000.0 * position / durationMs) : 0;
        boolean moving = positionSpeed > 0 && durationMs > 0 && position < durationMs;
        playbackProgress.setProgress(progress);
        playbackProgress.setMoving(!dockMode && moving);
        playbackProgress.invalidate();
        String elapsed = formatPlaybackTime(position);
        String duration = durationMs > 0 ? formatPlaybackTime(durationMs) : "--:--";
        if (dockMode && dockProgress != null) {
            dockProgress.setProgress(progress);
            dockProgress.setMoving(!dockVisualizerOnly && moving);
            dockProgress.setContentDescription(tr(R.string.progress_description, elapsed, duration));
            dockProgress.invalidate();
            dockElapsedTime.setText(elapsed);
            dockDurationTime.setText(duration);
        }
        elapsedTimeView.setText(elapsed);
        durationTimeView.setText(duration);
        if (positionSpeed > 0 && (durationMs == 0 || position < durationMs)) {
            handler.postDelayed(playbackTick, 1000L);
        }
    }

    private static String formatPlaybackTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long remainder = seconds % 60;
        return (seconds / 60) + ":" + (remainder < 10 ? "0" : "") + remainder;
    }

    static String selectBestCover(JSONArray... coverLists) {
        String bestUrl = "";
        int bestRank = -1;
        for (JSONArray covers : coverLists) {
            if (covers == null) continue;
            for (int i = 0; i < covers.length(); i++) {
                JSONObject candidate = covers.optJSONObject(i);
                if (candidate == null) continue;
                String url = candidate.optString("url", "");
                if (url.length() == 0) continue;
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
        }
        return bestUrl;
    }

    static String trackArtists(JSONObject item, JSONObject decorations) {
        String artists = decorations == null ? "" : joinCreators(decorations.optJSONArray("creators"));
        return artists.length() == 0 && item != null ? joinCreators(item.optJSONArray("creators")) : artists;
    }

    private static String joinCreators(JSONArray creators) {
        if (creators == null) return "";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < creators.length(); i++) {
            JSONObject entry = creators.optJSONObject(i);
            JSONObject entity = entry == null ? null : entry.optJSONObject("entity");
            JSONObject decorations = entity == null ? null : entity.optJSONObject("decorations");
            JSONObject identity = decorations == null ? null : decorations.optJSONObject("identity");
            String name = identity == null ? "" : identity.optString("name", "");
            if (name.length() == 0) continue;
            if (result.length() > 0) result.append(", ");
            result.append(name);
        }
        return result.toString();
    }

    private void loadArtwork(String url) {
        if (currentArtworkCall != null) currentArtworkCall.stop();
        artworkUrl = url;
        artworkRetryAfter = 0;
        currentArtwork = null;
        artworkView.setImageDrawable(roundDrawable(COLOR_CARD, dp(12)));
        updateDockArtwork();
        currentArtworkCall = ArtworkRequest.start(this, url, 1, (bitmap, error) -> {
            if (!url.equals(artworkUrl)) return;
            if (bitmap != null) {
                currentArtwork = bitmap;
                artworkView.setImageBitmap(bitmap);
                updateDockArtwork();
            } else if (error != null) {
                artworkRetryAfter = android.os.SystemClock.elapsedRealtime() + 30000L;
                appendUiLog(tr(R.string.artwork_download_error, error));
            }
        });
    }

    private void sendCommand(String command) {
        WebSocket socket = webSocket;
        if (socket == null) {
            statusView.setText(tr(R.string.waiting_soloist));
            return;
        }
        socket.send("{\"type\":\"command\",\"command\":\"" + command + "\"}");
    }

    private void displayLogs(String serviceLog) {
        if (logsView == null) return;
        // Follow new lines only if the reader has left the log at the bottom.
        final boolean followLog = logsVisible && !draggingLogs && logsScroll != null
                && (logsScroll.getChildCount() == 0
                || logsScroll.getScrollY() + logsScroll.getHeight()
                >= logsScroll.getChildAt(0).getHeight() - dp(12));
        StringBuilder text = new StringBuilder();
        if (serviceLog != null && serviceLog.length() != 0) text.append(serviceLog);
        if (localDiagnostics.length() > 0) {
            if (text.length() > 0) text.append('\n');
            text.append(localDiagnostics);
        }
        String updatedLog = text.length() == 0 ? tr(R.string.no_logs) : text.toString();
        if (updatedLog.contentEquals(logsView.getText())) return;
        int previousScrollY = logsScroll == null ? 0 : logsScroll.getScrollY();
        logsView.setText(updatedLog);
        if (followLog) {
            logsScroll.post(() -> {
                if (!logsVisible || draggingLogs || logsScroll.getScrollY() != previousScrollY) return;
                logsScroll.scrollTo(0, Math.max(0, logsView.getHeight() - logsScroll.getHeight()));
            });
        }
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
        button.setTypeface(appTypeface == null ? Typeface.DEFAULT : appTypeface, Typeface.BOLD);
        button.setBackgroundDrawable(buttonBackground(COLOR_GREEN, 0xFF63E78E, 0xFF39453C));
        return button;
    }

    private Button smallButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(12);
        AppFont.apply(button, appTypeface);
        button.setBackgroundDrawable(buttonBackground(0xFF303030, 0xFF474747, 0xFF202020));
        return button;
    }

    private Bitmap createOverflowIcon() {
        int size = dp(24);
        Bitmap glyph = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(glyph);
        android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFFFFFFFF);
        float center = size / 2f;
        for (int dot = -1; dot <= 1; dot++) {
            canvas.drawCircle(center, center + dot * dp(6), dp(2), paint);
        }
        return glyph;
    }

    private android.widget.ImageButton transportButton(String label, Bitmap glyph) {
        android.widget.ImageButton button = new android.widget.ImageButton(this);
        button.setPadding(0, 0, 0, 0);
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        button.setBackgroundDrawable(buttonBackground(0x00000000, 0xFF3A3A3A, 0x00000000));
        button.setImageBitmap(glyph);
        button.setContentDescription(label);
        return button;
    }

    private void updatePlayPauseAppearance() {
        if (playPauseButton == null) return;
        if (dockSonyVisualizer != null) {
            dockSonyVisualizer.setPlayback(currentPlaybackPosition(), trackPlaying);
        }
        Bitmap icon = trackPlaying ? pauseIcon : playIcon;
        String label = trackPlaying ? tr(R.string.pause) : tr(R.string.play);
        playPauseButton.setImageBitmap(icon);
        playPauseButton.setContentDescription(label);
        if (dockPlayPause != null) {
            dockPlayPause.setImageBitmap(icon);
            dockPlayPause.setContentDescription(label);
        }
    }

    private android.graphics.drawable.StateListDrawable buttonBackground(int normal, int pressed,
                                                                          int disabled) {
        android.graphics.drawable.StateListDrawable background =
                new android.graphics.drawable.StateListDrawable();
        background.addState(new int[]{-android.R.attr.state_enabled}, roundDrawable(disabled, dp(32)));
        background.addState(new int[]{android.R.attr.state_pressed}, roundDrawable(pressed, dp(32)));
        background.addState(new int[]{android.R.attr.state_focused}, roundDrawable(pressed, dp(32)));
        background.addState(new int[0], roundDrawable(normal, dp(32)));
        return background;
    }

    private static void configureTitleMarquee(TextView title) {
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.MARQUEE);
        title.setMarqueeRepeatLimit(-1);
    }

    private static void setTrackTitle(TextView view, CharSequence title) {
        if (!android.text.TextUtils.equals(view.getText(), title)) view.setText(title);
    }

    private void updateTitleMarquees() {
        boolean mainVisible = activityResumed && !dockMode;
        boolean dockVisible = activityResumed && dockMode && !dockVisualizerOnly;
        titleView.setSelected(mainVisible);
        nextTrackTitle.setSelected(mainVisible);
        if (dockTitle != null) dockTitle.setSelected(dockVisible);
        if (dockNextTitle != null) dockNextTitle.setSelected(dockVisible);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(appTypeface == null ? Typeface.DEFAULT : appTypeface,
                bold ? Typeface.BOLD : Typeface.NORMAL);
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

    @android.annotation.TargetApi(30)
    private static final class Api30PageInsets {
        static void install(ScrollView scrollView) {
            scrollView.setOnApplyWindowInsetsListener((view, insets) -> {
                // Reserve the normal viewport while immersive bars are still being restored.
                android.graphics.Insets safeArea = insets.getInsetsIgnoringVisibility(
                        android.view.WindowInsets.Type.systemBars()
                                | android.view.WindowInsets.Type.displayCutout());
                int keyboardBottom = insets.getInsets(android.view.WindowInsets.Type.ime()).bottom;
                view.setPadding(safeArea.left, safeArea.top, safeArea.right,
                        Math.max(safeArea.bottom, keyboardBottom));
                return insets;
            });
        }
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
        static int displayFps(android.view.Display display) {
            float fastest = display.getRefreshRate();
            for (float rate : display.getSupportedRefreshRates()) fastest = Math.max(fastest, rate);
            return Math.min(120, Math.max(1, Math.round(fastest)));
        }

        static float preferredRefreshRate(android.view.Window window) {
            return window.getAttributes().preferredRefreshRate;
        }

        static float refreshForTarget(android.view.Display display, int fps) {
            float preferred = Float.MAX_VALUE;
            float fastest = display.getRefreshRate();
            for (float rate : display.getSupportedRefreshRates()) {
                fastest = Math.max(fastest, rate);
                if (Math.round(rate) >= fps) preferred = Math.min(preferred, rate);
            }
            return preferred == Float.MAX_VALUE ? fastest : preferred;
        }

        static void requestRefreshRate(android.view.Window window, android.view.Display display, int fps) {
            setRefreshRate(window, Build.VERSION.SDK_INT >= 34 ? fps : refreshForTarget(display, fps));
        }

        static void setRefreshRate(android.view.Window window, float rate) {
            android.view.WindowManager.LayoutParams attributes = window.getAttributes();
            if (attributes.preferredRefreshRate == rate) return;
            attributes.preferredRefreshRate = rate;
            window.setAttributes(attributes);
        }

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
