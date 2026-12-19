package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.view.View;

/** Draws audio reactive trails into a small feedback buffer behind the dock controls. */
final class DockVisualizer extends View {
    private static final int BACKGROUND = 0xFF080611;
    private static final int SAMPLE_INTERVAL_MS = 42;
    private static final int TRAIL_FADE_MS = 850;
    private static final int[] PALETTE = {
            0xFF66DAFF, 0xFF933EFF, 0xFFFF4B83, 0xFFFFB45E, 0xFF55F2AF, 0xFF4D73FF
    };

    private final int[] framePalette = new int[PALETTE.length];
    private static volatile boolean capturing;
    private static volatile VisualizerPcm pcmCapture;
    // The timestamp and three 8-bit band levels are published atomically.
    private static volatile long signal;
    private static long lastSampleMs;

    private final Paint imagePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path trace = new Path();
    private final Rect screen = new Rect();
    private boolean alchemy;

    private AlchemyFrames alchemyFrames;
    private Bitmap alchemyFrame;
    private Bitmap history;
    private Bitmap frame;
    private Canvas historyCanvas;
    private Canvas frameCanvas;
    private boolean active;
    private final VisualizerFrameCadence cadence = new VisualizerFrameCadence();
    private int bufferEdge = VisualizerQuality.STANDARD.bufferEdge(
            Build.VERSION.SDK_INT, VisualizerQuality.STANDARD.fps);
    private long renderedFrames;
    private long lastMotionAt = -1L;
    private boolean afterimageScheduled;
    private final Runnable drawAfterimage = () -> {
        afterimageScheduled = false;
        invalidate();
    };
    private long nextFrameAt;
    private long frameLateness;
    private long frameIntervalNanos;
    private float feedbackStep;
    private float riseRetention;
    private float fallRetention;
    private float baselineRetention;
    private float pulseRetention;
    private int feedbackAlpha;
    private float bass;
    private float mid;
    private float treble;
    private float baseline;
    private float pulse;
    private float angle;

    DockVisualizer(Context context) {
        super(context);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
        updateFrameTiming();
    }



    static void startPcmCapture(VisualizerPcm capture) {
        pcmCapture = capture;
    }

    static void stopPcmCapture(VisualizerPcm capture) {
        if (pcmCapture == capture) pcmCapture = null;
    }

    static boolean isCapturingPcm() {
        return capturing || pcmCapture != null;
    }

    static void offerPcm(byte[] pcm, int offset, int length) {
        VisualizerPcm target = pcmCapture;
        if (target != null) {
            target.offer(pcm, offset, length, SystemClock.uptimeMillis());
            return;
        }
        if (!capturing || length < 32) return;
        long now = SystemClock.uptimeMillis();
        if (now - lastSampleMs < SAMPLE_INTERVAL_MS) return;
        lastSampleMs = now;
        int start = (offset + 3) & ~3;
        int end = Math.min(offset + length, start + 2048);
        float slow = 0;
        float fast = 0;
        float lowPower = 0;
        float midPower = 0;
        float highPower = 0;
        int count = 0;
        for (int i = start; i + 3 < end; i += 4) {
            int left = (short) ((pcm[i] & 0xff) | (pcm[i + 1] << 8));
            int right = (short) ((pcm[i + 2] & 0xff) | (pcm[i + 3] << 8));
            float sample = (left + right) / 65536f;
            slow += 0.022f * (sample - slow);
            fast += 0.26f * (sample - fast);
            float middle = fast - slow;
            float high = sample - fast;
            lowPower += slow * slow;
            midPower += middle * middle;
            highPower += high * high;
            count++;
        }
        if (count == 0) return;
        signal = (now << 24)
                | ((long) encodeLevel(lowPower, count, 4.5f) << 16)
                | ((long) encodeLevel(midPower, count, 5.6f) << 8)
                | encodeLevel(highPower, count, 11f);
    }

    private static int encodeLevel(float power, int count, float gain) {
        return Math.min(255, (int) (Math.sqrt(power / count) * gain * 255f));
    }

