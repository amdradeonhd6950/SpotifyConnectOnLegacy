package com.example.spotifyconnectonlegacy;

/** WMP 9's Shift warp tables and three-surface feedback pass. */
final class AlchemyShift {
    private static final int RAMP_STEPS = 22;
    // Two spare bits per channel keep sums of four 8-bit samples independent.
    private static final int CHANNELS = (255 << 20) | (255 << 10) | 255;
    private static final int OPAQUE = 0xff000000;

    private final int width;
    private final int height;
    private final AlchemyRenderer.RandomSequence random;
    private final int[] indices;
    private final int deltaOrigin;
    private final int[][] rampOffsets;
    private final int[] gather;
    private int[] previous;
    private int[] output;
    // Packed source coordinates let us interpolate x and y independently during a transition.
    private int[] currentMap;
    private int[] nextMap;
    private final Point point = new Point();
    private Warp currentWarp;
    private Warp nextWarp;
    private Warp nextSecondary;
    private int nextRow;
    private int framesLeft;
    private int transitionTime;
    private int transitionMode;
    private int transitionFrame;
    private int transitionStep = RAMP_STEPS;

    AlchemyShift(int width, int height, AlchemyRenderer.RandomSequence random) {
        this.width = width;
        this.height = height;
        this.random = random;
        int size = width * height;
        indices = new int[size];
        deltaOrigin = Math.max(width, height) - 1;
        rampOffsets = new int[RAMP_STEPS][2 * deltaOrigin + 1];
        for (int step = 0; step < RAMP_STEPS; step++) {
            double fraction = (step + 1.0) * 0.04347826f;
            int[] offsets = rampOffsets[step];
            for (int delta = -deltaOrigin; delta <= deltaOrigin; delta++) {
                offsets[delta + deltaOrigin] = (int) (delta * fraction);
            }
        }
        gather = new int[size];
        previous = new int[size];
        output = new int[size];
        currentMap = new int[size];
        nextMap = new int[size];

        currentWarp = pickWarp();
        buildMap(currentMap, currentWarp, null, 0, height);
        selectIndices(RAMP_STEPS);
        prepareNext();
    }

    int[] step() {
        updateMap();

        // The original gather begins at row 2. Its first two rows repeat the first pair.
        int left = packed(previous[indices[0]]);
        int right = packed(previous[indices[1]]);
        int firstRow = 2 * width;
        for (int i = 0; i < firstRow; i += 2) {
            gather[i] = left;
            gather[i + 1] = right;
        }
        int count = previous.length - firstRow;
        for (int i = 0; i < count; i++) gather[firstRow + i] = packed(previous[indices[i]]);

        int lastRow = previous.length - width;
        left = gather[width - 1];
        int center = gather[width];
        for (int i = width; i < lastRow; i++) {
            right = gather[i + 1];
            output[i] = blur(gather[i - width], gather[i + width], left, right, center);
            left = center;
            center = right;
        }
        // WMP 9 wraps the vertical taps on the edge rows and leaves the last pixel alone.
        for (int x = 0; x < width; x++) {
            output[x] = blur(gather[lastRow + x], gather[width + x],
                    gather[x == 0 ? width - 1 : x], gather[x + 1], gather[x]);
        }
        for (int x = 0; x < width - 1; x++) {
            int i = lastRow + x;
            output[i] = blur(gather[i - width], gather[x],
                    gather[x == 0 ? previous.length - 1 : i], gather[i + 1], gather[i]);
        }

        int[] old = previous;
        previous = output;
        output = old;
        return previous;
    }

    private static int packed(int color) {
        return ((color & 0xff0000) << 4) | ((color & 0xff00) << 2) | (color & 255);
    }

    private static int blur(int up, int down, int left, int right, int center) {
        // Keep both MMX rounding steps. The unsigned shifts also handle a set sign bit.
        int mean = ((up + down + left + right) >>> 2) & CHANNELS;
        int result = (mean * 3 + center) >>> 2;
        return OPAQUE | ((result >>> 4) & 0xff0000) | ((result >>> 2) & 0xff00) | (result & 255);
    }

