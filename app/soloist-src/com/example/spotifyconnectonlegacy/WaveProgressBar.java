package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.widget.ProgressBar;

/** A determinate progress bar with a wave inside the played portion. */
final class WaveProgressBar extends ProgressBar {
    private static final long FRAME_MS = 50;
    private static final long CYCLE_MS = 850;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wave = new Path();
    private final float density;
    private final int color;
    private long animationStartedAt;
    private long savedPhase;
    private boolean moving;

    WaveProgressBar(Context context, int color) {
        super(context, null, android.R.attr.progressBarStyleHorizontal);
        this.color = color;
        density = getResources().getDisplayMetrics().density;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    void setMoving(boolean moving) {
        if (this.moving == moving) return;
        long now = SystemClock.uptimeMillis();
        if (moving) animationStartedAt = now;
        else savedPhase = (savedPhase + now - animationStartedAt) % CYCLE_MS;
        this.moving = moving;
        invalidate();
    }

    @Override protected synchronized void onDraw(Canvas canvas) {
        float radius = density;
        float width = Math.max(0f, getWidth() - radius * 2);
        float center = getHeight() / 2f;
        float end = radius + width * getProgress() / Math.max(1, getMax());
        paint.setStrokeWidth(2f * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFF4B7059);
        if (end < radius + width) {
            canvas.drawLine(end, center, radius + width, center, paint);
        }
        if (end <= radius) return;

        long phaseMs = savedPhase;
        if (moving) phaseMs = (phaseMs + SystemClock.uptimeMillis() - animationStartedAt) % CYCLE_MS;
        double phase = 2 * Math.PI * phaseMs / CYCLE_MS;
        float wavelength = 20f * density;
        float step = 2f * density;
        wave.rewind();
        float playedWidth = end - radius;
        float flat = Math.min(3f * density, playedWidth / 4f);
        float taper = Math.min(14f * density, (playedWidth - 2f * flat) / 2f);
        wave.moveTo(radius, center);
        wave.lineTo(radius + flat, center);
        for (float x = radius + flat + step; x < end - flat; x += step) {
            float distanceFromEdge = Math.min(x - radius, end - x);
            float amount = Math.min(1f, (distanceFromEdge - flat) / taper);
            float amplitude = amount * amount * (3f - 2f * amount);
            wave.lineTo(x, waveY(x - radius, center, wavelength, phase, amplitude));
        }
        wave.lineTo(end - flat, center);
        wave.lineTo(end, center);
        paint.setColor(color);
        canvas.drawPath(wave, paint);
        if (moving && isShown() && getWindowVisibility() == VISIBLE) {
            postInvalidateDelayed(FRAME_MS);
        }
    }

    private float waveY(float x, float center, float wavelength, double phase, float amplitude) {
        return center + (float) Math.sin(2 * Math.PI * x / wavelength - phase)
                * 3f * density * amplitude;
    }
}
