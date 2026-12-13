package com.example.spotifyconnectonlegacy;

import android.content.SharedPreferences;

/** Peaking filters for the receiver's interleaved stereo PCM. */
final class PlaybackEqualizer {
    static final String ENABLED = "playback_eq_enabled";
    static final String BAND_PREFIX = "playback_eq_band_";
    static final int MAX_GAIN_DB = 6;
    static final int[] FREQUENCIES_HZ = {60, 125, 250, 500, 1000, 2000, 4000, 8000, 12000};
    private static final int[] LEGACY_FREQUENCIES_HZ = {60, 250, 1000, 4000, 12000};

    static String bandKey(int band) {
        return BAND_PREFIX + FREQUENCIES_HZ[band];
    }

    static final class Settings {
        final boolean enabled;
        private final int[] gains = new int[FREQUENCIES_HZ.length];

        Settings(SharedPreferences preferences) {
            enabled = preferences.getBoolean(ENABLED, false);
            for (int band = 0; band < gains.length; band++) {
                int legacyBand = java.util.Arrays.binarySearch(LEGACY_FREQUENCIES_HZ, FREQUENCIES_HZ[band]);
                int fallback = legacyBand >= 0 ? preferences.getInt(BAND_PREFIX + legacyBand, 0) : 0;
                int gain = preferences.getInt(bandKey(band), fallback);
                gains[band] = Math.max(-MAX_GAIN_DB, Math.min(MAX_GAIN_DB, gain));
            }
        }

        int gain(int band) {
            return gains[band];
        }
    }

    private final Band[] filters = new Band[FREQUENCIES_HZ.length];
    private final int sampleRate;
    private Settings appliedSettings;
    private int activeBands;
    private float preamp;

    PlaybackEqualizer(int sampleRate) {
        this.sampleRate = sampleRate;
        for (int band = 0; band < filters.length; band++) filters[band] = new Band();
    }

    void process(byte[] pcm, int length, Settings settings) {
        if (settings != appliedSettings) configure(settings);
        if (activeBands == 0) return;

        for (int offset = 0; offset < length; offset += 4) {
            float left = (short) ((pcm[offset] & 0xff) | (pcm[offset + 1] << 8)) * preamp;
            float right = (short) ((pcm[offset + 2] & 0xff) | (pcm[offset + 3] << 8)) * preamp;
            for (int band = 0; band < activeBands; band++) {
                Band filter = filters[band];
                left = filter.left(left);
                right = filter.right(right);
            }
            writeSample(pcm, offset, left);
            writeSample(pcm, offset + 2, right);
        }
    }

    private void configure(Settings settings) {
        appliedSettings = settings;
        activeBands = 0;
        if (!settings.enabled) return;

        int headroomDb = 0;
        for (int band = 0; band < filters.length; band++) {
            int gain = settings.gain(band);
            if (gain == 0) continue;
            headroomDb = Math.max(headroomDb, gain);
            filters[activeBands++].configure(FREQUENCIES_HZ[band], sampleRate, gain);
        }
        preamp = (float) Math.pow(10, -headroomDb / 20.0);
        if (headroomDb > 0 && activeBands > 1) {
            // Adjacent boosts can add together. Estimate their peak at each center and midpoint.
            double peakPower = 1.0;
            for (int band = 0; band < FREQUENCIES_HZ.length; band++) {
                int frequency = FREQUENCIES_HZ[band];
                peakPower = Math.max(peakPower, powerGainAt(frequency));
                if (band > 0) {
                    double midpoint = Math.sqrt((double) FREQUENCIES_HZ[band - 1] * frequency);
                    peakPower = Math.max(peakPower, powerGainAt(midpoint));
                }
            }
            preamp = Math.min(preamp, (float) (1.0 / Math.sqrt(peakPower)));
        }
    }

    private double powerGainAt(double frequency) {
        double omega = 2 * Math.PI * frequency / sampleRate;
        double cos = Math.cos(omega);
        double sin = Math.sin(omega);
        double power = 1.0;
        for (int band = 0; band < activeBands; band++) {
            power *= filters[band].powerGainAt(cos, sin);
        }
        return power;
    }

    private static void writeSample(byte[] pcm, int offset, float value) {
        int sample = Math.round(Math.max(-32768f, Math.min(32767f, value)));
        pcm[offset] = (byte) sample;
        pcm[offset + 1] = (byte) (sample >> 8);
    }

    private static final class Band {
        private float b0, b1, b2, a1, a2;
        private float left1, left2, right1, right2;

        void configure(int frequency, int sampleRate, int gainDb) {
            double omega = 2 * Math.PI * frequency / sampleRate;
            double amplitude = Math.pow(10, gainDb / 40.0);
            // Peaking biquad with Q = 0.8 and normalized denominator.
            double alpha = Math.sin(omega) / 1.6;
            double a0 = 1 + alpha / amplitude;
            b0 = (float) ((1 + alpha * amplitude) / a0);
            b1 = a1 = (float) (-2 * Math.cos(omega) / a0);
            b2 = (float) ((1 - alpha * amplitude) / a0);
            a2 = (float) ((1 - alpha / amplitude) / a0);
            left1 = left2 = right1 = right2 = 0;
        }

        double powerGainAt(double cos, double sin) {
            // Evaluate the biquad on the unit circle with numerator and denominator rotated by ω.
            double numeratorReal = ((double) b0 + b2) * cos + b1;
            double numeratorImaginary = ((double) b0 - b2) * sin;
            double denominatorReal = (1.0 + a2) * cos + a1;
            double denominatorImaginary = (1.0 - a2) * sin;
            return (numeratorReal * numeratorReal + numeratorImaginary * numeratorImaginary)
                    / (denominatorReal * denominatorReal + denominatorImaginary * denominatorImaginary);
        }

        float left(float input) {
            float output = b0 * input + left1;
            left1 = b1 * input - a1 * output + left2;
            left2 = b2 * input - a2 * output;
            return output;
        }

        float right(float input) {
            float output = b0 * input + right1;
            right1 = b1 * input - a1 * output + right2;
            right2 = b2 * input - a2 * output;
            return output;
        }
    }
}
