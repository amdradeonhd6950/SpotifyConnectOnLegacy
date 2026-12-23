package com.example.spotifyconnectonlegacy;

import android.content.res.AssetManager;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import app.cash.quickjs.QuickJs;

/** Runs the bundled WMP 8 port directly on the visualizer thread. No browser or page lifecycle. */
final class Wmp8Engine {
    public interface Bridge {
        void start(int family, int preset, int width, int height, int fps, double refresh);
        String frame(String samples, double tick);
    }

    private final QuickJs runtime;
    private final Bridge bridge;
    private final long origin;
    private final char[] samples = new char[VisualizerPcm.WINDOW_SAMPLES * 4];
    final int[] pixels;

    Wmp8Engine(AssetManager assets, Wmp8Preset family, int choice, int width, int height,
               int fps, float refresh) throws IOException {
        pixels = new int[width * height];
        runtime = QuickJs.create();
        try {
            runtime.evaluate("var window = this;");
            load(assets, "compat.js");
            load(assets, "engine.js");
            load(assets, "dot-plane.js");
            load(assets, "dock.js");
            bridge = runtime.get("Wmp8Native", Bridge.class);
            bridge.start(family.ordinal(), family.rendererIndex(choice), width, height, fps, refresh);
            origin = SystemClock.uptimeMillis();
        } catch (IOException | RuntimeException | Error failure) {
            runtime.close();
            throw failure;
        }
    }

    private void load(AssetManager assets, String name) throws IOException {
        try (InputStream stream = assets.open("wmp8/" + name)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int count;
            while ((count = stream.read(chunk)) != -1) bytes.write(chunk, 0, count);
            runtime.evaluate(bytes.toString("UTF-8") + "\nvoid 0;", name);
        }
    }

    void render(byte[] pcm) {
        String input = "";
        if (pcm != null) {
            // Keep embedded zero bytes out of the JNI string. dock.js reads the low byte.
            for (int i = 0; i < samples.length; i++) samples[i] = (char) (256 + (pcm[i] & 255));
            input = new String(samples);
        }
        String rgb = bridge.frame(input, SystemClock.uptimeMillis() - origin);
        if (rgb.length() != pixels.length * 2) {
            throw new IllegalStateException("Unexpected WMP frame length " + rgb.length());
        }
        for (int i = 0; i < pixels.length; i++) {
            int high = rgb.charAt(i * 2) & 4095;
            int low = rgb.charAt(i * 2 + 1) & 4095;
            pixels[i] = 0xff000000 | high << 12 | low;
        }
    }

    void close() {
        runtime.close();
    }
}