    private void updateMap() {
        if (nextRow < height) {
            // A warp lasts at least 90 frames. Build only the rows needed to finish in time.
            int end = Math.min(height, nextRow + (height + 89) / 90);
            buildMap(nextMap, nextWarp, nextSecondary, nextRow, end);
            nextRow = end;
        }
        int previousStep = transitionStep;
        if (transitionStep == RAMP_STEPS && --framesLeft <= 0) {
            transitionStep = 0;
            transitionFrame = 0;
            transitionMode = Math.min(random.next(3), Math.min(random.next(3), random.next(3)));
            transitionTime = random.next(3) == 0 ? random.next(15) + 1 : random.next(5) + 10;
            if (currentWarp instanceof ShiftOScope || nextWarp instanceof ShiftOScope) {
                transitionTime = 1;
            }
        }
        if (transitionStep == RAMP_STEPS) return;

        int step = transitionStep;
        if (transitionMode == 0) {
            double elapsed = Math.min(1.0, ++transitionFrame / (double) (transitionTime * RAMP_STEPS));
            step = (int) (Math.sin(elapsed * (Math.PI / 2)) * RAMP_STEPS);
        } else if (transitionMode == 1 ? transitionFrame++ % transitionTime == 0
                : random.next(transitionTime) == 0) {
            step++;
        }
        if (step == previousStep) return;
        transitionStep = step;
        if (step < RAMP_STEPS) {
            selectIndices(step);
            return;
        }

        int[] old = currentMap;
        currentMap = nextMap;
        nextMap = old;
        currentWarp = nextWarp;
        selectIndices(RAMP_STEPS);
        prepareNext();
    }

    private void selectIndices(int step) {
        if (step == RAMP_STEPS) {
            for (int i = 0; i < indices.length; i++) {
                int from = currentMap[i];
                indices[i] = (from >>> 16) * width + (from & 0xffff);
            }
            return;
        }

        int[] offsets = rampOffsets[step];
        for (int i = 0; i < indices.length; i++) {
            int from = currentMap[i];
            int to = nextMap[i];
            int x = from & 0xffff;
            int y = from >>> 16;
            x += offsets[(to & 0xffff) - x + deltaOrigin];
            y += offsets[(to >>> 16) - y + deltaOrigin];
            indices[i] = y * width + x;
        }
    }

    private void prepareNext() {
        nextWarp = pickWarp();
        nextSecondary = null;
        if (random.next(5) == 0 && !(nextWarp instanceof ShiftOScope)) {
            Warp candidate = pickWarp();
            if (!(candidate instanceof ShiftOScope)) nextSecondary = candidate;
        }
        framesLeft = 90 + random.next(411);
        nextRow = 0;
    }

    private Warp pickWarp() {
        int choice = random.next(10);
        if (choice < 4) return new ShiftOScope();
        if (choice < 6) return new Linear();
        if (choice < 8) return new Stretch();
        return new Comb();
    }

    private void buildMap(int[] table, Warp first, Warp second, int fromRow, int endRow) {
        for (int y = fromRow; y < endRow; y++) {
            for (int x = 0; x < width; x++) {
                point.x = x;
                point.y = y;
                map(first, point);
                if (second != null) {
                    map(second, point);
                    point.x = (point.x + x) >> 1;
                    point.y = (point.y + y) >> 1;
                }
                table[y * width + x] = (point.y << 16) | point.x;
            }
        }
    }

    private void map(Warp warp, Point p) {
        int x = p.x;
        int y = p.y;
        warp.map(p);
        if (p.x < 0 || p.x >= width) p.x = warp.keepCoordinate ? x : 0;
        if (p.y < 0 || p.y >= height) p.y = warp.keepCoordinate ? y : 0;
    }

    private static final class Point {
        int x;
        int y;
    }

    private abstract static class Warp {
        final boolean keepCoordinate;

        Warp(boolean keepCoordinate) {
            this.keepCoordinate = keepCoordinate;
        }

        abstract void map(Point p);
    }

