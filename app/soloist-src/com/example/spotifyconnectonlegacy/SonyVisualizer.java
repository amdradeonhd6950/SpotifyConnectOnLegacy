package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.widget.FrameLayout;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import com.sonyericsson.musicvisualizer.UXVisualizerCore;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Runs Sony's original GLES renderer in the dock using the receiver's track and artwork. */
final class SonyVisualizer extends FrameLayout {
    static final int COVER_SIZE = 128;
    private static final int THEME_COUNT = 7;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicLong frames = new AtomicLong();
    private final GLSurfaceView local;
    private final SonyRenderClient remote;
    private final Scene scene;
    private final VisualizerFrameCadence cadence = new VisualizerFrameCadence();
    private volatile boolean closed;
    private final Runnable nextFrame = this::requestLocalFrame;

    private void requestLocalFrame() {
        if (!closed && local != null) local.requestRender();
    }

    private volatile int preset;
    private volatile int fps = 30;
    private volatile float refresh = 60f;
    private volatile Track track;
    private volatile Playback playback = new Playback(0, false);
    private Bitmap currentArtwork;
    private Bitmap nextArtwork;
    private volatile byte[] nextArtworkPixels;
    private byte[] artworkPixels;
    private final byte[] defaultArtwork;

    static boolean isSupported(Context context) {
        return RhythmWavesVisualizer.isSupported(context)
                && (UXVisualizerCore.isAvailable() || SonyRenderClient.isAvailable(context));
    }

    SonyVisualizer(Context context) {
        super(context);
        defaultArtwork = loadDefaultArtwork(context);
        artworkPixels = defaultArtwork;
        if (UXVisualizerCore.isAvailable()) {
            remote = null;
            scene = new Scene();
            local = new GLSurfaceView(context);
            local.setEGLContextClientVersion(2);
            local.setEGLConfigChooser(8, 8, 8, 8, 16, 0);
            local.setRenderer(new GLSurfaceView.Renderer() {
                @Override public void onSurfaceCreated(GL10 ignored, EGLConfig config) {
                    if (!closed) scene.initialize();
                }

                @Override public void onSurfaceChanged(GL10 ignored, int width, int height) {
                    if (!closed) scene.resize(width, height);
                }

                @Override public void onDrawFrame(GL10 ignored) {
                    if (closed) return;
                    long started = System.nanoTime();
                    Playback state = playback;
                    if (scene.draw(track, state, preset, nextArtworkPixels)) frames.incrementAndGet();
                    main.removeCallbacks(nextFrame);
                    if (!closed) main.postDelayed(nextFrame,
                            frameDelay(cadence, fps, refresh, started, state.playing));
                }
            });
            local.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
            addView(local, new LayoutParams(-1, -1));
        } else {
            local = null;
            scene = null;
            remote = new SonyRenderClient(context);
            addView(remote, new LayoutParams(-1, -1));
        }
    }

    void setRenderSettings(int preset, int fps, float refresh) {
        this.preset = preset;
        this.fps = Math.min(30, fps);
        this.refresh = refresh;
        if (local != null) local.requestRender();
        sendRemoteState();
    }

    private void sendRemoteState() {
        if (remote != null) remote.update(track, playback, nextArtworkPixels, preset, fps, refresh);
    }

    void setTrack(String uri, String title, String artist, String album, long duration, Bitmap artwork) {
        Track previous = track;
        int trackDuration = duration > 0 ? (int) Math.min(Integer.MAX_VALUE, duration) : 240_000;
        boolean artworkChanged = artwork != currentArtwork;
        if (artworkChanged) {
            artworkPixels = artwork == null ? defaultArtwork : artworkBytes(artwork);
            currentArtwork = artwork;
        }
        if (previous == null || artworkChanged || !previous.uri.equals(uri)
                || !previous.title.equals(title) || !previous.artist.equals(artist)
                || !previous.album.equals(album) || previous.duration != trackDuration) {
            track = new Track(uri, title, artist, album, trackDuration, artworkPixels);
            sendRemoteState();
        }
    }

    void setNextArtwork(Bitmap artwork) {
        if (artwork == nextArtwork) return;
        nextArtwork = artwork;
        nextArtworkPixels = artwork == null ? null : artworkBytes(artwork);
        sendRemoteState();
    }

    void setPlayback(long position, boolean playing) {
        playback = new Playback(position, playing);
        sendRemoteState();
    }

    long renderedFrames() {
        return remote == null ? frames.get() : remote.renderedFrames();
    }

