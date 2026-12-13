package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** A small derived image and a dark color sampled from the current cover. */
final class DockCoverBackdrop extends View {
    private static final int SIZE = 40;
    private static final int RADIUS = 4;
    private static final int FALLBACK_COLOR = 0xFF282B33;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF destination = new RectF();
    private Bitmap source;
    private Bitmap blurred;
    private int coverColor = FALLBACK_COLOR;
    private boolean useBlur;

    DockCoverBackdrop(Context context) {
        super(context);
    }

    void show(Bitmap cover, boolean useBlur) {
        this.useBlur = useBlur;
        if (cover != source) {
            source = cover;
            blurred = null;
            coverColor = FALLBACK_COLOR;
            if (cover != null) updateFromCover(cover);
        }
        invalidate();
    }

    private void updateFromCover(Bitmap cover) {
        int side = Math.min(cover.getWidth(), cover.getHeight());
        int left = (cover.getWidth() - side) / 2;
        int top = (cover.getHeight() - side) / 2;
        Bitmap small = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas sampleCanvas = new Canvas(small);
        sampleCanvas.drawBitmap(cover, new Rect(left, top, left + side, top + side),
                new Rect(0, 0, SIZE, SIZE), paint);
        int[] pixels = new int[SIZE * SIZE];
        int[] scratch = new int[pixels.length];
        small.getPixels(pixels, 0, SIZE, 0, 0, SIZE, SIZE);
        coverColor = extractColor(pixels);
        blurPass(pixels, scratch, true);
        blurPass(scratch, pixels, false);
        small.setPixels(pixels, 0, SIZE, 0, 0, SIZE, SIZE);
        blurred = small;
    }

    private static int extractColor(int[] pixels) {
        int red = 0, green = 0, blue = 0, weights = 0;
        for (int pixel : pixels) {
            int r = Color.red(pixel);
            int g = Color.green(pixel);
            int b = Color.blue(pixel);
            int high = Math.max(r, Math.max(g, b));
            int low = Math.min(r, Math.min(g, b));
            if (Color.alpha(pixel) < 96 || high < 20) continue;
            int weight = 1 + (high - low) / 18;
            red += r * weight;
            green += g * weight;
            blue += b * weight;
            weights += weight;
        }
        if (weights == 0) return FALLBACK_COLOR;
        float r = red / (float) weights;
        float g = green / (float) weights;
        float b = blue / (float) weights;
        float max = Math.max(r, Math.max(g, b));
        float scale = 96f / max;
        return Color.rgb(Math.round(r * scale), Math.round(g * scale), Math.round(b * scale));
    }

    private static void blurPass(int[] input, int[] result, boolean horizontal) {
        int count = 2 * RADIUS + 1;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int red = 0, green = 0, blue = 0;
                for (int offset = -RADIUS; offset <= RADIUS; offset++) {
                    int sx = horizontal ? Math.max(0, Math.min(SIZE - 1, x + offset)) : x;
                    int sy = horizontal ? y : Math.max(0, Math.min(SIZE - 1, y + offset));
                    int pixel = input[sy * SIZE + sx];
                    red += Color.red(pixel);
                    green += Color.green(pixel);
                    blue += Color.blue(pixel);
                }
                result[y * SIZE + x] = Color.rgb(red / count, green / count, blue / count);
            }
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (!useBlur || blurred == null) {
            canvas.drawColor(coverColor);
            return;
        }
        float side = Math.max(getWidth(), getHeight());
        float left = (getWidth() - side) / 2f;
        float top = (getHeight() - side) / 2f;
        destination.set(left, top, left + side, top + side);
        canvas.drawBitmap(blurred, null, destination, paint);
        canvas.drawColor(0x66000000);
    }

    static final class Vignette extends View {
        private final Paint paint = new Paint();

        Vignette(Context context) {
            super(context);
        }

        @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            float radius = (float) Math.hypot(width, height) / 2f;
            if (radius == 0) return;
            paint.setShader(new RadialGradient(width / 2f, height / 2f, radius,
                    new int[]{Color.TRANSPARENT, 0x22000000, 0xD5000000},
                    new float[]{0f, 0.57f, 1f}, Shader.TileMode.CLAMP));
        }

        @Override protected void onDraw(Canvas canvas) {
            if (paint.getShader() != null) canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        }
    }
}
