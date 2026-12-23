package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.io.IOException;

/** The worker owns the effect buffers. Only the UI thread touches the displayed bitmap. */
final class Wmp8Visualizer extends View {
    private final HandlerThread thread = new HandlerThread("WMP8", Process.THREAD_PRIORITY_BACKGROUND);
    private final Handler worker;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final VisualizerPcm pcm = new VisualizerPcm();
    private final Paint filter = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect viewport = new Rect();
    private Wmp8Preset effect;
    private int preset;
    private VisualizerQuality quality;
    private int fps;
    private float refresh;
    private volatile Scene active;
    private Bitmap frame;
    private long renderedFrames;
    private boolean closed;

    Wmp8Visualizer(Context context) {
        super(context);
        thread.start();
        worker = new Handler(thread.getLooper());
        DockVisualizer.startPcmCapture(pcm);
    }

    void showPreset(Wmp8Preset effect, int preset, VisualizerQuality quality, int fps, float refresh) {
        if (this.effect == effect && this.preset == preset && this.quality == quality
                && this.fps == fps && this.refresh == refresh) return;
        this.effect = effect;
        this.preset = preset;
        this.quality = quality;
        this.fps = fps;
        this.refresh = refresh;
        pcm.setSampleIntervalMs(Math.max(8, Math.min(42, 1000 / Math.max(1, fps))));
        restart();
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        viewport.set(0, 0, w, h);
        restart();
    }

    private void restart() {
        stopScene();
        frame = null;
        invalidate();
        int longest = Math.max(getWidth(), getHeight());
        if (closed || effect == null || getWidth() == 0 || getHeight() == 0) return;
        int edge = quality.bufferEdge(Build.VERSION.SDK_INT, fps);
        if (effect == Wmp8Preset.AMBIENCE) {
            if (Build.VERSION.SDK_INT > 25 && fps <= 60) edge = 256;
            double ratio = Math.min(getWidth(), getHeight()) / (double) longest;
            if (ratio > .75) edge = (int) (edge * Math.sqrt(.75 / ratio));
        }
        int width = Math.max(16, VisualizerQuality.bufferAxis(getWidth(), longest, edge, 1));
        int height = Math.max(16, VisualizerQuality.bufferAxis(getHeight(), longest, edge, 1));
        // The original Plenoptic surface is fixed. Battery requires a square or wider stage.
        if (effect == Wmp8Preset.PLENOPTIC) {
            width = 256;
            height = 192;
        } else if (effect == Wmp8Preset.BATTERY) {
            height = Math.min(width, height);
        }
        active = new Scene(effect, preset, width, height, quality.legacyFps(Build.VERSION.SDK_INT, fps), refresh);
        worker.post(active);
    }

    @Override protected void onDraw(Canvas canvas) {
        if (frame != null) canvas.drawBitmap(frame, null, viewport, filter);
    }

    long renderedFrames() {
        return renderedFrames;
    }

    private void stopScene() {
        Scene old = active;
        active = null;
        if (old == null) return;
        worker.removeCallbacks(old);
        main.removeCallbacks(old.present);
        // Release the native context on its owner thread, after any in-flight frame.
        worker.post(old::release);
    }

    void close() {
        if (closed) return;
        closed = true;
        stopScene();
        DockVisualizer.stopPcmCapture(pcm);
        main.removeCallbacksAndMessages(null);
        worker.post(thread::quit);
        frame = null;
    }

    private final class Scene implements Runnable {
        final Wmp8Preset family;
        final int choice, width, height, limit;
        final float hz;
        final VisualizerFrameCadence cadence = new VisualizerFrameCadence();
        final Runnable present = this::presentFrame;
        Wmp8Engine engine;
        Wmp8Renderer fallback;
        int[] pixels;
        long lastPlaying;
        int sequence;
        boolean visible;
        long deadline;

        Scene(Wmp8Preset family, int choice, int width, int height, int limit, float hz) {
            this.family = family;
            this.choice = choice;
            this.width = width;
            this.height = height;
            this.limit = limit;
            this.hz = hz;
        }

        void release() {
            if (engine != null) engine.close();
            engine = null;
        }

        private void render(boolean playing) {
            if (fallback == null && Build.VERSION.SDK_INT >= 18) {
                try {
                    if (engine == null) {
                        engine = new Wmp8Engine(getContext().getAssets(), family, choice,
                                width, height, limit, hz);
                    }
                    engine.render(playing ? pcm.snapshot() : null);
                    pixels = engine.pixels;
                    return;
                } catch (IOException | RuntimeException | LinkageError failure) {
                    Log.w("Wmp8Visualizer", "Cannot render " + family + " preset " + choice, failure);
                    release();
                }
            }
            if (fallback == null) fallback = new Wmp8Renderer(family, choice, width, height);
            if (playing) fallback.render(pcm.snapshot());
            pixels = playing ? fallback.pixels : null;
        }

        @Override public void run() {
            if (active != this) return;
            long started = System.nanoTime();
            long now = SystemClock.uptimeMillis();
            boolean playing = pcm.read(now);
            if (playing ? sequence == pcm.sequence() : !visible && (engine == null || now - lastPlaying > 800)) {
                worker.postDelayed(this, playing ? 5 : 65);
                return;
            }
            if (playing) {
                lastPlaying = now;
                sequence = pcm.sequence();
            }
            render(playing);
            visible = playing;
            long delay = cadence.frameDelayMs(limit, hz, started, playing);
            deadline = SystemClock.uptimeMillis() + delay;
            if (active == this) main.post(present);
        }

        private void presentFrame() {
            if (active != this) return;
            if (pixels != null) {
                if (frame == null) frame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                frame.setPixels(pixels, 0, width, 0, 0, width, height);
                renderedFrames++;
            } else {
                frame = null;
            }
            invalidate();
            // Schedule only after copying so slow UI frames cannot queue stale audio.
            worker.postAtTime(this, deadline);
        }
    }
}