    void close() {
        if (closed) return;
        closed = true;
        main.removeCallbacks(nextFrame);
        if (local != null) local.queueEvent(scene::shutdown);
        else remote.close();
    }

    static long frameDelay(VisualizerFrameCadence cadence, int fps, float refresh, long started, boolean playing) {
        cadence.configure(fps, refresh);
        long work = System.nanoTime() - started;
        cadence.record(work, 0);
        long delay = Math.max(1L, (cadence.interval() - work + 999_999L) / 1_000_000L);
        return playing ? delay : Math.max(delay, 83L);
    }

    static final class Scene {
        private final UXVisualizerCore engine = new UXVisualizerCore();
        private final Random random = new Random();
        private Track displayedTrack;
        private int displayedPreset = -1;
        private int theme = -1;
        private int width;
        private int height;
        private boolean initialized;
        private boolean wasPlaying;

        void initialize() {
            shutdown();
            GLES20.glClearColor(0f, 0f, 0f, 1f);
            engine.initialize();
            initialized = true;
            width = 0;
        }

        void resize(int width, int height) {
            if (!initialized) return;
            if (this.width > 0 && (this.width != width || this.height != height)) {
                engine.shutdown();
                engine.initialize();
            }
            this.width = width;
            this.height = height;
            GLES20.glViewport(0, 0, width, height);
            displayedTrack = null;
        }

        boolean draw(Track current, Playback state, int selection, byte[] nextArtworkPixels) {
            if (!initialized) return false;
            if (current == null || width == 0 || height == 0) {
                GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            } else {
                if (displayedTrack != current || displayedPreset != selection) {
                    if (selection > 0) {
                        theme = selection - 1;
                    } else if (displayedPreset != selection || displayedTrack == null
                            || !displayedTrack.uri.equals(current.uri)) {
                        int next = random.nextInt(theme < 0 ? THEME_COUNT : THEME_COUNT - 1);
                        theme = next >= theme && theme >= 0 ? next + 1 : next;
                    }
                    engine.showTrack(width, height, theme, current.duration, current.title, current.artist,
                            current.album, current.artwork, state.playing);
                    displayedTrack = current;
                    displayedPreset = selection;
                    wasPlaying = state.playing;
                } else if (wasPlaying != state.playing) {
                    engine.setPlaying(state.playing);
                    wasPlaying = state.playing;
                }
                long position = state.positionAt(SystemClock.elapsedRealtime());
                engine.draw(Math.min(position, current.duration), current.artwork, nextArtworkPixels);
                return true;
            }
            return false;
        }

        void shutdown() {
            if (initialized) {
                engine.shutdown();
                initialized = false;
            }
        }
    }

    private static byte[] loadDefaultArtwork(Context context) {
        try (InputStream stream = context.getAssets().open("sony-visualizer/default_album.png")) {
            Bitmap bitmap = BitmapFactory.decodeStream(stream);
            if (bitmap != null) {
                try {
                    return artworkBytes(bitmap);
                } finally {
                    bitmap.recycle();
                }
            }
        } catch (IOException error) {
            Log.w("SonyVisualizer", "Missing Sony default artwork", error);
        }
        return new byte[COVER_SIZE * COVER_SIZE * 4];
    }

    private static byte[] artworkBytes(Bitmap artwork) {
        Bitmap scaled = Bitmap.createBitmap(COVER_SIZE, COVER_SIZE, Bitmap.Config.ARGB_8888);
        try {
            new Canvas(scaled).drawBitmap(artwork, null, new Rect(0, 0, COVER_SIZE, COVER_SIZE),
                    new Paint(Paint.FILTER_BITMAP_FLAG));
            ByteBuffer rgba = ByteBuffer.allocate(COVER_SIZE * COVER_SIZE * 4);
            scaled.copyPixelsToBuffer(rgba);
            return rgba.array();
        } finally {
            scaled.recycle();
        }
    }

    static final class Track {
        final String uri;
        final String title;
        final String artist;
        final String album;
        final int duration;
        final byte[] artwork;

        Track(String uri, String title, String artist, String album, int duration, byte[] artwork) {
            this.uri = uri;
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.duration = duration;
            this.artwork = artwork;
        }
    }

    static final class Playback {
        final long position;
        final long updatedAt;
        final boolean playing;

        Playback(long position, boolean playing) {
            this(position, playing, SystemClock.elapsedRealtime());
        }

        Playback(long position, boolean playing, long updatedAt) {
            this.position = position;
            this.playing = playing;
            this.updatedAt = updatedAt;
        }

        long positionAt(long now) {
            return playing ? position + Math.max(0, now - updatedAt) : position;
        }
    }
}
