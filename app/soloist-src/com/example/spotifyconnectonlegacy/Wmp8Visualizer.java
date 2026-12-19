package com.example.spotifyconnectonlegacy;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.SystemClock;
import android.util.Base64;
import android.view.MotionEvent;

import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Plays the bundled Windows Media Player renderers in a local background surface. */
final class Wmp8Visualizer extends WebView {
    private static final String PAGE = "file:///android_asset/wmp8/index.html";
    private static final long SAMPLE_POLL_MS = 42L;
    // The pre-Chromium Energy Bliss filter reads only the last 512 stereo frames.
    private static final int LEGACY_BLISS_BYTES = 512 * 4;
    private static final long BARS_SAMPLE_MS = 20L;
    final boolean legacyBliss;
    private final VisualizerPcm pcm = new VisualizerPcm();

    private final Runnable feed = this::feedAudio;
    private Wmp8Preset family;
    private VisualizerQuality quality = VisualizerQuality.STANDARD;
    private int preset;
    private int targetFps;
    private float refreshRate;
    private boolean measureFps;
    private int measuredFps;
    private long measuredAt;
    private int sentSequence;
    private boolean ready;
    private boolean closed;
    private boolean audioPending;
    private final ExecutorService energyCoverEncoder = Executors.newSingleThreadExecutor();
    private Future<?> energyCoverTask;
    private Bitmap energyArtwork;
    private String energyCover = "";
    private int energyCoverEdge;
    private CharSequence energyTitle = "";
    private CharSequence energyArtist = "";
    private String energyAlbum = "";
    private String energyTrackScript = "";

