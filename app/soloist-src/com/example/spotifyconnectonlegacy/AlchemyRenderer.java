package com.example.spotifyconnectonlegacy;

import java.util.Arrays;

/** The WMP 9 Alchemy draw passes, adapted from wmp-legacy-visualizers. */
final class AlchemyRenderer {
    private static final double TAU = 2 * Math.PI;
    private static final int OPAQUE = 0xff000000;
    private static final int RED_BLUE = 0x00ff00ff;
    private static final int GREEN = 0x0000ff00;
    private static final int MAX_CHORD_STEPS = 521;

    private final int width;
    private final int height;
    private final RandomSequence random;
    private final AlchemyShift shift;
    private final DrawingEffect[] effects;
    private final DrawSlot firstSlot = new DrawSlot(2);
    private final DrawSlot secondSlot = new DrawSlot(3);
    private final Pen pen = new Pen();
    private final double[] bassHistory = new double[30];
    private int bassIndex;
    private int framesSinceBeat;
    private boolean beat;
    private int[] pixels;

    AlchemyRenderer(int width, int height, int seed) {
        this.width = width;
        this.height = height;
        random = new RandomSequence(seed);
        shift = new AlchemyShift(width, height, random);
        effects = new DrawingEffect[] {new WonderWave(), new SuperStar(), new AtomBalls()};
    }

    int[] render(AlchemyAudio audio) {
        bassHistory[bassIndex] = audio.bass;
        bassIndex = (bassIndex + 1) % bassHistory.length;
        double sum = 0;
        for (double level : bassHistory) sum += level;
        framesSinceBeat++;
        beat = framesSinceBeat > 9 && audio.bass > 1.1 * sum / bassHistory.length;
        if (beat) framesSinceBeat = 0;

        pixels = shift.step();
        firstSlot.render(audio);
        secondSlot.render(audio);
        return pixels;
    }

    static final class RandomSequence {
        private int state;

        RandomSequence(int seed) {
            state = seed;
        }

        private int next15() {
            state = state * 214013 + 2531011;
            return (state >>> 16) & 0x7fff;
        }

        int next(int limit) {
            return next15() % limit;
        }

        double between(double low, double high) {
            return low + (high - low) * (next15() / 32767.0);
        }

        int color() {
            return OPAQUE | (next(256) << 16) | (next(256) << 8) | next(256);
        }
    }

    private final class DrawSlot {
        private final DrawingEffect[] active;
        private int count;
        private int framesLeft;

        DrawSlot(int maxEffects) {
            active = new DrawingEffect[maxEffects];
        }

        void render(AlchemyAudio audio) {
            if (--framesLeft <= 0) reroll();
            for (int i = 0; i < count; i++) active[i].render(audio);
        }

        private void reroll() {
            for (int i = 0; i < count; i++) active[i].chosen = false;
            count = 0;
            int wanted = 1 + Math.min(random.next(active.length), random.next(active.length));
            framesLeft = 50 + random.next(301);
            for (int attempt = 99; attempt >= 0 && count < wanted; attempt--) {
                int index = attempt >= effects.length ? random.next(effects.length) : attempt;
                DrawingEffect effect = effects[index];
                if (effect.chosen || random.between(0, 1) > effect.weight) continue;
                effect.chosen = true;
                effect.randomize();
                active[count++] = effect;
            }
        }
    }

    private final class ColorRamp {
        private int start = random.color();
        private int color = start;
        private int end = random.color();
        private int period = 1;
        private int frame;

        void restart() {
            int period = 5 + random.next(50);
            int target = random.color();
            reset(random.color(), target, period);
        }

        private void reset(int start, int end, int period) {
            this.start = start;
            this.end = end;
            this.period = period;
            frame = 0;
            color = start;
        }

        int step() {
            if (++frame > period) {
                int nextPeriod = random.next(100);
                int target = random.color();
                if (nextPeriod == 0) nextPeriod = random.next(100) + 1;
                reset(color, target, nextPeriod);
            } else {
                color = mix(start, end, Math.sin(Math.PI / 2 * frame / period));
            }
            return color;
        }
    }

