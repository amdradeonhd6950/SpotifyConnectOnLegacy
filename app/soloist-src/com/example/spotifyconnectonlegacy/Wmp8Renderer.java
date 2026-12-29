package com.example.spotifyconnectonlegacy;

import java.util.Arrays;

/**
 * Software rasterizer based on the bundled wmp-legacy-visualizers port (MIT).
 * Presets use the saved menu indices, independent of the engine.js version aliases.
 */
final class Wmp8Renderer {
    static final int BLACK = 0xff000000;
    static final double TAU = 2 * Math.PI;
    final int width, height;
    int[] pixels;
    final Wmp8Audio audio = new Wmp8Audio();
    private final Wmp8Preset family;
    private final int preset;
    private final Bars bars;
    private final int[] spikes;
    private final double[] spikeX, spikeY;
    private final Wmp8Feedback feedback;
    private final DotPlane plane;

    Wmp8Renderer(Wmp8Preset family, int preset, int width, int height) {
        this.family = family;
        this.preset = preset;
        this.width = width;
        this.height = height;
        pixels = new int[width * height];
        Arrays.fill(pixels, BLACK);
        bars = family == Wmp8Preset.BARS && preset != 3 ? new Bars() : null;
        if (family == Wmp8Preset.SPIKES) {
            spikes = new int[512];
            spikeX = new double[256];
            spikeY = new double[256];
            for (int i = 0; i < 256; i++) {
                double angle = Math.PI * i / 256;
                spikeX[i] = Math.cos(angle) * width / 256;
                spikeY[i] = Math.sin(angle) * height / 256;
            }
        } else {
            spikes = null;
            spikeX = spikeY = null;
        }
        plane = family == Wmp8Preset.DOT_PLANE || family == Wmp8Preset.BATTERY
                ? new DotPlane() : null;
        feedback = family == Wmp8Preset.AMBIENCE || family == Wmp8Preset.BATTERY
                || family == Wmp8Preset.PLENOPTIC ? new Wmp8Feedback(this, family, preset) : null;
    }

    void render(byte[] pcm) {
        if (feedback != null) {
            feedback.render(pcm);
            return;
        }
        audio.read(pcm, bars != null || plane != null);
        if (bars != null) {
            bars.draw();
            return;
        }
        Arrays.fill(pixels, BLACK);
        if (family == Wmp8Preset.SPIKES) {
            drawSpikes();
        } else if (family == Wmp8Preset.DOT_PLANE) {
            drawPlane(preset, 50, 0);
        } else {
            int amplitude = Math.min(width, height) / 2;
            int previous = height / 2 + (audio.left[0] + 128) * amplitude / 256 - amplitude / 2;
            for (int x = 1; x < width; x++) {
                int sample = audio.left[x * Wmp8Audio.BINS / width];
                int y = height / 2 + (sample + 128) * amplitude / 256 - amplitude / 2;
                line(x - 1, previous, x, y, 0xffa0ffa0);
                previous = y;
            }
        }
    }