    @SuppressLint("SetJavaScriptEnabled")
    Wmp8Visualizer(Context context, boolean legacyBliss) {
        super(context);
        this.legacyBliss = legacyBliss;
        String page = legacyBliss ? "file:///android_asset/wmp8/legacy-bliss.html" : PAGE;
        setBackgroundColor(Color.BLACK);
        setFocusable(false);
        if (Build.VERSION.SDK_INT >= 16) {
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        setVerticalScrollBarEnabled(false);
        setHorizontalScrollBarEnabled(false);
        WebSettings settings = getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(false);
        if (Build.VERSION.SDK_INT >= 11) settings.setAllowContentAccess(false);
        settings.setBlockNetworkLoads(true);
        if (Build.VERSION.SDK_INT >= 16) {
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
        }

        setWebChromeClient(new WebChromeClient() {

            @Override public void onReceivedTitle(WebView view, String title) {
                if (closed || !measureFps || title == null || !title.startsWith("wmp-fps:")) return;
                try {
                    int start = "wmp-fps:".length();
                    int end = title.indexOf(':', start);
                    if (end < 0) return;
                    measuredFps = Integer.parseInt(title.substring(start, end));
                    measuredAt = SystemClock.uptimeMillis();
                } catch (NumberFormatException ignored) {
                    // The regular document title is independent of telemetry.
                }
            }
        });
        setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return true;
            }

            @Override public void onPageFinished(WebView view, String url) {
                if (closed || ready || !page.equals(url)) return;
                ready = true;
                configure();
                DockVisualizer.startPcmCapture(pcm);
                post(feed);
            }
        });
        loadUrl(page);
    }



    void showPreset(Wmp8Preset family, int preset, VisualizerQuality quality, int fps,
                    float refresh, boolean measureFps) {
        if (this.family == family && this.preset == preset && this.quality == quality
                && targetFps == fps && refreshRate == refresh && this.measureFps == measureFps) return;
        this.family = family;
        if (family != Wmp8Preset.ENERGY_BLISS) {
            cancelEnergyCoverTask();
            energyArtwork = null;
            energyCover = energyTrackScript = "";
            energyCoverEdge = 0;
            energyTitle = energyArtist = energyAlbum = "";
        }
        pcm.setSampleIntervalMs(family == Wmp8Preset.BARS ? BARS_SAMPLE_MS : SAMPLE_POLL_MS);
        this.preset = preset;
        this.quality = quality;
        this.targetFps = fps;
        this.refreshRate = refresh;
        this.measureFps = measureFps;
        measuredAt = 0L;
        configure();
    }

    void updateEnergyBlissTrack(CharSequence title, CharSequence artist, String album, Bitmap artwork) {
        if (family != Wmp8Preset.ENERGY_BLISS) return;
        if (energyTrackScript.length() > 0 && energyArtwork == artwork
                && android.text.TextUtils.equals(energyTitle, title)
                && android.text.TextUtils.equals(energyArtist, artist) && energyAlbum.equals(album)) return;
        energyTitle = title;
        energyArtist = artist;
        energyAlbum = album;
        if (energyArtwork != artwork) {
            cancelEnergyCoverTask();
            energyArtwork = artwork;
            energyCover = "";
            energyCoverEdge = 0;
        }
        energyTrackScript = "";
        sendEnergyBlissTrack();
    }

    private void sendEnergyBlissTrack() {
        if (!ready || closed || getWidth() <= 0 || getHeight() <= 0) return;
        if (energyArtwork == null) {
            energyCover = "";
        } else {
            // The cover spans up to 140 units on Energy Bliss's 640 × 480 stage.
            float scale = Math.min(getWidth() / 640f, getHeight() / 480f);
            int edge = Math.max(1, Math.round(140 * scale));
            edge = Math.min(edge, Math.max(energyArtwork.getWidth(), energyArtwork.getHeight()));
            if (energyCoverEdge != edge) {
                energyCoverEdge = edge;
                queueEnergyCover(energyArtwork, edge);
            }
        }
        if (energyTrackScript.length() == 0) {
            energyTrackScript = "track(" + jsString(energyTitle.toString()) + ","
                    + jsString(energyArtist.toString()) + "," + jsString(energyAlbum) + ","
                    + jsString(energyCover) + ")";
        }
        runScript(energyTrackScript);
    }

    private void queueEnergyCover(Bitmap artwork, int edge) {
        cancelEnergyCoverTask();
        energyCoverTask = energyCoverEncoder.submit(() -> {
            String cover = encodeEnergyCover(artwork, edge);
            post(() -> {
                if (closed || family != Wmp8Preset.ENERGY_BLISS
                        || energyArtwork != artwork || energyCoverEdge != edge) return;
                energyCover = cover;
                energyTrackScript = "";
                sendEnergyBlissTrack();
            });
        });
    }

    private void cancelEnergyCoverTask() {
        if (energyCoverTask == null) return;
        energyCoverTask.cancel(false);
        energyCoverTask = null;
    }

    private static String encodeEnergyCover(Bitmap artwork, int edge) {
        int longest = Math.max(artwork.getWidth(), artwork.getHeight());
        Bitmap thumbnail = artwork;
        if (longest > edge) {
            thumbnail = Bitmap.createScaledBitmap(artwork,
                    Math.max(1, Math.round(artwork.getWidth() * (float) edge / longest)),
                    Math.max(1, Math.round(artwork.getHeight() * (float) edge / longest)), true);
        }
        java.io.ByteArrayOutputStream encoded = new java.io.ByteArrayOutputStream();
        try {
            if (!thumbnail.compress(Bitmap.CompressFormat.JPEG, 88, encoded)) return "";
            return "data:image/jpeg;base64," + Base64.encodeToString(encoded.toByteArray(), Base64.NO_WRAP);
        } finally {
            if (thumbnail != artwork) thumbnail.recycle();
        }
    }

    private static String jsString(String value) {
        return org.json.JSONObject.quote(value).replace("\u2028", "\\u2028").replace("\u2029", "\\u2029");
    }

    int measuredFps(long now) {
        return measuredAt > 0 && now - measuredAt < 1800L ? measuredFps : 0;
    }

    void close() {
        closed = true;
        energyCoverEncoder.shutdownNow();
        removeCallbacks(feed);
        DockVisualizer.stopPcmCapture(pcm);
        stopLoading();
        destroy();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        configure();
    }

    private void configure() {
        int viewportWidth = getWidth();
        int viewportHeight = getHeight();
        if (!ready || closed || family == null || viewportWidth <= 0 || viewportHeight <= 0) return;
        int sdk = Build.VERSION.SDK_INT;
        // Energy Bliss uses the native view pixels; the WMP 8 effects use their performance buffers.
        int width = viewportWidth;
        int height = viewportHeight;
        if (family != Wmp8Preset.ENERGY_BLISS) {
            int longest = Math.max(viewportWidth, viewportHeight);
            int edge = quality.bufferEdge(sdk, targetFps);
            if (family == Wmp8Preset.AMBIENCE) {
                if (sdk > 25 && targetFps <= 60) edge = 256;
                // Keep the original 4:3 budget when the window gets closer to square.
                double ratio = Math.min(viewportWidth, viewportHeight) / (double) longest;
                if (ratio > 0.75) edge = (int) (edge * Math.sqrt(0.75 / ratio));
            }
            int minimum = family == Wmp8Preset.AMBIENCE ? 16 : 4;
            width = Math.max(minimum, VisualizerQuality.bufferAxis(viewportWidth, longest, edge, 1));
            height = Math.max(minimum, VisualizerQuality.bufferAxis(viewportHeight, longest, edge, 1));
        }
        int webFps = quality.webFps(sdk, targetFps);
        runScript("configure(" + family.ordinal() + "," + preset + "," + width + "," + height
                + "," + webFps + "," + refreshRate + "," + measureFps + ","
                + viewportWidth + "," + viewportHeight + ")");
        if (family == Wmp8Preset.ENERGY_BLISS) sendEnergyBlissTrack();
    }

    private void feedAudio() {
        if (!ready || closed) return;
        if (!audioPending && isShown() && pcm.read(SystemClock.uptimeMillis())
                && sentSequence != pcm.sequence()) {
            sentSequence = pcm.sequence();
            byte[] samples = pcm.snapshot();
            int length = legacyBliss ? LEGACY_BLISS_BYTES : samples.length;
            String snapshot = Base64.encodeToString(samples, samples.length - length, length, Base64.NO_WRAP);
            String call = "feed('" + snapshot + "')";
            if (Build.VERSION.SDK_INT >= 19) {
                // Drop stale windows instead of queueing FFT work behind a slow render.
                audioPending = true;
                evaluateJavascript(script(call), result -> audioPending = false);
            } else {
                runScript(call);
            }
        }
        postDelayed(feed, family == Wmp8Preset.BARS ? BARS_SAMPLE_MS : SAMPLE_POLL_MS);
    }

    private void runScript(String call) {
        if (Build.VERSION.SDK_INT >= 19) evaluateJavascript(script(call), null);
        else loadUrl("javascript:" + script(call));
    }

    private String script(String call) {
        if (legacyBliss) {
            return "if(window.LegacyBliss){window.LegacyBliss." + call + ";}";
        }
        return "if(window.Wmp8Dock){window.Wmp8Dock." + call + ";}";
    }
}