    private abstract class DrawingEffect {
        final double weight;
        final ColorRamp first = new ColorRamp();
        final ColorRamp second = new ColorRamp();
        boolean chosen;

        DrawingEffect(double weight) {
            this.weight = weight;
        }

        abstract void randomize();
        abstract void render(AlchemyAudio audio);
    }

    private final class SuperStar extends DrawingEffect {
        private double scale;
        private double maxSpin;
        private double angle;
        private int divisions;

        SuperStar() {
            super(0.5);
        }

        @Override void randomize() {
            scale = random.between(0.2, 1.0);
            divisions = 3 + random.next(12);
            if (divisions == 5 || divisions == 6) divisions += random.next(3) == 0 ? 15 : 2;
            maxSpin = random.between(-0.3, 0.3);
        }

        @Override void render(AlchemyAudio audio) {
            double radius = audio.bass * (Math.min(width, height) / 2) * scale;
            angle = (angle + audio.mid * maxSpin) % TAU;
            int skip = divisions / 2 + 1;
            if (divisions == 10 || divisions == 14) skip++;
            double step = (TAU / divisions) * skip;
            double heading = angle;

            pen.configure(audio, first.step(), second.step(), 3, 2, 50, 50,
                    0, 2, false, 0.5);
            int cx = width / 2;
            int cy = height / 2;
            int x = cx + (int) (Math.cos(heading) * radius);
            int y = cy + (int) (Math.sin(heading) * radius);
            for (int i = 0; i <= divisions; i++) {
                heading += step;
                int nextX = cx + (int) (Math.cos(heading) * radius);
                int nextY = cy + (int) (Math.sin(heading) * radius);
                pen.chord(x, y, nextX, nextY);
                x = nextX;
                y = nextY;
            }
        }
    }

    private final class WonderWave extends DrawingEffect {
        private int brush;
        private int points;
        private int envelope;
        private int loops;
        private double scale;
        private double spin;
        private int spinMode;
        private boolean bassFlex;
        private boolean mirrored;
        private boolean crossLine;
        private int crossMode;
        private double rotation;
        private double crossRotation;

        WonderWave() {
            super(1.0);
        }

        @Override void randomize() {
            brush = random.next(3);
            points = 10 + random.next(MAX_CHORD_STEPS - 9);
            envelope = Math.min(random.next(3), Math.min(random.next(3), random.next(3)));
            loops = 1 + random.next(4);
            scale = random.between(0.1, 0.425);
            spin = random.between(-0.13, 0.13);
            spinMode = random.next(4);
            bassFlex = random.next(2) == 0;
            mirrored = random.next(3) == 0;
            crossLine = random.next(3) == 0;
            crossMode = random.next(3);
            crossRotation = random.between(-Math.PI / 2, Math.PI / 2);
        }

        @Override void render(AlchemyAudio audio) {
            int start = first.step();
            int end = second.step();
            int guard = brush == 2 ? 9 : 2;
            pen.configure(audio, end, start, loops * 2, brush, points, (int) (scale * height),
                    envelope, loops, mirrored, 0.1);
            double length = Math.hypot(width, height);
            if (bassFlex) length *= audio.bass;
            diameter(rotation + Math.PI / 2, length, guard);
            if (crossLine) {
                if (crossMode == 0) crossRotation -= spin * audio.bass * 0.5;
                diameter(rotation + (crossMode == 2 ? 0 : crossRotation), length, guard);
            }
            switch (spinMode) {
                case 0: rotation += audio.bass * audio.bass * spin; break;
                case 1: rotation += audio.bass * spin; break;
                case 2: rotation += spin; break;
                default: break;
            }
            rotation %= TAU;
        }