    void setRenderSettings(VisualizerQuality quality, int fps, float displayHz) {
        int edge = quality.bufferEdge(Build.VERSION.SDK_INT, fps);
        boolean changed = cadence.configure(fps, displayHz);
        if (edge == bufferEdge && !changed) return;
        updateFrameTiming();
        if (bufferEdge != edge) {
            bufferEdge = edge;
            resetBuffers();
        }
        nextFrameAt = 0;
        cancelAfterimageFrame();
        invalidate();
    }

    long renderedFrames() {
        return renderedFrames;
    }

    private void updateFrameTiming() {
        frameIntervalNanos = cadence.interval();
        feedbackStep = VisualizerQuality.STANDARD.fps * frameIntervalNanos / 1_000_000_000f;
        riseRetention = retention(0.44f);
        fallRetention = retention(0.81f);
        baselineRetention = retention(0.945f);
        pulseRetention = retention(0.86f);
        feedbackAlpha = Math.round(255f * retention(230f / 255f));
    }

    void setAlchemy(boolean alchemy) {
        if (this.alchemy == alchemy) return;
        this.alchemy = alchemy;
        cancelAfterimageFrame();
        cadence.reset();
        updateFrameTiming();
        nextFrameAt = 0;
        signal = 0;
        lastMotionAt = -1L;
        if (history != null) history.eraseColor(BACKGROUND);
        updateCapture();
        invalidate();
    }

    void setActive(boolean active) {
        if (this.active == active) return;
        this.active = active;
        cancelAfterimageFrame();
        if (active) {
            cadence.reset();
            updateFrameTiming();
        }
        signal = 0;
        nextFrameAt = 0;
        bass = mid = treble = baseline = pulse = angle = 0;
        lastMotionAt = -1L;
        if (history != null) history.eraseColor(BACKGROUND);
        if (frame != null) frame.eraseColor(BACKGROUND);
        updateCapture();
        invalidate();
    }

    private void updateCapture() {
        capturing = active && !alchemy;
        if (!active || !alchemy) stopAlchemyFrames();
    }

    private void stopAlchemyFrames() {
        if (alchemyFrames != null) {
            alchemyFrames.close();
            alchemyFrames = null;
        }
        alchemyFrame = null;
    }

    private void resetBuffers() {
        cancelAfterimageFrame();
        history = null;
        frame = null;
        historyCanvas = null;
        frameCanvas = null;
        stopAlchemyFrames();
        nextFrameAt = 0;
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        screen.set(0, 0, width, height);
        resetBuffers();
    }

    private void ensureBuffers() {
        if (history != null) return;
        int longest = Math.max(screen.width(), screen.height());
        int width = VisualizerQuality.bufferAxis(screen.width(), longest, bufferEdge, 1);
        int height = VisualizerQuality.bufferAxis(screen.height(), longest, bufferEdge, 1);
        history = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        frame = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        history.eraseColor(BACKGROUND);
        historyCanvas = new Canvas(history);
        frameCanvas = new Canvas(frame);
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!active || !isShown() || getWindowVisibility() != VISIBLE
                || getWidth() == 0 || getHeight() == 0) {
            canvas.drawColor(alchemy ? Color.BLACK : BACKGROUND);
            return;
        }
        if (alchemy) {
            drawAlchemyFrame(canvas);
            return;
        }