    private final class Linear extends Warp {
        private final int[] columns;
        private final int[] rows;
        private final int[] shakeOffsets;
        private final int shake;

        Linear() {
            super(false);
            int xShift;
            int yShift;
            do {
                xShift = random.next(7) - 3;
                yShift = random.next(7) - 3;
            } while (xShift == 0 && yShift == 0);
            boolean falloff = random.next(3) != 0;
            double fallX = random.between(0, 0.1);
            double fallY = random.between(0, 0.1);
            int direction = random.next(8);
            shake = random.next(3);
            int loops = random.next(15) + 1;

            int xFalloff = direction == 0 || direction == 4 || direction == 6 ? 1
                    : (direction == 2 || direction == 5 || direction == 7 ? -1 : 0);
            int yFalloff = direction == 1 || direction == 4 || direction == 7 ? 1
                    : (direction == 3 || direction == 5 || direction == 6 ? -1 : 0);
            columns = linearAxis(width, falloff ? 0 : xShift, fallX, falloff ? xFalloff : 0);
            rows = linearAxis(height, falloff ? 0 : yShift, fallY, falloff ? yFalloff : 0);
            if (shake == 0) {
                shakeOffsets = null;
            } else {
                int[] axis = shake == 1 ? rows : columns;
                int amplitude = 3 * (shake == 1 ? yShift : xShift);
                shakeOffsets = new int[axis.length];
                for (int i = 0; i < axis.length; i++) {
                    shakeOffsets[i] = round(Math.sin((double) axis[i] / axis.length * loops * Math.PI)
                            * amplitude);
                }
            }
        }

        @Override void map(Point p) {
            int x = columns[p.x];
            int y = rows[p.y];
            if (shake == 1) x += shakeOffsets[p.y];
            if (shake == 2) y += shakeOffsets[p.x];
            p.x = x;
            p.y = y;
        }
    }

    private static int[] linearAxis(int size, int shift, double falloff, int direction) {
        int[] axis = new int[size];
        for (int i = 0; i < size; i++) {
            if (direction > 0) axis[i] = i + (int) (falloff * i);
            else if (direction < 0) axis[i] = i - (int) (falloff * (size - 1 - i));
            else axis[i] = i + shift;
        }
        return axis;
    }

    private final class Stretch extends Warp {
        private final boolean shake = random.next(2) == 0;
        private final int loops = random.next(15) + 1;
        private final double rotation = shake ? random.between(-0.22, 0.22) : random.between(-0.1, 0.1);
        private final int amplitude = (int) (height * random.between(0.05, 0.30));
        private final boolean flowPoint = random.next(2) == 0;
        private final int poleX = (int) (width * random.between(0.05, 0.95));
        private final int poleY = (int) (height * random.between(0.05, 0.95));
        private final int centerX = flowPoint ? poleX : width / 2;
        private final int centerY = flowPoint ? poleY : height / 2;
        private final double maxRadius = Math.hypot(Math.max(poleX, width - poleX),
                Math.max(poleY, height - poleY));
        // The coefficients depend on squared distance only. Keep a bounded cache per warp.
        private static final int CACHE_BITS = 10;
        private final int[] radii = new int[1 << CACHE_BITS];
        private final double[] scales = new double[radii.length];
        private final double[] cosines = new double[radii.length];
        private final double[] sines = new double[radii.length];

        Stretch() {
            super(true);
        }

        @Override void map(Point p) {
            int dx = p.x - centerX;
            int dy = p.y - centerY;
            int squared = dx * dx + dy * dy;
            int key = squared + 1;
            int slot = (squared * 0x9e3779b9) >>> (32 - CACHE_BITS);
            if (radii[slot] != key) {
                double t = Math.sqrt(squared) / maxRadius;
                double angle = rotation * (shake ? Math.sin(loops * t * Math.PI) : t);
                radii[slot] = key;
                scales[slot] = 1 - amplitude * t * t / maxRadius;
                cosines[slot] = Math.cos(angle);
                sines[slot] = Math.sin(angle);
            }
            double scale = scales[slot];
            double cos = cosines[slot];
            double sin = sines[slot];
            p.x = centerX + (int) ((dx * cos - dy * sin) * scale);
            p.y = centerY + (int) ((dx * sin + dy * cos) * scale);
        }
    }

