package com.example.spotifyconnectonlegacy;

/** Keeps frames on a whole-number display cadence and adjusts only after sustained load changes. */
final class VisualizerFrameCadence {
    private long refreshPeriod = 1_000_000_000L / 60L;
    private int preferredDivisor = 3;
    private int maximumDivisor = 5;
    private int divisor = preferredDivisor;
    private int slowFrames;
    private int headroomFrames;

    boolean configure(int maximumFps, float displayHz) {
        float hz = Float.isNaN(displayHz) || displayHz <= 0 ? 60f
                : Math.max(24f, Math.min(240f, displayHz));
        long period = Math.round(1_000_000_000.0 / hz);
        int minimum = Math.max(1, (int) Math.ceil((hz - .15f) / maximumFps));
        if (minimum == preferredDivisor && Math.abs(period - refreshPeriod) < 100_000L) return false;
        refreshPeriod = period;
        preferredDivisor = minimum;
        maximumDivisor = Math.max(minimum, (int) (hz / 12f));
        reset();
        return true;
    }

    void reset() {
        divisor = preferredDivisor;
        slowFrames = 0;
        headroomFrames = 0;
    }

    long interval() {
        return refreshPeriod * divisor;
    }

    long refreshPeriod() {
        return refreshPeriod;
    }

    boolean record(long work, long late) {
        long budget = interval();
        if (work > budget * .82 || late > Math.max(refreshPeriod * .75, budget * .35)) {
            headroomFrames = 0;
            if (++slowFrames >= 3 && divisor < maximumDivisor) {
                divisor = Math.min(maximumDivisor,
                        Math.max(divisor + 1, (int) Math.ceil(work / (refreshPeriod * .82))));
                slowFrames = 0;
                return true;
            }
            return false;
        }
        slowFrames = Math.max(0, slowFrames - 1);
        long faster = refreshPeriod * (divisor - 1);
        if (divisor > preferredDivisor && late < refreshPeriod * .35 && work < faster * .60) {
            if (++headroomFrames >= 90) {
                divisor--;
                slowFrames = 0;
                headroomFrames = 0;
                return true;
            }
        } else {
            headroomFrames = 0;
        }
        return false;
    }
}