        long now = SystemClock.uptimeMillis();
        if (beginFrame()) {
            long started = System.nanoTime();
            updateLevels(now);
            if (bass + mid + treble > 0.022f || pulse > 0.02f) {
                if (lastMotionAt < 0L) cancelAfterimageFrame();
                lastMotionAt = now;
            }
            if (lastMotionAt >= 0L) {
                if (now - lastMotionAt < TRAIL_FADE_MS) {
                    ensureBuffers();
                    drawFeedback(now);
                } else {
                    lastMotionAt = -1L;
                    if (history != null) history.eraseColor(BACKGROUND);
                }
                renderedFrames++;
                recordFrameWork(System.nanoTime() - started, frameLateness);
            }
        }
        if (lastMotionAt >= 0L && history != null) {
            imagePaint.setAlpha(255);
            canvas.drawBitmap(history, null, screen, imagePaint);
        } else {
            canvas.drawColor(BACKGROUND);
        }
        scheduleFrame(lastMotionAt >= 0L);
    }

    private void drawAlchemyFrame(Canvas canvas) {
        if (alchemyFrames == null) {
            int longest = Math.max(screen.width(), screen.height());
            // Alchemy's original MMX gather works in groups of four pixels.
            int width = VisualizerQuality.bufferAxis(screen.width(), longest, bufferEdge, 4);
            int height = VisualizerQuality.bufferAxis(screen.height(), longest, bufferEdge, 4);
            alchemyFrames = new AlchemyFrames(width, height);
        }
        alchemyFrames.copyLatestFrame();
        if (alchemyFrame == null) {
            canvas.drawColor(Color.BLACK);
        } else {
            imagePaint.setAlpha(255);
            canvas.drawBitmap(alchemyFrame, null, screen, imagePaint);
        }
        alchemyFrames.request();
    }

    private final class AlchemyFrames {
        private final AlchemyAudio audio = new AlchemyAudio();
        private final HandlerThread thread = new HandlerThread("Alchemy", Process.THREAD_PRIORITY_DEFAULT);
        private final Handler main = new Handler(Looper.getMainLooper());
        private final Handler worker;
        private final int width;
        private final int height;
        private long due;
        private long started;
        private final Runnable render = this::render;
        private final Runnable present = this::present;
        private final Runnable retry = this::retry;
        private AlchemyRenderer renderer;
        private int[] rendered;

        // The UI receives the newest of the renderer's two alternating arrays.
        private int[] latestPixels;
        private long bitmapCopyNanos;
        private boolean pending;
        private boolean waitingForAudio;

        AlchemyFrames(int width, int height) {
            this.width = width;
            this.height = height;
            thread.start();
            worker = new Handler(thread.getLooper());
            startPcmCapture(audio.pcm);
            // Prepare the initial warp while the first PCM window is filling.
            worker.post(() -> renderer = new AlchemyRenderer(width, height,
                    (int) SystemClock.uptimeMillis()));
        }

        void request() {
            if (pending || waitingForAudio || !isShown() || getWindowVisibility() != VISIBLE) return;
            long now = System.nanoTime();
            // Start late work immediately. A missed deadline should not add another
            // frame of idle time or queue a burst of catch-up frames.
            due = nextFrameAt == 0 || now - nextFrameAt > 3_000_000L ? now : nextFrameAt;
            long delay = Math.max(0L, due - now);
            nextFrameAt = due + frameIntervalNanos;
            pending = true;
            worker.postDelayed(render, (delay + 500_000L) / 1_000_000L);
        }

        private void render() {
            started = System.nanoTime();
            long now = SystemClock.uptimeMillis();
            rendered = audio.read(now) ? renderer.render(audio) : null;
            main.post(present);
        }

        private void present() {
            if (alchemyFrames != this) return;
            pending = false;
            if (rendered == null) {
                waitingForAudio = true;
                nextFrameAt = 0;
                main.postDelayed(retry, 50L);
                return;
            }
            latestPixels = rendered;
            recordFrameWork(System.nanoTime() - started + bitmapCopyNanos,
                    Math.max(0L, started - due));
            invalidate();
            request();
        }

        void copyLatestFrame() {
            if (latestPixels == null) return;
            long copyStarted = System.nanoTime();
            if (alchemyFrame == null) {
                alchemyFrame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                if (Build.VERSION.SDK_INT >= 12) alchemyFrame.setHasAlpha(false);
            }
            // The worker writes only its other array until the next UI hand-off.
            alchemyFrame.setPixels(latestPixels, 0, width, 0, 0, width, height);
            latestPixels = null;
            bitmapCopyNanos = System.nanoTime() - copyStarted;
            renderedFrames++;
        }

        private void retry() {
            waitingForAudio = false;
            request();
        }

        void close() {
            stopPcmCapture(audio.pcm);
            main.removeCallbacks(retry);
            thread.quit();
        }
    }

    private void recordFrameWork(long work, long late) {
        if (cadence.record(work, late)) {
            updateFrameTiming();
            nextFrameAt = System.nanoTime() + frameIntervalNanos;
        }
    }

    private boolean beginFrame() {
        long now = System.nanoTime();
        if (nextFrameAt != 0 && now + 1_000_000L < nextFrameAt) return false;
        long due = nextFrameAt == 0 ? now : nextFrameAt;
        frameLateness = Math.max(0L, now - due);
        // Maintain phase after a late traversal and skip any slots that already passed.
        nextFrameAt = due + (1 + frameLateness / frameIntervalNanos) * frameIntervalNanos;
        return true;
    }

    private void scheduleFrame(boolean moving) {
        if (!moving) nextFrameAt = 0;
        if (afterimageScheduled) return;

        afterimageScheduled = true;
        long remaining = nextFrameAt - System.nanoTime();
        if (!moving) {
            postDelayed(drawAfterimage, 105L);
        } else if (Build.VERSION.SDK_INT < 16) {
            postDelayed(drawAfterimage, Math.max(1L, remaining / 1_000_000L));
        } else if (remaining <= cadence.refreshPeriod() + 1_000_000L) {
            postOnAnimation(drawAfterimage);
        } else {
            long delay = remaining - cadence.refreshPeriod() * 2 / 3;
            postDelayed(drawAfterimage, Math.max(1L, delay / 1_000_000L));
        }
    }

    private void cancelAfterimageFrame() {
        if (!afterimageScheduled) return;
        removeCallbacks(drawAfterimage);
        afterimageScheduled = false;
    }

    private void updateLevels(long now) {
        long sample = signal;
        boolean fresh = now - (sample >>> 24) < 200L;
        bass = smooth(bass, fresh ? ((sample >>> 16) & 255) / 255f : 0f);
        mid = smooth(mid, fresh ? ((sample >>> 8) & 255) / 255f : 0f);
        treble = smooth(treble, fresh ? (sample & 255) / 255f : 0f);
        baseline += (bass - baseline) * (1f - baselineRetention);
        pulse = Math.max(pulse * pulseRetention, Math.max(0f, (bass - baseline) * 2.7f));
        angle = (angle + (0.028f + mid * 0.09f + pulse * 0.07f) * feedbackStep) % 6.2831855f;
    }

    private float smooth(float current, float target) {
        return target + (current - target) * (target > current ? riseRetention : fallRetention);
    }

    private float retention(float amount) {
        return feedbackStep == 1f ? amount : (float) Math.pow(amount, feedbackStep);
    }

    private void drawFeedback(long now) {
        Canvas canvas = frameCanvas;
        canvas.drawColor(BACKGROUND);
        float width = frame.getWidth();
        float height = frame.getHeight();
        float cx = width * 0.5f;
        float cy = height * 0.5f;
        float radius = (float) Math.hypot(cx, cy);
        float driftX = (float) Math.sin(angle * 0.83f);
        float driftY = (float) Math.cos(angle * 1.13f);
        int saved = canvas.save();
        canvas.translate(driftX * radius * 0.024f * feedbackStep,
                driftY * radius * 0.019f * feedbackStep);
        canvas.rotate(driftX * (1.1f + mid * 2.1f) * feedbackStep, cx, cy);
        float zoom = 1f + (0.013f + pulse * 0.027f) * feedbackStep;
        canvas.scale(zoom, zoom, cx, cy);
        imagePaint.setAlpha(feedbackAlpha);
        canvas.drawBitmap(history, 0f, 0f, imagePaint);
        canvas.restoreToCount(saved);

        if (bass + mid + treble > 0.022f || pulse > 0.02f) {
            float halfSide = Math.min(cx, cy);
            float outerStrand = 0.78f + bass * 0.18f + pulse * 0.11f;
            float maxWobble = 1.20f + mid * 0.42f + treble * 0.28f;
            float strokeMargin = (3f + pulse * 8f) * 0.5f;
            float contourRadius = Math.max(0f, halfSide - strokeMargin) / (outerStrand * maxWobble);
            updatePalette(now);
            drawContours(canvas, cx, cy, Math.min(radius, contourRadius));
            drawSparks(canvas, cx, cy, Math.min(radius, Math.max(0f, halfSide - 2f)));
        }
        Bitmap previous = history;
        history = frame;
        frame = previous;
        frameCanvas = historyCanvas;
        historyCanvas = canvas;
    }

    private static final class ContourAngles {
        private static final int POINTS = 57;
        private static final double[] SIN = new double[POINTS];
        private static final double[] COS = new double[POINTS];
        private static final double[] SIN_3 = new double[POINTS];
        private static final double[] COS_3 = new double[POINTS];
        private static final double[] SIN_7 = new double[POINTS];
        private static final double[] COS_7 = new double[POINTS];

        static {
            for (int point = 0; point < POINTS; point++) {
                double spin = point * Math.PI / 28;
                SIN[point] = Math.sin(spin);
                COS[point] = Math.cos(spin);
                SIN_3[point] = Math.sin(3 * spin);
                COS_3[point] = Math.cos(3 * spin);
                SIN_7[point] = Math.sin(7 * spin);
                COS_7[point] = Math.cos(7 * spin);
            }
        }
    }

    private void drawContours(Canvas canvas, float cx, float cy, float radius) {
        ink.setStyle(Paint.Style.STROKE);
        for (int strand = 0; strand < 5; strand++) {
            double twist = angle + strand * 1.256637;
            float size = radius * (0.44f + strand * 0.085f + bass * 0.18f + pulse * 0.11f);
            trace.rewind();
            double sinTwist = Math.sin(twist);
            double cosTwist = Math.cos(twist);
            double sinDoubleTwist = Math.sin(twist * 2);
            double cosDoubleTwist = Math.cos(twist * 2);
            double sinVerticalTwist = Math.sin(twist * 0.8);
            double cosVerticalTwist = Math.cos(twist * 0.8);
            for (int point = 0; point < ContourAngles.POINTS; point++) {
                double sin = ContourAngles.SIN[point];
                double cos = ContourAngles.COS[point];
                float thirdHarmonic = (float) (ContourAngles.SIN_3[point] * cosTwist
                        + ContourAngles.COS_3[point] * sinTwist);
                float seventhHarmonic = (float) (ContourAngles.COS_7[point] * cosDoubleTwist
                        + ContourAngles.SIN_7[point] * sinDoubleTwist);
                float wobble = 1f + (0.20f + mid * 0.42f) * thirdHarmonic
                        + treble * 0.28f * seventhHarmonic;
                float x = cx + size * wobble * (float) (cos * cosTwist - sin * sinTwist);
                float y = cy + size * wobble * (float) (sin * cosVerticalTwist + cos * sinVerticalTwist);
                if (point == 0) trace.moveTo(x, y);
                else trace.lineTo(x, y);
            }
            trace.close();
            ink.setColor(framePalette[strand]);
            ink.setAlpha(28 + (int) (pulse * 42));
            ink.setStrokeWidth(3f + pulse * 8f);
            canvas.drawPath(trace, ink);
            ink.setAlpha(110 + (int) (mid * 85));
            ink.setStrokeWidth(0.7f + mid * 1.8f);
            canvas.drawPath(trace, ink);
        }
    }

    private void drawSparks(Canvas canvas, float cx, float cy, float radius) {
        ink.setStyle(Paint.Style.FILL);
        int count = 8 + (int) (treble * 22 + pulse * 12);
        for (int i = 0; i < count; i++) {
            double theta = angle * 1.8 + i * 2.39996;
            float distance = radius * (0.37f + 0.59f
                    * Math.abs((float) Math.sin(theta * 2.7 + angle * 3f)));
            float x = cx + distance * (float) Math.cos(theta);
            float y = cy + distance * (float) Math.sin(theta);
            ink.setColor(framePalette[i % framePalette.length]);
            ink.setAlpha(78 + (int) (treble * 140));
            canvas.drawCircle(x, y, 0.65f + treble * 1.4f, ink);
        }
    }

    private void updatePalette(long now) {
        int phase = (int) ((now / 4600L) % PALETTE.length);
        float blend = (now % 4600L) / 4600f;
        for (int i = 0; i < framePalette.length; i++) {
            int a = PALETTE[(phase + i) % PALETTE.length];
            int b = PALETTE[(phase + i + 1) % PALETTE.length];
            framePalette[i] = Color.rgb(
                    (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * blend),
                    (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * blend),
                    (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * blend));
        }
    }
}
