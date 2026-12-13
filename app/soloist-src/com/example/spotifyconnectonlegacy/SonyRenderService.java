package com.example.spotifyconnectonlegacy;

import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;

import com.sonyericsson.musicvisualizer.UXVisualizerCore;

@android.annotation.TargetApi(21)
public final class SonyRenderService extends Service {
    private static final int ART_BYTES = SonyVisualizer.COVER_SIZE * SonyVisualizer.COVER_SIZE * 4;
    private final VisualizerFrameCadence cadence = new VisualizerFrameCadence();
    private final Runnable frame = this::drawFrame;
    private HandlerThread thread;
    private Handler handler;
    private Messenger endpoint;
    private Messenger client;
    private SonyVisualizer.Scene scene;
    private WindowContext window;
    private SonyVisualizer.Track track;
    private SonyVisualizer.Playback playback = new SonyVisualizer.Playback(0, false);
    private byte[] nextArtwork;
    private int preset;
    private int fps = 30;
    private float refresh = 60;
    private int frames;
    private int generation;
    private long lastReport;

    @Override public void onCreate() {
        super.onCreate();
        thread = new HandlerThread("SonyRenderer");
        thread.start();
        handler = new Handler(thread.getLooper(), this::receive);
        endpoint = new Messenger(handler);
    }

    @Override public IBinder onBind(Intent intent) {
        return Build.VERSION.SDK_INT >= 21 ? endpoint.getBinder() : null;
    }

    @Override public boolean onUnbind(Intent intent) {
        handler.post(this::closeSurface);
        return false;
    }

    @Override public void onDestroy() {
        handler.post(() -> {
            closeSurface();
            thread.quit();
        });
        super.onDestroy();
    }

    private boolean receive(Message message) {
        if (message.replyTo == null || !isUniversalCaller(message.sendingUid)) return true;
        boolean currentClient = client != null && client.getBinder().equals(message.replyTo.getBinder());
        if (message.what == SonyRenderClient.CLOSE) {
            if (currentClient) closeSurface();
            return true;
        }
        if (message.what != SonyRenderClient.UPDATE) return true;
        Surface surface = null;
        try {
            Bundle data = message.getData();
            surface = data.getParcelable("surface");
            if (surface != null) {
                closeSurface();
                client = message.replyTo;
                generation = message.arg2;
                if (!UXVisualizerCore.isAvailable()) throw new IllegalStateException("Sony engine unavailable");
                window = new WindowContext(surface);
                surface = null;
                scene = new SonyVisualizer.Scene();
                scene.initialize();
                scene.resize(data.getInt("width"), data.getInt("height"));
                cadence.reset();
            } else if (!currentClient || scene == null || message.arg2 != generation) {
                return true;
            }
            readState(data);
            handler.removeCallbacks(frame);
            handler.post(frame);
        } catch (RuntimeException | LinkageError failure) {
            Log.w("SonyRenderer", "Could not configure the renderer", failure);
            notifyClient(SonyRenderClient.FAILED);
            closeSurface();
        } finally {
            if (surface != null) surface.release();
        }
        return true;
    }

    private boolean isUniversalCaller(int uid) {
        if (uid < 0 || uid == android.os.Process.myUid()) return false;
        PackageManager manager = getPackageManager();
        if (manager.checkSignatures(uid, android.os.Process.myUid()) != PackageManager.SIGNATURE_MATCH) return false;
        String[] packages = manager.getPackagesForUid(uid);
        if (packages == null) return false;
        for (String name : packages) {
            if (SonyRenderClient.UNIVERSAL.equals(name)) return true;
        }
        return false;
    }