    void dot(int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < width && y < height) pixels[y * width + x] = color;
    }

    void line(int x, int y, int endX, int endY, int color) {
        int dx = Math.abs(endX - x), dy = -Math.abs(endY - y);
        int stepX = x < endX ? 1 : -1, stepY = y < endY ? 1 : -1;
        int error = dx + dy;
        while (true) {
            dot(x, y, color);
            if (x == endX && y == endY) break;
            int twice = 2 * error;
            if (twice >= dy) {
                error += dy;
                x += stepX;
            }
            if (twice <= dx) {
                error += dx;
                y += stepY;
            }
        }
    }

    static int mix(int a, int b, int weight) {
        int rb = (a & 0xff00ff) * (256 - weight) + (b & 0xff00ff) * weight;
        int g = (a & 0xff00) * (256 - weight) + (b & 0xff00) * weight;
        return BLACK | (rb >>> 8 & 0xff00ff) | (g >>> 8 & 0xff00);
    }

    private final class Bars {
        final int step = preset == 0 ? Math.max(3, (width + 49) / 50) : 1;
        final int count = (width + step - 1) / step;
        final double[] edges = new double[count + 1];
        final int[] levels = new int[count];
        final int[] peaks = new int[count];
        final int[] ages = new int[count];
        final float[] power = new float[256];

        Bars() {
            for (int i = 0; i <= count; i++) {
                edges[i] = (Math.pow(1102.5, (double) i / count) - 1) * 20 / 21.513671875;
            }
            for (int i = 1; i < power.length; i++) power[i] = (float) Math.pow(10, i * 8.0 / 255);
        }

        void draw() {
            if (preset == 0) Arrays.fill(pixels, BLACK);
            else fadeTrails();
            int body = preset == 0 ? 0xff00b020 : preset == 1 ? 0xff0000ff : 0xffffa500;
            int cap = preset == 0 ? 0xff2020ff : preset == 1 ? 0xffffffff : 0xffff0000;
            for (int i = 0; i < count; i++) {
                // Integrate fractional FFT bins in linear power before converting back to dB.
                double from = edges[i], to = edges[i + 1], sum = 0;
                for (int bin = (int) from; bin < to && bin < Wmp8Audio.BINS; bin++) {
                    double portion = Math.min(to, bin + 1) - Math.max(from, bin);
                    sum += power[audio.spectrum[bin]] * portion;
                }
                int target = AlchemyAudio.spectrumLevel(sum) * (height - 2) / 255;
                levels[i] = Math.max(target, levels[i] - 4);
                if (levels[i] >= peaks[i]) {
                    peaks[i] = levels[i];
                    ages[i] = 0;
                } else if (++ages[i] > (preset == 0 ? 4 : 0)) {
                    peaks[i] = Math.max(levels[i], peaks[i] - 1 - ages[i] / 5);
                }
                int end = Math.min(width, i * step + (step == 1 ? 1 : step - 1));
                for (int x = i * step; x < end; x++) {
                    for (int y = height - levels[i]; y < height; y++) pixels[y * width + x] = body;
                    if (peaks[i] > 0) pixels[(height - peaks[i] - 1) * width + x] = cap;
                }
            }
        }

        private void fadeTrails() {
            // Ocean Mist decays in place. Fire Storm drops the previous image one row.
            int offset = preset == 2 ? width : 0;
            int decay = preset == 2 ? 15 : 20;
            for (int i = pixels.length - 1; i >= offset; i--) {
                int color = pixels[i - offset];
                int r = Math.max(0, (color >> 16 & 255) - decay);
                int g = Math.max(0, (color >> 8 & 255) - decay);
                int b = Math.max(0, (color & 255) - decay);
                pixels[i] = BLACK | r << 16 | g << 8 | b;
            }
            Arrays.fill(pixels, 0, offset, BLACK);
        }
    }

    private void drawSpikes() {
        for (int i = 0; i < 256; i++) {
            double dx = spikeX[i], dy = spikeY[i];
            for (int ch = 0; ch < 2; ch++) {
                int sample = ch == 0 ? audio.left[i] : audio.right[i];
                int k = i + ch * 256;
                int radius = Math.max(64 + (sample >> 1), spikes[k] - (preset == 0 ? 3 : 2));
                spikes[k] = radius;
                int x = width / 2 + (int) (dx * radius);
                int y = height / 2 + (int) (dy * radius) * (ch == 0 ? -1 : 1);
                int intensity = Math.max(0, Math.min(255, radius * 4 - 179));
                if (preset == 0) line(width / 2, height / 2, x, y, BLACK | intensity << 16);
                else dot(x, y, 0xff00ff00 | intensity * 0x010001);
            }
        }
    }

    void drawPlane(int rotation, int side, int tint) {
        plane.draw(rotation, side, tint);
    }

    private final class DotPlane {
        final float[] history = new float[50 * 50];
        final int[] palette = new int[41];
        int row;
        double angle;

        DotPlane() {
            if (preset == 1) {
                ramp(0, 7, 0x8000f0, 0xa000a0);
                ramp(8, 24, 0xa000a0, 0x00a0a0);
                ramp(25, 40, 0x00a0a0, 0xffffff);
            } else {
                ramp(0, 7, 0xff0000, 0xff00ff);
                ramp(8, 17, 0xff00ff, 0x7070ff);
                ramp(18, 29, 0x7070ff, 0x0070ff);
                ramp(30, 40, 0x0070ff, 0x00ffff);
            }
        }

        void ramp(int start, int end, int from, int to) {
            for (int i = start; i <= end; i++) palette[i] = mix(from, to, (i - start) * 256 / (end - start));
        }

        void draw(int rotation, int side, int tint) {
            row = (row + 1) % side;
            int bin = 1;
            for (int col = 0; col < side; col++) {
                int v = audio.spectrum[bin] >> 2;
                history[row * 50 + col] = .015f * v * v;
                bin = Math.max(bin + 1, (int) (bin * 1.096f));
            }
            angle += .019;
            double yaw = .893 + ((rotation & 1) != 0 ? angle : 0);
            double pitch = .607 + ((rotation & 2) != 0 ? Math.sin(angle) * .48 : 0);
            float cos = (float) Math.cos(yaw), sin = (float) Math.sin(yaw);
            float tilt = (float) Math.sin(pitch), lift = (float) Math.cos(pitch);
            float roll = (rotation & 4) == 0 ? 0 : (float) Math.sin(angle) * .45f;
            for (int age = 0; age < side; age++) {
                int base = (row - age + side) % side * 50;
                float z = age - side * .5f;
                for (int col = 0; col < side; col++) {
                    float x = col - side * .5f;
                    float y = Math.max(0, history[base + col] - .005f * age * age);
                    float depth = x * sin + z * cos;
                    float scale = 1f / (side * 1.55f - depth * .55f);
                    float u = (x * cos - z * sin) * scale;
                    float v = (depth * tilt - y * lift) * scale;
                    int sx = (int) ((.5f + u - roll * v) * width);
                    int sy = (int) ((.62f + v + roll * u) * height);
                    int color = palette[Math.min(40, (int) y)];
                    dot(sx, sy, tint == 0 ? color : mix(color, tint, 135));
                }
            }
        }
    }
}
