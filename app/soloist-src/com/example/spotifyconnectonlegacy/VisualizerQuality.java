package com.example.spotifyconnectonlegacy;

/** Quality tiers chosen by the graphics benchmark. The frame limit is a separate preference. */
enum VisualizerQuality {
    STANDARD(R.string.quality_standard, 24, 208),
    BALANCED(R.string.quality_balanced, 30, 248),
    SMOOTH(R.string.quality_high, 60, 288);

    private static final int[] FRAME_LIMITS = {0, 15, 24, 30, 45, 60, 90, 120};
    final int label;
    final int fps;
    private final int bufferEdge;

    VisualizerQuality(int label, int fps, int bufferEdge) {
        this.label = label;
        this.fps = fps;
        this.bufferEdge = bufferEdge;
    }

    int targetFps(int sdk, int displayFps, int userLimit) {
        int target = fps;
        if (userLimit > 0) target = userLimit;
        else if (sdk >= 19 && sdk <= 25) target = 30;
        else if (this == SMOOTH && displayFps >= 90) target = Math.min(120, displayFps);
        return Math.max(1, Math.min(displayFps, target));
    }

    int bufferEdge(int sdk, int targetFps) {
        if (sdk <= 25) {
            switch (this) {
                case STANDARD: return targetFps > 30 ? 112 : 144;
                case BALANCED: return targetFps > 30 ? 144 : 168;
                default: return targetFps > 30 ? 168 : 192;
            }
        }
        return targetFps > 60 ? Math.min(bufferEdge, 208) : bufferEdge;
    }

    static int bufferAxis(int axis, int longest, int edge, int alignment) {
        int scaled = (int) Math.round(axis * (double) Math.min(longest, edge) / longest);
        return Math.max(alignment, scaled / alignment * alignment);
    }

    int legacyFps(int sdk, int targetFps) {
        if (sdk >= 19) return targetFps;
        return Math.min(targetFps, this == STANDARD ? 17 : 30);
    }

    static int wmp8Fps(int sdk, int targetFps) {
        return sdk < 19 ? Math.min(targetFps, 30) : targetFps;
    }

    static int[] frameLimits() {
        return FRAME_LIMITS.clone();
    }

    static int normalizeFrameLimit(int value) {
        for (int fps : FRAME_LIMITS) if (fps == value) return value;
        return 0;
    }

    static VisualizerQuality fromFps(int fps) {
        if (fps == SMOOTH.fps) return SMOOTH;
        if (fps == BALANCED.fps) return BALANCED;
        return STANDARD;
    }

    static VisualizerQuality fromBenchmark(double fps) {
        if (fps >= 75) return SMOOTH;
        if (fps >= 38) return BALANCED;
        return STANDARD;
    }
}
