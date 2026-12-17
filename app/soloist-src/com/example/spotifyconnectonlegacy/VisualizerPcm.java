package com.example.spotifyconnectonlegacy;

import java.util.concurrent.locks.ReentrantLock;

/** Delivers the newest complete stereo PCM window to a visualizer. */
final class VisualizerPcm {
    static final int WINDOW_SAMPLES = 2048;
    private static final int WINDOW_BYTES = WINDOW_SAMPLES * 4;
    private static final long SAMPLE_INTERVAL_MS = 42;
    private static final long SAMPLE_TIMEOUT_MS = 200;

    private final byte[] ring = new byte[WINDOW_BYTES];
    private byte[] published = new byte[WINDOW_BYTES];
    private byte[] snapshot = new byte[WINDOW_BYTES];
    private final ReentrantLock sampleLock = new ReentrantLock();
    private volatile long sampleIntervalMs = SAMPLE_INTERVAL_MS;
    private int writeOffset;
    private int buffered;
    private int sequence;
    private long publishedAt = -SAMPLE_INTERVAL_MS;
    private int copiedSequence;
    private long copiedAt;

    void setSampleIntervalMs(long intervalMs) {
        sampleIntervalMs = intervalMs;
    }

    // Skip capture while the visualizer copies a snapshot. AudioTrack must never wait for it.
    void offer(byte[] pcm, int offset, int length, long now) {
        int start = (offset + 3) & ~3;
        int available = ((offset + length) & ~3) - start;
        if (available <= 0 || !sampleLock.tryLock()) return;

        try {
            if (available >= WINDOW_BYTES) {
                System.arraycopy(pcm, start + available - WINDOW_BYTES, ring, 0, WINDOW_BYTES);
                writeOffset = 0;
                buffered = WINDOW_BYTES;
            } else {
                int first = Math.min(available, WINDOW_BYTES - writeOffset);
                System.arraycopy(pcm, start, ring, writeOffset, first);
                System.arraycopy(pcm, start + first, ring, 0, available - first);
                writeOffset = (writeOffset + available) % WINDOW_BYTES;
                buffered = Math.min(WINDOW_BYTES, buffered + available);
            }
            if (buffered < WINDOW_BYTES || now - publishedAt < sampleIntervalMs) return;

            int tail = WINDOW_BYTES - writeOffset;
            System.arraycopy(ring, writeOffset, published, 0, tail);
            System.arraycopy(ring, 0, published, tail, writeOffset);
            publishedAt = now;
            sequence++;
        } finally {
            sampleLock.unlock();
        }
    }

    // The consumer owns this buffer until its next read.
    byte[] snapshot() {
        return snapshot;
    }

    int sequence() {
        return copiedSequence;
    }

    boolean read(long now) {
        if (sampleLock.tryLock()) {
            try {
                if (sequence != copiedSequence) {
                    byte[] reusable = snapshot;
                    snapshot = published;
                    published = reusable;
                    copiedSequence = sequence;
                    copiedAt = publishedAt;
                }
            } finally {
                sampleLock.unlock();
            }
        }
        return copiedSequence != 0 && now - copiedAt < SAMPLE_TIMEOUT_MS;
    }
}
