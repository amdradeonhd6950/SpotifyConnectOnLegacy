package com.sonyericsson.musicvisualizer;

import android.os.Build;
import android.util.Log;

/** Class name and native signatures are part of the Sony engine's RegisterNatives contract. */
public final class UXVisualizerCore {
    private static final boolean AVAILABLE = loadEngine();

    private static boolean loadEngine() {
        // The packaged variant resolves Xperia's graphics libraries inside the app namespace.
        String engine = Build.VERSION.SDK_INT >= 24 ? "UXVisualizerPack" : "UXVisualizerCore";
        try {
            System.loadLibrary(engine);
            return true;
        } catch (LinkageError unavailable) {
            Log.i("SonyVisualizer", "Original Xperia engine is unavailable for this runtime", unavailable);
            return false;
        }
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    private native int UXNativeInitialize();
    private native int UXNativeShutdown();
    private native int UXNativeOnScreenChanged(int width, int height);
    private native int UXNativeOnThemeChanged(int theme);
    private native int UXNativeOnTouch(int x, int y);
    private native int UXNativeOnPlayStateChanged(int state);
    private native int UXNativeCheckCoverArtRequest();
    private native int UXNativeOnCoverArtFetched(Object[] art);
    private native int UXNativeOnMusicChanged(int fps, int analysisVersion, int duration, String title,
            String artist, String album, byte[] analysis, int lyricCount, long[] lyricTimes, Object[] lyrics,
            byte[] artwork, int state, int device, long reserved);
    private native int UXNativeRender(long position, boolean transition);

    public void initialize() {
        UXNativeInitialize();
    }

    public void shutdown() {
        UXNativeShutdown();
    }

    public void showTrack(int width, int height, int theme, int duration,
            String title, String artist, String album, byte[] artwork, boolean playing) {
        UXNativeOnThemeChanged(theme);
        UXNativeOnScreenChanged(width, height);
        // Version0 is the original app's path for songs without Sony SensMe metadata.
        UXNativeOnMusicChanged(30, 1, duration, title, artist, album, null, 0, null, null,
                artwork, playing ? 0 : 1, 1, 0L);
    }

    public void setPlaying(boolean playing) {
        UXNativeOnPlayStateChanged(playing ? 0 : 1);
    }

    public void draw(long position, byte[] artwork, byte[] nextArtwork) {
        int requested = UXNativeCheckCoverArtRequest();
        if (requested > 0 && requested <= 64) {
            CoverArt[] covers = new CoverArt[requested];
            CoverArt current = new CoverArt(artwork);
            CoverArt next = nextArtwork == null ? current : new CoverArt(nextArtwork);
            for (int i = 0; i < requested; i++) covers[i] = (i & 1) == 0 ? current : next;
            UXNativeOnCoverArtFetched(covers);
        }
        UXNativeRender(position, false);
    }

    public static final class CoverArt {
        // Looked up by name by the native engine.
        public final byte[] coverArtByteArray;

        private CoverArt(byte[] rgba) {
            coverArtByteArray = rgba;
        }
    }
}
