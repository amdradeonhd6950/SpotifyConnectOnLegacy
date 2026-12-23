package com.example.spotifyconnectonlegacy;

/** WMP TimedLevel input for the receiver's signed 16-bit stereo PCM. */
final class Wmp8Audio {
    private static final int SIZE = VisualizerPcm.WINDOW_SAMPLES;
    static final int BINS = SIZE / 2;
    final int[] left = new int[BINS];
    final int[] right = new int[BINS];
    final int[] spectrum = new int[BINS];
    private final float[] real = new float[SIZE];
    private final float[] imaginary = new float[SIZE];
    private static final float[] cosine = new float[BINS];
    private static final float[] sine = new float[BINS];
    private static final int[] reversed = new int[SIZE];
    float energy;

    static {
        for (int i = 0; i < BINS; i++) {
            double phase = -2 * Math.PI * i / SIZE;
            cosine[i] = (float) Math.cos(phase);
            sine[i] = (float) Math.sin(phase);
        }
        int shift = Integer.numberOfLeadingZeros(SIZE - 1);
        for (int i = 0; i < SIZE; i++) reversed[i] = Integer.reverse(i) >>> shift;
    }

    void read(byte[] pcm, boolean needSpectrum) {
        int amplitude = 0;
        for (int i = 0; i < BINS; i++) {
            left[i] = pcm[i * 4 + 1];
            right[i] = pcm[i * 4 + 3];
            amplitude += Math.abs(left[i]) + Math.abs(right[i]);
        }
        energy = Math.min(1f, amplitude / (BINS * 72f));
        if (!needSpectrum) return;

        // Pack L and R into one complex FFT, then recover each channel from mirror bins.
        for (int i = 0; i < SIZE; i++) {
            int p = i * 4;
            int j = reversed[i];
            double window = AlchemyAudio.window(i);
            real[j] = (float) (((pcm[p] & 255) | pcm[p + 1] << 8) * window);
            imaginary[j] = (float) (((pcm[p + 2] & 255) | pcm[p + 3] << 8) * window);
        }
        for (int span = 2; span <= SIZE; span <<= 1) {
            int half = span / 2;
            int stride = SIZE / span;
            for (int start = 0; start < SIZE; start += span) {
                for (int k = 0, a = start; a < start + half; a++, k += stride) {
                    int b = a + half;
                    float x = real[b] * cosine[k] - imaginary[b] * sine[k];
                    float y = imaginary[b] * cosine[k] + real[b] * sine[k];
                    real[b] = real[a] - x;
                    imaginary[b] = imaginary[a] - y;
                    real[a] += x;
                    imaginary[a] += y;
                }
            }
        }
        // TimedLevel starts at bin 3. Use the stronger channel even for anti-phase audio.
        for (int i = 3; i < BINS; i++) {
            int mirror = SIZE - i;
            float lx = real[i] + real[mirror];
            float ly = imaginary[i] - imaginary[mirror];
            float rx = imaginary[i] + imaginary[mirror];
            float ry = real[mirror] - real[i];
            float power = Math.max(lx * lx + ly * ly, rx * rx + ry * ry);
            spectrum[i - 3] = AlchemyAudio.spectrumLevel(power / (4f * SIZE * SIZE));
        }
    }
}
