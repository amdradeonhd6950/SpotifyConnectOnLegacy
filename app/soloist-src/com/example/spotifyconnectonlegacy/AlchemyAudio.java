package com.example.spotifyconnectonlegacy;

/** Supplies the waveform and the twelve spectrum bins used by the WMP 9 Alchemy effects. */
final class AlchemyAudio {
    private static final int WINDOW_SAMPLES = VisualizerPcm.WINDOW_SAMPLES;
    // TimedLevel's native spectrum starts at FFT bin 3 for the receiver's 44.1 kHz PCM.
    private static final int[] LEFT_BINS = {4, 6, 8, 504, 506, 508};
    private static final int[] RIGHT_BINS = {5, 7, 9, 505, 507, 509};
    private static final class SpectrumTables {
        static final double[] WINDOW = makeWindow();
        static final double[] LEFT = coefficients(LEFT_BINS);
        static final double[] RIGHT = coefficients(RIGHT_BINS);
        static final int[] EXPONENT = exponentLevels();
        static final int[] MANTISSA = mantissaLevels();
    }

    final VisualizerPcm pcm = new VisualizerPcm();
    private final double[] left = new double[WINDOW_SAMPLES];
    private final double[] right = new double[WINDOW_SAMPLES];
    final int[] waveform = new int[WINDOW_SAMPLES / 2];
    double bass;
    double mid;

    private int analyzedSequence;

    boolean read(long now) {
        if (!pcm.read(now)) return false;
        if (pcm.sequence() != analyzedSequence) {
            analyze();
            analyzedSequence = pcm.sequence();
        }
        return true;
    }

    private void analyze() {
        byte[] snapshot = pcm.snapshot();
        for (int i = 0; i < WINDOW_SAMPLES; i++) {
            int p = i * 4;
            int l = (snapshot[p] & 0xff) | (snapshot[p + 1] << 8);
            int r = (snapshot[p + 2] & 0xff) | (snapshot[p + 3] << 8);
            left[i] = l * SpectrumTables.WINDOW[i];
            right[i] = r * SpectrumTables.WINDOW[i];
            if (i < waveform.length) waveform[i] = (l >> 8) + (r >> 8);
        }
        int low = spectrumGroup(left, SpectrumTables.LEFT, 0)
                + spectrumGroup(right, SpectrumTables.RIGHT, 0);
        int middle = spectrumGroup(left, SpectrumTables.LEFT, 3)
                + spectrumGroup(right, SpectrumTables.RIGHT, 3);
        bass = low / 1200.0;
        mid = middle / 600.0;
    }

    private static int spectrumGroup(double[] pcm, double[] coefficients, int start) {
        // Advance three independent Goertzel filters per sample, keeping each recurrence intact.
        double a = coefficients[start];
        double b = coefficients[start + 1];
        double c = coefficients[start + 2];
        double prevA = 0, prevB = 0, prevC = 0;
        double olderA = 0, olderB = 0, olderC = 0;
        for (double sample : pcm) {
            double nextA = sample + a * prevA - olderA;
            double nextB = sample + b * prevB - olderB;
            double nextC = sample + c * prevC - olderC;
            olderA = prevA;
            olderB = prevB;
            olderC = prevC;
            prevA = nextA;
            prevB = nextB;
            prevC = nextC;
        }
        return spectrumByte(prevA, olderA, a) + spectrumByte(prevB, olderB, b)
                + spectrumByte(prevC, olderC, c);
    }

    private static int spectrumByte(double previous, double older, double coefficient) {
        double power = (previous * previous + older * older - coefficient * previous * older)
                / (WINDOW_SAMPLES * WINDOW_SAMPLES);
        return spectrumLevel(power);
    }

    static double window(int sample) {
        return SpectrumTables.WINDOW[sample];
    }

    static int spectrumLevel(double power) {
        // WMP rounds the logarithmic mantissa and exponent contributions separately.
        int bits = Float.floatToIntBits((float) Math.max(0, power));
        int exponentLevel = SpectrumTables.EXPONENT[(bits >>> 23) & 0xff];
        int mantissaLevel = SpectrumTables.MANTISSA[(bits >>> 12) & 0x7ff];
        return Math.max(0, Math.min(255, exponentLevel + mantissaLevel));
    }

    private static int[] exponentLevels() {
        int[] levels = new int[256];
        double scale = (2550.0 / 80.0) * Math.log10(2);
        for (int i = 0; i < levels.length; i++) levels[i] = (int) (scale * (i - 127) + 0.5);
        return levels;
    }

    private static int[] mantissaLevels() {
        int[] levels = new int[2048];
        double scale = 2550.0 / 80.0;
        for (int i = 0; i < levels.length; i++) {
            levels[i] = (int) (scale * Math.log10(1 + i / 2048.0) + 0.5);
        }
        return levels;
    }

    private static double[] coefficients(int[] bins) {
        double[] values = new double[bins.length];
        for (int i = 0; i < bins.length; i++) {
            values[i] = 2 * Math.cos(2 * Math.PI * bins[i] / WINDOW_SAMPLES);
        }
        return values;
    }

    private static double[] makeWindow() {
        double[] window = new double[WINDOW_SAMPLES];
        for (int i = 0; i < window.length; i++) {
            double a = 2 * Math.PI * i / (window.length - 1);
            window[i] = 0.35875 - 0.48829 * Math.cos(a) + 0.14128 * Math.cos(2 * a)
                    - 0.01168 * Math.cos(3 * a);
        }
        return window;
    }
}