        private void diameter(double heading, double length, int guard) {
            int dx = round(Math.cos(heading) * length / 2);
            int dy = round(Math.sin(heading) * length / 2);
            pen.guard = guard;
            pen.chord(width / 2 + dx, height / 2 + dy, width / 2 - dx, height / 2 - dy);
        }
    }

    private final class AtomBalls extends DrawingEffect {
        private double x;
        private double y;
        private double vx;
        private double vy;
        private double restingRadius;
        private double radius;
        private double springVelocity;
        private double damping;
        private int flashFrames;
        private boolean inverted;
        private final BallBrush brush = new BallBrush();

        AtomBalls() {
            super(0.9);
        }

        @Override void randomize() {
            x = random.next(width);
            y = random.next(height);
            vx = random.between(-2, 2);
            vy = random.between(-2, 2);
            restingRadius = random.between(9, 30);
            radius = restingRadius;
            springVelocity = 0;
            damping = random.between(0.5, 0.9);
            first.restart();
            second.restart();
        }

        @Override void render(AlchemyAudio audio) {
            x += vx;
            y += vy;
            boolean wallX = x < 0 || x > width;
            boolean wallY = y < 0 || y > height;
            vx *= wallX ? -1 : 0.8f;
            vy *= wallY ? -1 : 0.8f;
            double bass = audio.bass;
            if (!wallX && !wallY) {
                vx += (2 * random.next(2) - 1) * bass;
                vy += (2 * random.next(2) - 1) * bass;
            }
            springVelocity = (springVelocity + restingRadius - radius + 0.8f * bass) * damping;
            radius += springVelocity;

            int ax = round(x);
            int ay = round(y);
            int bx = width - ax;
            int by = height - ay;
            int size = Math.max(1, (int) (radius * bass) + 1);
            int otherSize = size;
            double opacity = bass;
            if (beat) {
                flashFrames = 5;
                inverted = !inverted;
                size *= 2;
                otherSize = size;
                opacity = 0.4;
            } else if (flashFrames > 0) {
                otherSize = Math.max(1, round(flashFrames * 0.4 * size));
            }
            int body = first.color;
            int halo = second.color;
            if (flashFrames > 0) {
                pen.configure(audio, body, halo, 1 + random.next(6), 1, 500, 50,
                        0, 2, false, 0.3);
                pen.chord(ax, ay, bx, by);
                flashFrames--;
            }
            if (inverted) body ^= 0x00ffffff;
            brush.draw(ax, ay, otherSize, opacity, body, halo);
            brush.draw(bx, by, size, opacity, body, halo);
            first.step();
            second.step();
        }
    }

    private final class BallBrush {
        private static final int MAX_RADIUS = 96;
        private static final int CACHE_SIZE = 4;
        private static final int WEIGHTS = MAX_RADIUS * (MAX_RADIUS + 4) + 1;
        private final float[][] bodyWeights = new float[CACHE_SIZE][WEIGHTS];
        private final float[][] haloWeights = new float[CACHE_SIZE][WEIGHTS];
        private final int[] radii = new int[CACHE_SIZE];
        private int nextSlot;

        private int cacheSlot(int radius, int limit) {
            for (int slot = 0; slot < CACHE_SIZE; slot++) {
                if (radii[slot] == radius) return slot;
            }
            int slot = nextSlot;
            nextSlot = (nextSlot + 1) % CACHE_SIZE;
            radii[slot] = radius;
            Arrays.fill(bodyWeights[slot], 0, limit + 1, Float.NaN);
            return slot;
        }