    private void readState(Bundle data) {
        if (data.containsKey("art")) {
            byte[] art = data.getByteArray("art");
            if (art != null && art.length == ART_BYTES) {
                track = new SonyVisualizer.Track(data.getString("uri", ""), data.getString("title", ""),
                        data.getString("artist", ""), data.getString("album", ""), data.getInt("duration"), art);
            }
        }
        if (data.containsKey("next")) {
            byte[] next = data.getByteArray("next");
            nextArtwork = next != null && next.length == ART_BYTES ? next : null;
        }
        playback = new SonyVisualizer.Playback(data.getLong("position"), data.getBoolean("playing"),
                data.getLong("updatedAt"));
        preset = Math.max(0, Math.min(7, data.getInt("preset")));
        fps = Math.max(1, Math.min(30, data.getInt("fps")));
        refresh = data.getFloat("refresh");
    }

    private void drawFrame() {
        if (scene == null) return;
        long started = System.nanoTime();
        try {
            boolean drawn = scene.draw(track, playback, preset, nextArtwork);
            if (!EGL14.eglSwapBuffers(window.display, window.surface)) {
                notifyClient(SonyRenderClient.FAILED);
                closeSurface();
                return;
            }
            if (drawn) frames++;
            long now = SystemClock.uptimeMillis();
            if (now - lastReport >= 1000L) {
                lastReport = now;
                if (!notifyClient(SonyRenderClient.FRAMES)) {
                    closeSurface();
                    return;
                }
            }
            handler.postDelayed(frame, SonyVisualizer.frameDelay(cadence, fps, refresh, started, playback.playing));
        } catch (RuntimeException | LinkageError failure) {
            Log.w("SonyRenderer", "Could not render the Sony effect", failure);
            notifyClient(SonyRenderClient.FAILED);
            closeSurface();
        }
    }

    private boolean notifyClient(int event) {
        if (client == null) return false;
        try {
            client.send(Message.obtain(null, event, frames, generation));
            return true;
        } catch (RemoteException disconnected) {
            return false;
        }
    }

    private void closeSurface() {
        handler.removeCallbacks(frame);
        if (scene != null) {
            scene.shutdown();
            scene = null;
        }
        if (window != null) {
            window.close();
            window = null;
        }
        client = null;
        track = null;
        nextArtwork = null;
        frames = 0;
        lastReport = 0;
    }

    private static final class WindowContext {
        final Surface target;
        EGLDisplay display = EGL14.EGL_NO_DISPLAY;
        EGLContext context = EGL14.EGL_NO_CONTEXT;
        EGLSurface surface = EGL14.EGL_NO_SURFACE;

        WindowContext(Surface target) {
            this.target = target;
            try {
                display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
                int[] version = new int[2];
                if (display == EGL14.EGL_NO_DISPLAY || !EGL14.eglInitialize(display, version, 0, version, 1)) {
                    throw new IllegalStateException("Could not initialize EGL");
                }
                EGLConfig[] configs = new EGLConfig[1];
                int[] count = new int[1];
                int[] format = {EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8,
                        EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_DEPTH_SIZE, 16, EGL14.EGL_SURFACE_TYPE,
                        EGL14.EGL_WINDOW_BIT, EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_NONE};
                if (!EGL14.eglChooseConfig(display, format, 0, configs, 0, 1, count, 0) || count[0] == 0) {
                    throw new IllegalStateException("Could not choose an EGL config");
                }
                context = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT,
                        new int[] {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0);
                if (context == EGL14.EGL_NO_CONTEXT) throw new IllegalStateException("Could not create EGL context");
                surface = EGL14.eglCreateWindowSurface(display, configs[0], target,
                        new int[] {EGL14.EGL_NONE}, 0);
                if (surface == EGL14.EGL_NO_SURFACE || !EGL14.eglMakeCurrent(display, surface, surface, context)) {
                    throw new IllegalStateException("Could not make the dock surface current");
                }
            } catch (RuntimeException error) {
                closeEgl();
                throw error;
            }
        }

        void close() {
            closeEgl();
            target.release();
        }

        private void closeEgl() {
            if (display == EGL14.EGL_NO_DISPLAY) return;
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface);
            if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context);
            EGL14.eglTerminate(display);
            EGL14.eglReleaseThread();
        }
    }
}
