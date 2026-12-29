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
        // PCM arrives in chunks. Publish often enough that rounding to the next chunk
        // doesn't turn a 30 fps request into a 15 fps feed.
        pcm.setSampleIntervalMs(Math.max(8, Math.min(32, 500 / Math.max(1, fps))));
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
        active = new Scene(effect, preset, width, height, VisualizerQuality.wmp8Fps(Build.VERSION.SDK_INT, fps), refresh);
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
        final int choice, width, height, limit, softwareWidth, softwareHeight;
        final float hz;
        final VisualizerFrameCadence cadence = new VisualizerFrameCadence();
        final Runnable present = this::presentFrame;
        Wmp8Engine engine;
        Wmp8Renderer fallback;
        int[] pixels;
        long lastPlaying;
        int sequence;
        int slowFrames;
        boolean shrinkBuffer;
        int bitmapWidth, bitmapHeight;
        boolean visible;
        long deadline;

        Scene(Wmp8Preset family, int choice, int width, int height, int limit, float hz) {
            this.family = family;
            this.choice = choice;
            softwareWidth = width;
            softwareHeight = height;
            boolean plenoptic = family == Wmp8Preset.PLENOPTIC;
            this.width = plenoptic ? 256 : width;
            this.height = plenoptic ? 192 : family == Wmp8Preset.BATTERY ? Math.min(width, height) : height;
            this.limit = limit;
            this.hz = hz;
        }

        void release() {
            if (engine != null) engine.close();
            engine = null;
        }

        private void render(boolean playing) {
            // Keep the original effect on slow frames. Cadence handles missed deadlines.
            if (fallback == null && Build.VERSION.SDK_INT >= 18) {
                try {
                    if (engine == null) {
                        engine = new Wmp8Engine(getContext().getAssets(), family, choice,
                                width, height, limit, hz);
                    }
                    if (active != this) return;
                    engine.render(playing ? pcm.snapshot() : null);
                    pixels = engine.pixels;
                    bitmapWidth = width;
                    bitmapHeight = height;
                    return;
                } catch (IOException | RuntimeException | LinkageError failure) {
                    Log.w("Wmp8Visualizer", "Cannot render " + family + " preset " + choice, failure);
                    release();
                }
            }
            if (fallback == null || shrinkBuffer) {
                bitmapWidth = shrinkBuffer ? Math.max(16, bitmapWidth * 3 / 4) : softwareWidth;
                bitmapHeight = shrinkBuffer ? Math.max(16, bitmapHeight * 3 / 4) : softwareHeight;
                slowFrames = 0;
                shrinkBuffer = false;
                cadence.reset();
                fallback = new Wmp8Renderer(family, choice, bitmapWidth, bitmapHeight);
            }
            if (playing) {
                long start = System.nanoTime();
                fallback.render(pcm.snapshot());
                if (Build.VERSION.SDK_INT <= 25 && Math.max(bitmapWidth, bitmapHeight) > 100
                        && System.nanoTime() - start > 1_000_000_000L / limit) {
                    shrinkBuffer = ++slowFrames >= 5;
                } else {
                    slowFrames = 0;
                }
            }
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
                if (frame == null || frame.getWidth() != bitmapWidth || frame.getHeight() != bitmapHeight) {
                    frame = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
                }
                frame.setPixels(pixels, 0, bitmapWidth, 0, 0, bitmapWidth, bitmapHeight);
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