        void draw(int cx, int cy, int radius, double opacity, int bodyColor, int haloColor) {
            int r = Math.min(radius, MAX_RADIUS);
            int squaredRadius = r * r;
            int limit = r * (r + 4);
            int slot = cacheSlot(r, limit);
            float[] body = bodyWeights[slot];
            float[] halo = haloWeights[slot];
            int endY = Math.min(height - 1, cy + r);
            int endX = Math.min(width - 1, cx + r);
            int lowX = Math.max(0, cx - r);
            for (int y = Math.max(0, cy - r); y <= endY; y++) {
                int dy = y - cy;
                for (int x = lowX; x <= endX; x++) {
                    int dx = x - cx;
                    int distance = dx * dx + dy * dy;
                    if (distance > limit) continue;
                    float bodyWeight = body[distance];
                    if (Float.isNaN(bodyWeight)) {
                        // Compute only squared distances actually touched by a visible pixel.
                        double depth = (squaredRadius - distance) / (double) r;
                        double normalized = depth / r;
                        bodyWeight = depth >= 1
                                ? (float) Math.cos(normalized * normalized * Math.PI / 2) : -1;
                        body[distance] = bodyWeight;
                        halo[distance] = Math.abs(depth) < 3.14 ? (float) ((Math.cos(depth) + 1) / 2) : 0;
                    }
                    int i = y * width + x;
                    int color = pixels[i];
                    if (bodyWeight >= 0) color = mix(bodyColor, color, bodyWeight * opacity);
                    if (halo[distance] > 0) color = mix(color, haloColor, halo[distance]);
                    pixels[i] = color;
                }
            }
        }
    }

    /** Draws wave-displaced chords with the original three pixel brush modes. */
    private final class Pen {
        private int[] wave;
        private int start;
        private int end;
        private int colorSegments;
        private int mode;
        private int maxSteps;
        private int amplitude;
        private int envelope;
        private int loops;
        private boolean mirrored;
        private int blend;
        private int guard;
        private static final int COLOR_RAMPS = 4;
        private final int[] periods = new int[COLOR_RAMPS];
        private final int[][] ramps = new int[COLOR_RAMPS][MAX_CHORD_STEPS + 1];
        private int nextRamp;

        void configure(AlchemyAudio audio, int start, int end, int colorSegments, int mode,
                       int maxSteps, int amplitude, int envelope, int loops, boolean mirrored,
                       double blend) {
            wave = audio.waveform;
            this.start = start;
            this.end = end;
            this.colorSegments = colorSegments;
            this.mode = mode;
            this.maxSteps = maxSteps;
            this.amplitude = amplitude;
            this.envelope = envelope;
            this.loops = loops;
            this.mirrored = mirrored;
            this.blend = mixWeight(blend);
            guard = 2;
        }

        void chord(int x0, int y0, int x1, int y1) {
            int dx = x1 - x0;
            int dy = y1 - y0;
            int steps = Math.min(maxSteps, Math.max(Math.abs(dx), Math.abs(dy)) + 1);
            if (steps < 2) return;
            double length = Math.sqrt(dx * dx + dy * dy);
            double normalX = -dy / length;
            double normalY = dx / length;
            int half = steps / 2;
            int period = Math.max(1, steps / colorSegments);
            int[] weights = colorWeights(period);
            int ax = x0;
            int ay = y0;
            int bx = x0;
            int by = y0;
            for (int i = 0; i < steps; i++) {
                double t = i / (double) steps;
                int folded = Math.min(i, 2 * half - i);
                double offset = (amplitude / 256.0) * wave[folded];
                if (envelope == 0) offset *= Math.abs(Math.sin(loops * t * Math.PI));
                if (envelope == 1) offset *= folded / (double) half;
                double x = x0 + dx * t;
                double y = y0 + dy * t;
                int nextX = round(x + offset * normalX);
                int nextY = round(y + offset * normalY);
                int color = i == 0 ? start : strokeColor(i - 1, period, weights);
                if (i > 0) segment(ax, ay, nextX, nextY, color);
                ax = nextX;
                ay = nextY;
                if (mirrored) {
                    int otherX = round(x - offset * normalX);
                    int otherY = round(y - offset * normalY);
                    if (i > 0) segment(bx, by, otherX, otherY, color);
                    bx = otherX;
                    by = otherY;
                }
            }
        }