    private final class Comb extends Warp {
        private final int band = random.next(40) + 1;
        private final int speed = random.next(4) + 1;
        private final boolean vertical = random.next(4) == 0;

        Comb() {
            super(true);
        }

        @Override void map(Point p) {
            int rx = p.x % (2 * band);
            int ry = p.y % (2 * band);
            if (vertical) {
                p.y += rx <= band ? -speed : speed;
            } else if (ry > band) {
                if (width - p.x >= band || rx <= ry - band) p.x += speed;
                else p.y += speed;
            } else if (p.x >= band || rx <= ry) {
                p.x -= speed;
            } else {
                p.y += speed;
            }
        }
    }

    private final class ShiftOScope extends Warp {
        private final int reflection = random.next(5);
        private final int shiftMode = random.next(4);
        private final Warp shift;
        private final int cx = width / 2;
        private final int cy = height / 2;
        private final double half = Math.hypot(cx, cy) / 2;
        private final double spinSin;
        private final double spinCos;
        private final int largeRadius;
        private final int smallRadius;
        private final int box;

        ShiftOScope() {
            super(false);
            double spin = 0;
            switch (shiftMode) {
                case 0: shift = new Stretch(); break;
                case 1: shift = new Linear(); break;
                case 2: shift = new Comb(); break;
                default:
                    shift = null;
                    spin = random.between(-0.2, 0.2);
                    break;
            }
            spinSin = Math.sin(spin);
            spinCos = Math.cos(spin);
            largeRadius = reflection == 3 ? random.next(250) + 5 : 50;
            smallRadius = reflection == 3 ? random.next(50) + 3 : 10;
            box = reflection == 4 && random.next(10) == 0 ? random.next(300) + 1 : 1;
        }

        @Override void map(Point p) {
            int x = p.x;
            int y = p.y;
            switch (reflection) {
                case 1:
                    int a = width * y;
                    int b = height * x;
                    int c = (width - x) * height;
                    if (a < b && a < c) {
                        if (x < cx) subwarp(p);
                        else p.x = 2 * cx - x;
                    } else if (a < b) {
                        p.x = width - x + cx;
                        p.y = Math.abs(y - cy);
                    } else if (a < c) {
                        p.x = cx - x;
                        p.y = Math.abs(y - cy);
                    } else {
                        p.x = x <= cx ? x : 2 * cx - x;
                        p.y = height - y;
                    }
                    return;
                case 2:
                    int dx = x - cx;
                    int dy = y - cy;
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    if (distance > 0 && (int) distance >= (int) half) {
                        double scale = (2 * half - distance) / distance;
                        p.x = cx + (int) (dx * scale);
                        p.y = cy + (int) (dy * scale);
                        return;
                    }
                    break;
                case 3:
                    int px = cx - x;
                    int py = cy - y;
                    if (px * px + py * py <= largeRadius * largeRadius) subwarp(p);
                    else {
                        double scale = 2.0 * largeRadius / smallRadius;
                        p.x = round((x % (smallRadius + 2)) * scale) + cx - largeRadius;
                        p.y = round((y % (smallRadius + 2)) * scale) + cy - largeRadius;
                    }
                    return;
                case 4:
                    if (((x / box) & 1) == 0 && ((y / box) & 1) == 0) subwarp(p);
                    return;
                default:
                    break;
            }
            p.x = x <= cx ? x : width - x;
            if (y > cy) p.y = height - y;
            else if (x <= cx) subwarp(p);
        }

        private void subwarp(Point p) {
            if (shift != null) {
                shift.map(p);
                return;
            }
            int dx = cx - p.x;
            int dy = cy - p.y;
            p.x = width - cx - (int) (dx * spinCos - dy * spinSin);
            p.y = height - cy - (int) (dx * spinSin + dy * spinCos);
        }
    }

    private static int round(double value) {
        return (int) (value < 0 ? value - 0.5 : value + 0.5);
    }
}
