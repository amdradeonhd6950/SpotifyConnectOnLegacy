package com.example.spotifyconnectonlegacy;

import java.util.Arrays;
import java.util.Random;

import static com.example.spotifyconnectonlegacy.Wmp8Renderer.BLACK;
import static com.example.spotifyconnectonlegacy.Wmp8Renderer.TAU;
import static com.example.spotifyconnectonlegacy.Wmp8Renderer.mix;

/** Feedback effects adapted from the Ambience, Battery and Plenoptic modules in engine.js. */
final class Wmp8Feedback {
    private enum Warp { RING, TILE, STRETCH, STAR, RIPPLE, TWIRL, LINEAR, SWIRL }

    private static final class Battery {
        final Warp warp;
        final float a, b, c;
        final int[] colors;

        Battery(Warp warp, float a, float b, float c, int... colors) {
            this.warp = warp;
            this.a = a;
            this.b = b;
            this.c = c;
            this.colors = colors;
        }
    }

    // The first three shift parameters and base palette of each WMP 8 Battery preset.
    private static final Battery[] BATTERY = {
            new Battery(Warp.RING, -0.03755f, 0.76291f, 0f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // brightsphere
            new Battery(Warp.TILE, 0.03377f, 0f, 0f,
                    0xff121403, 0xffefddaf, 0xffedfae9), // dance of the freaky circles
            new Battery(Warp.STRETCH, 0.04352f, 0.15441f, 0f,
                    0xff1f041b, 0xffe4f7e8), // cominatcha
            new Battery(Warp.STAR, 0.02829f, 0.1403f, 32f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // cottonstar
            new Battery(Warp.STAR, -0.03733f, 0.22952f, 26f,
                    0xff0b150c, 0xff420438, 0xff27a288, 0xff6abb91, 0xfff2f6f8), // dandelionaid
            new Battery(Warp.RIPPLE, 7.52318f, 0.00704f, 0.02189f,
                    0xff090009, 0xff0262fa, 0xffafe0c3, 0xffe6eaeb, 0xffeffae1), // drinkdeep
            new Battery(Warp.STAR, -0.02709f, 0.04159f, 22f,
                    0xff141f01, 0xffe5f1e7), // eletriarnation
            new Battery(Warp.RIPPLE, 7.69204f, 0.1305f, 0.00056f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // event horizon
            new Battery(Warp.RIPPLE, 0.94372f, 0.06017f, 0.00663f,
                    0xffe7e3e9, 0xff278268, 0xff031915), // hizodge
            new Battery(Warp.TILE, 0.101f, 0f, 0f,
                    0xff110600, 0xff2deb44, 0xff36f054, 0xff1be9e8, 0xfff3f0f8), // gemstonematrix
            new Battery(Warp.RIPPLE, 3.65889f, 0.00247f, 0.01726f,
                    0xffe3ebfb, 0xffc76c2e, 0xff1c081c), // sepiaswirl
            new Battery(Warp.RING, 0.0281f, 0.38617f, 0f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // illuminator
            new Battery(Warp.RIPPLE, 0.94372f, 0.06017f, 0.00663f,
                    0xff161103, 0xff15fc07, 0xff4b44a2, 0xffc2cf4c, 0xfff0e7f0), // i see the truth
            new Battery(Warp.RING, -0.04979f, 0.20982f, 0f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // kaleidovision
            new Battery(Warp.STAR, -0.03905f, 0.16934f, 2f,
                    0xff1a1d00, 0xff2707a5, 0xff488428, 0xffd87a15, 0xffef0c9d, 0xff6c9bc3, 0xff5e90e1, 0xffd2e14e, 0xffd4d487, 0xfffae2e9), // chemicalnova
            new Battery(Warp.STAR, 0.01045f, 0.01369f, 30f,
                    0xff11140b, 0xffe2f8fd), // lotus
            new Battery(Warp.RIPPLE, 5.93463f, 0.10695f, 0.02585f,
                    0xff161103, 0xff15fc07, 0xff4b44a2, 0xffc2cf4c, 0xfff0e7f0), // green is not your enemy
            new Battery(Warp.TWIRL, 11f, 0.02278f, 8f,
                    0xff000007, 0xff0f0000, 0xff3bacaa, 0xffe5a5fb, 0xffe4fae5), // relatively calm
            new Battery(Warp.LINEAR, -1f, -3f, 0f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // sleepyspray
            new Battery(Warp.SWIRL, -0.044f, 5f, -5f,
                    0xff0d001e, 0xffebeee1), // smoke or water?
            new Battery(Warp.RIPPLE, 5.93463f, 0.10695f, 0.02585f,
                    0xff161103, 0xff15fc07, 0xff4b44a2, 0xffc2cf4c, 0xfff0e7f0), // spider's last moment...
            new Battery(Warp.STRETCH, -0.03709f, 0.14216f, 0f,
                    0xff6a7968, 0xffa13a5d, 0xffa8b5a4, 0xff869597), // strawberryaid
            new Battery(Warp.RIPPLE, -0.34806f, 0.1308f, 0.02157f,
                    0xff5d5894, 0xff838242, 0xff555a41, 0xff635980, 0xffbc7738, 0xff6a4646, 0xff769e81, 0xff4036bb, 0xff588267, 0xff636166), // the world
            new Battery(Warp.SWIRL, 0.02516f, 0f, -10f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // my tornado is resting
            new Battery(Warp.SWIRL, -0.04804f, 3f, -4f,
                    0xff164da3, 0xff46f2cc, 0xffffbec9), // back to the groove
    };
    private static final int[] HUES = {
            0xffff3040, 0xffffcc24, 0xff31fc82, 0xff24dfff, 0xff5472ff, 0xffff44ee
    };

    private final Wmp8Renderer raster;
    private final Wmp8Audio audio;
    private final int w, h;
    private final Wmp8Preset family;
    private final int choice;
    private final int[] source;
    private int[] previous;
    private final Random random = new Random();
    private final Particles particles;
    private int scene;
    private int frame;
    private double phase;
    private int color, highlight;

    Wmp8Feedback(Wmp8Renderer raster, Wmp8Preset family, int choice) {
        this.raster = raster;
        this.audio = raster.audio;
        this.family = family;
        this.choice = choice;
        w = raster.width;
        h = raster.height;
        source = new int[w * h];
        previous = new int[w * h];
        particles = family == Wmp8Preset.PLENOPTIC ? new Particles() : null;
    }

    void render(byte[] pcm) {
        int duration = family == Wmp8Preset.PLENOPTIC ? 45 : 180;
        if (frame == 0 || choice == 0 && frame >= duration) {
            int count = family.names.length - 1;
            if (choice != 0) scene = choice;
            else if (scene == 0) scene = 1 + random.nextInt(count);
            else scene = 1 + (scene + random.nextInt(count - 1)) % count;
            frame = 0;
            buildMap();
            if (particles != null) particles.reset();
        }
        audio.read(pcm, family == Wmp8Preset.BATTERY
                || (family == Wmp8Preset.PLENOPTIC && scene == 3));
        frame++;
        phase += .024 + .083 * audio.energy;
        int[] palette = family == Wmp8Preset.BATTERY ? BATTERY[scene - 1].colors : HUES;
        double position = phase * .38;
        int index = (int) position % palette.length;
        color = mix(palette[index], palette[(index + 1) % palette.length],
                (int) ((position - Math.floor(position)) * 256));
        highlight = mix(color, 0xffffffff, 95 + (int) (110 * audio.energy));
        feedback();
        switch (family) {
            case AMBIENCE: ambience(); break;
            case BATTERY: battery(); break;
            case PLENOPTIC: plenoptic(); break;
            default: throw new AssertionError(family);
        }
    }

    // Precompute the inverse map for this size. The frame loop uses only integer pixel indices.
    private void buildMap() {
        for (int y = 0; y < h; y++) {
            double v = (y + .5) * 2 / h - 1;
            for (int x = 0; x < w; x++) {
                double u = (x + .5) * 2 / w - 1;
                int index = y * w + x;
                if (family == Wmp8Preset.BATTERY) {
                    source[index] = batterySource(u, v, BATTERY[scene - 1]);
                } else if (family == Wmp8Preset.AMBIENCE) {
                    source[index] = ambienceSource(u, v);
                } else {
                    source[index] = sample(u * .99, v * .99 + (scene == 4 ? .024 : 0));
                }
            }
        }
    }

    private int sample(double x, double y) {
        int col = Math.max(1, Math.min(w - 2, (int) ((x + 1) * w * .5)));
        int row = Math.max(1, Math.min(h - 2, (int) ((y + 1) * h * .5)));
        return row * w + col;
    }

    private int rotate(double x, double y, double angle, double scale) {
        double c = Math.cos(angle) * scale, s = Math.sin(angle) * scale;
        return sample(x * c - y * s, y * c + x * s);
    }

    private int batterySource(double x, double y, Battery p) {
        double r = Math.sqrt(x * x + y * y);
        switch (p.warp) {
            case RING: return rotate(x, y, p.a * 2 * Math.cos(r * 6 * p.b), .973);
            case TILE:
                return sample(x + p.a * Math.sin(y * 8), y - p.a * Math.sin(x * 8));
            case STRETCH: return rotate(x, y, p.a, 1 - p.b * Math.cos(r * 7));
            case STAR:
                double burst = Math.sin(Math.atan2(y, x) * p.c);
                return rotate(x, y, p.a, .98 + burst * p.b);
            case RIPPLE:
                double ripple = Math.sin(p.a * r * 3);
                return rotate(x, y, p.c + p.b * ripple, .97 + p.b * .5 * ripple);
            case TWIRL: return rotate(x, y, p.b * Math.sin(r * p.a) * p.c, .976);
            case LINEAR: return sample(x - 2 * p.a / w, y - 2 * p.b / h);
            case SWIRL: return rotate(x - p.b / w, y - p.c / h, p.a, .969);
            default: throw new AssertionError(p.warp);
        }
    }

    private int ambienceSource(double x, double y) {
        double r = x * x + y * y;
        switch (scene) {
            case 1: return rotate(x, y, .06 * (1 - r), .974);
            case 2: return sample(x * (.91 + .1 * r), y * (.91 + .1 * r));
            case 3: return rotate(x, y, .045 * Math.sin(y * 7), .955);
            case 4: return sample(x * 1.02, y * .952);
            case 5: return sample(x + .03 * Math.sin(y * 16), y * .968);
            case 6: return rotate(x, y, .02, .904 + r * .07);
            case 7: return rotate(x, y, .075, 1.015);
            case 8: return rotate(x, y, -.06, .945);
            case 9: return sample(x * .972, y - .05);
            case 10: return rotate(x, y, .11 * Math.cos(4 * r), .96);
            case 11: return sample(x, y);
            case 12: return rotate(x, y, .094, 1.05);
            case 13: return sample(x + .045 * Math.cos(9 * y), y + .045 * Math.sin(9 * x));
            default: throw new AssertionError(scene);
        }
    }

    // Both inputs are opaque. Mask the low bits to keep RGB channels independent.
    private static int average(int a, int b) {
        return (a & b) + (((a ^ b) & 0xfefefe) >>> 1);
    }

    private void feedback() {
        int[] pixels = raster.pixels;
        raster.pixels = previous;
        previous = pixels;
        pixels = raster.pixels;
        for (int i = 0; i < pixels.length; i++) {
            int p = source[i];
            int horizontal = average(previous[p - 1], previous[p + 1]);
            int vertical = average(previous[p - w], previous[p + w]);
            int blur = average(horizontal, vertical);
            pixels[i] = mix(mix(previous[p], blur, 158), BLACK, 10);
        }
    }

    private void battery() {
        switch (scene) {
            case 1: // brightsphere
                raster.drawPlane(0, 37, color);
                break;
            case 2: // dance of the freaky circles
                edges(4, color);
                circle(.5f, .5f, 0.322f, audio.left, highlight);
                break;
            case 3: // cominatcha
                scribble(80, 227, 11, color);
                break;
            case 4: // cottonstar
                edges(0, color);
                raster.drawPlane(3, 31, color);
                break;
            case 5: // dandelionaid
                scribble(30, 75, 16, color);
                radar(16, false, color);
                break;
            case 6: // drinkdeep
                edges(3, color);
                scribble(39, 134, 11, color);
                break;
            case 7: // eletriarnation
                scribble(101, 222, 19, color);
                radar(8, true, color);
                break;
            case 8: // event horizon
                edges(3, color);
                raster.drawPlane(2, 24, color);
                break;
            case 9: // hizodge
                edges(1, color);
                radar(8, false, color);
                break;
            case 10: // gemstonematrix
                radar(32, false, color);
                break;
            case 11: // sepiaswirl
                edges(0, color);
                circle(.5f, .5f, 0.295f, audio.left, highlight);
                break;
            case 12: // illuminator
                edges(4, color);
                circle(.5f, .5f, 0.146f, audio.left, highlight);
                break;
            case 13: // i see the truth
                scribble(70, 200, 18, color);
                break;
            case 14: // kaleidovision
                raster.drawPlane(5, 33, color);
                circle(.5f, .5f, 0.227f, audio.left, highlight);
                break;
            case 15: // chemicalnova
                edges(0, color);
                circle(.5f, .5f, 0.219f, audio.left, highlight);
                radar(14, false, color);
                break;
            case 16: // lotus
                edges(4, color);
                raster.drawPlane(6, 30, color);
                break;
            case 17: // green is not your enemy
                edges(2, color);
                scribble(37, 166, 19, color);
                break;
            case 18: // relatively calm
                edges(3, color);
                radar(4, false, color);
                raster.drawPlane(0, 45, color);
                break;
            case 19: // sleepyspray
                raster.drawPlane(0, 45, color);
                break;
            case 20: // smoke or water?
                radar(32, false, color);
                break;
            case 21: // spider's last moment...
                radar(32, true, color);
                break;
            case 22: // strawberryaid
                edges(1, color);
                circle(.5f, .5f, 0.292f, audio.left, highlight);
                radar(8, false, color);
                break;
            case 23: // the world
                edges(3, color);
                circle(.5f, .5f, 0.261f, audio.left, highlight);
                raster.drawPlane(1, 46, color);
                break;
            case 24: // my tornado is resting
                circle(.5f, .5f, 0.245f, audio.left, highlight);
                break;
            case 25: // back to the groove
                radar(9, false, color);
                raster.drawPlane(0, 38, color);
                break;
            default: throw new AssertionError(scene);
        }
    }

    private void edges(int mode, int ink) {
        for (int x = 0; x < w; x++) {
            int i = x * 1024 / w;
            int intensity;
            switch (mode) {
                case 0: intensity = i / 4; break;
                case 1: intensity = (int) (128 + 127 * Math.cos(phase + i * .015)); break;
                case 2: intensity = 128 + audio.left[i]; break;
                case 3: intensity = audio.spectrum[i / 4]; break;
                default: intensity = (x + frame) % 16 < 6 ? 255 : 64;
            }
            int edge = mix(BLACK, ink, intensity);
            int depth = 1 + intensity * h / 4096;
            raster.line(x, 0, x, depth, edge);
            raster.line(w - x - 1, h - 1, w - x - 1, h - 1 - depth, edge);
        }
    }

    private void radar(int spokes, boolean mirror, int ink) {
        for (int i = 0; i < spokes; i++) {
            double angle = phase + TAU * i / spokes;
            double length = .11 + audio.spectrum[1 + i * 64 / spokes] * .00165;
            int dx = (int) (w * length * Math.cos(angle));
            int dy = (int) (h * length * Math.sin(angle));
            raster.line(w / 2 + dx / 4, h / 2 + dy / 4, w / 2 + dx, h / 2 + dy, ink);
            if (mirror) raster.line(w / 2 - dx / 4, h / 2 + dy / 4, w / 2 - dx, h / 2 + dy, highlight);
        }
    }

    private void scribble(int spread, int speed, int turns, int ink) {
        int lastX = w / 2, lastY = h / 2;
        for (int i = 0; i < 192; i++) {
            double t = TAU * i / 192;
            double length = .1 + spread * .002 + audio.left[i * 5] * .0014;
            int x = (int) (w * (.5 + length * Math.sin(t * turns + phase)));
            int y = (int) (h * (.5 + length * Math.cos(t * 3 - phase * speed / 100)));
            if (i > 0) raster.line(lastX, lastY, x, y, ink);
            lastX = x;
            lastY = y;
        }
    }

    private void circle(float cx, float cy, float radius, int[] samples, int ink) {
        int lastX = 0, lastY = 0;
        for (int i = 0; i <= 256; i++) {
            double angle = TAU * i / 256 + phase;
            double length = radius * (1 + samples[i * 4 & 1023] / 170.0);
            int x = (int) (w * (cx + length * Math.cos(angle)));
            int y = (int) (h * (cy + length * Math.sin(angle)));
            if (i > 0) raster.line(lastX, lastY, x, y, ink);
            lastX = x;
            lastY = y;
        }
    }

    private void scope(double cx, double cy, double angle, double gain, int[] samples, int ink) {
        double cos = Math.cos(angle), sin = Math.sin(angle);
        int lastX = 0, lastY = 0;
        int steps = Math.max(w, h);
        for (int i = 0; i < steps; i++) {
            double along = (double) i / (steps - 1) - .5;
            double across = samples[i * 1024 / steps] * gain / 128;
            int x = (int) (w * (cx + along * cos - across * sin));
            int y = (int) (h * (cy + along * sin + across * cos));
            if (i > 0) raster.line(lastX, lastY, x, y, ink);
            lastX = x;
            lastY = y;
        }
    }

    private void ambience() {
        int[] left = audio.left, right = audio.right;
        switch (scene) {
            case 1: // Swirl
                circle(.5f, .5f, .32f, left, color);
                scope(.5, .25, 0, .12, left, highlight);
                scope(.5, .75, 0, .12, right, highlight);
                break;
            case 2: // Warp
                for (int i = 0; i < 3; i++) {
                    circle(.5f, .5f, .14f + .24f * audio.energy + i * .019f, left, highlight);
                }
                break;
            case 3: // Anon
                circle(.5f, .5f, .22f, right, color);
                scope(.5, .5, 0, .26, left, highlight);
                break;
            case 4: // Falloff
                edges(0, color);
                scope(.5, .5, 0, .5, left, highlight);
                break;
            case 5: // Water
                scope(.5, .5, 0, .12, left, color);
                circle(.5f, .5f, .45f, right, highlight);
                break;
            case 6: // Bubble
                circle(.5f, .5f, .19f, left, highlight);
                circle(.5f, .5f, .06f, right, color);
                break;
            case 7: // Dizzy
                scope(.5, .25, 0, .44, left, color);
                scope(.5, .75, 0, .44, right, highlight);
                circle(.5f, .5f, .12f, left, color);
                break;
            case 8: // Windmill
                scope(.5, .375, phase, .25, left, highlight);
                scope(.5, .625, phase, .25, right, color);
                break;
            case 9: // Niagara
                double edge = .12 + .09 * Math.cos(phase);
                scope(edge, .5, Math.PI / 2, .17, left, color);
                scope(1 - edge, .5, Math.PI / 2, .17, right, highlight);
                break;
            case 10: // Blender
                for (int i = -1; i <= 1; i++) scope(.5, .5 + i * .012, 0, .25, left, color);
                break;
            case 11: // X Marks the Spot
                scope(.5, .5, phase, .22, left, color);
                scope(.5, .5, phase + Math.PI / 2, .22, right, highlight);
                break;
            case 12: // Down the Drain
                double dx = .27 * Math.cos(phase), dy = .27 * Math.sin(phase);
                scope(.5 - dx, .5 - dy, phase, .14, left, color);
                scope(.5 + dx, .5 + dy, phase, .14, right, highlight);
                break;
            case 13: // Thingus
                scribble(75, 120, 4, highlight);
                break;
            default: throw new AssertionError(scene);
        }
        if (scene == 8 || scene == 11 || scene == 13) {
            for (int i = 0; i < w * h / 360; i++) raster.dot(random.nextInt(w), random.nextInt(h), color);
        }
    }

    private void plenoptic() {
        switch (scene) {
            case 1: // Smokey Circles
                circle(.35f, .5f, .25f, audio.left, mix(0xff2040ff, 0xffffff00, frame % 256));
                circle(.65f, .5f, .25f, audio.right, mix(0xff20ff50, 0xffff9020, frame % 256));
                break;
            case 2: // Smokey Lines
                scope(.5, .25, 0, .44, audio.left, 0xffff3010);
                scope(.5, .75, 0, .44, audio.right, 0xff2048ff);
                break;
            case 3: // Vox
                for (int x = 0; x < w; x++) {
                    int bin = x * x * 1023 / (w * w);
                    int level = audio.spectrum[bin] * h / 510;
                    raster.line(x, h / 2, x, h / 2 - level, 0xffffa000);
                    raster.line(x, h / 2, x, h / 2 + level, 0xffffff00);
                }
                break;
            default: particles.draw();
        }
    }

    private final class Particles {
        static final int COUNT = 512;
        final float[] x = new float[COUNT], y = new float[COUNT];
        final float[] vx = new float[COUNT], vy = new float[COUNT];
        final int[] life = new int[COUNT];
        int next;

        void reset() {
            Arrays.fill(life, 0);
        }

        void draw() {
            int emit = scene == 6 ? 4 : 6 + (int) (14 * audio.energy);
            for (int i = 0; i < emit; i++) {
                int k = next++ & (COUNT - 1);
                float speed = .008f + .028f * audio.energy;
                life[k] = 36;
                if (scene == 4) { // Flame
                    x[k] = .5f + .4f * (random.nextFloat() - .5f);
                    y[k] = .95f;
                    vx[k] = (.5f - x[k]) * .05f;
                    vy[k] = -.01f - random.nextFloat() * speed;
                } else if (scene == 5) { // Fountain
                    x[k] = .5f;
                    y[k] = .87f;
                    vx[k] = (random.nextFloat() - .5f) * speed * 1.8f;
                    vy[k] = -.024f - speed * random.nextFloat();
                } else { // Spyro
                    double angle = phase * 5 + i * TAU / emit;
                    x[k] = y[k] = .5f;
                    vx[k] = (float) Math.cos(angle) * speed;
                    vy[k] = (float) Math.sin(angle) * speed;
                }
            }
            for (int i = 0; i < COUNT; i++) {
                if (life[i] == 0) continue;
                int oldX = (int) (x[i] * w), oldY = (int) (y[i] * h);
                x[i] += vx[i];
                y[i] += vy[i];
                if (scene == 5) vy[i] += .0025f;
                if (scene == 4) vx[i] += (random.nextFloat() - .5f) * .004f;
                int ink = scene == 4 ? mix(0xffff2000, 0xffffff40, life[i] * 7)
                        : mix(0xff1430ff, highlight, life[i] * 7);
                raster.line(oldX, oldY, (int) (x[i] * w), (int) (y[i] * h), ink);
                life[i]--;
            }
        }
    }
}