        private int[] colorWeights(int period) {
            for (int slot = 0; slot < COLOR_RAMPS; slot++) {
                if (periods[slot] == period) return ramps[slot];
            }
            int slot = nextRamp;
            nextRamp = (nextRamp + 1) % COLOR_RAMPS;
            periods[slot] = period;
            int[] weights = ramps[slot];
            for (int i = 0; i <= period; i++) {
                weights[i] = mixWeight(Math.sin(Math.PI / 2 * i / period));
            }
            return weights;
        }

        private int strokeColor(int i, int period, int[] weights) {
            int span = period + 1;
            int cycle = i / span;
            int weight = weights[i - cycle * span];
            return (cycle & 1) == 0 ? mixWeighted(start, end, weight) : mixWeighted(end, start, weight);
        }

        private void segment(int x0, int y0, int x1, int y1, int color) {
            if (Math.max(x0, x1) < guard || Math.min(x0, x1) >= width - guard
                    || Math.max(y0, y1) < guard || Math.min(y0, y1) >= height - guard) return;
            int dx = Math.abs(x1 - x0);
            int dy = Math.abs(y1 - y0);
            int sx = Integer.signum(x1 - x0);
            int sy = Integer.signum(y1 - y0);
            int error = 0;
            int x = x0;
            int y = y0;
            if (dx > dy) {
                for (int i = 0; i < dx; i++, x += sx) {
                    deposit(x, y, color);
                    error += dy;
                    if (error > dx) {
                        y += sy;
                        error -= dx;
                    }
                }
            } else {
                for (int i = 0; i < dy; i++, y += sy) {
                    deposit(x, y, color);
                    error += dx;
                    if (error > dy) {
                        x += sx;
                        error -= dy;
                    }
                }
            }
        }

        private void deposit(int x, int y, int color) {
            if (x < guard || y < guard || x >= width - guard || y >= height - guard) return;
            int i = y * width + x;
            if (mode == 0) {
                pixels[i] = mix(color, pixels[i], 0.9);
                return;
            }
            pixels[i] = color;
            pixels[i - 1] = mixWeighted(color, pixels[i - 1], blend);
            pixels[i + 1] = mixWeighted(color, pixels[i + 1], blend);
            pixels[i - width] = mixWeighted(color, pixels[i - width], blend);
            pixels[i + width] = mixWeighted(color, pixels[i + width], blend);
            if (mode != 2) return;
            for (int row = i - width; row <= i + width; row += width) {
                blurBrushPixel(row - 1);
                blurBrushPixel(row);
                blurBrushPixel(row + 1);
            }
        }
    }

    private void blurBrushPixel(int p) {
        int up = pixels[p - width];
        int down = pixels[p + width];
        int left = pixels[p - 1];
        int right = pixels[p + 1];
        int center = pixels[p];
        int rb = (up & RED_BLUE) + (down & RED_BLUE) + (left & RED_BLUE)
                + (right & RED_BLUE) + (center & RED_BLUE);
        int g = (up & GREEN) + (down & GREEN) + (left & GREEN) + (right & GREEN) + (center & GREEN);
        int red = ((rb >>> 16) / 5) << 16;
        int green = (g / 5) & GREEN;
        int blue = (rb & 0xffff) / 5;
        pixels[p] = OPAQUE | red | green | blue;
    }

    private static int mix(int from, int to, double amount) {
        return mixWeighted(from, to, mixWeight(amount));
    }

    private static int mixWeight(double amount) {
        return Math.max(0, Math.min(256, (int) (amount * 256 + 0.5)));
    }

    private static int mixWeighted(int from, int to, int weight) {
        int inverse = 256 - weight;
        int rb = (from & RED_BLUE) * inverse + (to & RED_BLUE) * weight + 0x00800080;
        int g = (from & GREEN) * inverse + (to & GREEN) * weight + 0x00008000;
        return OPAQUE | ((rb >>> 8) & RED_BLUE) | ((g >>> 8) & GREEN);
    }

    private static int round(double value) {
        return (int) (value < 0 ? value - 0.5 : value + 0.5);
    }
}
