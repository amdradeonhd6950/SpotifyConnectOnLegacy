package com.example.spotifyconnectonlegacy;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

final class SonyRenderClient extends SurfaceView implements SurfaceHolder.Callback, ServiceConnection {
    static final String UNIVERSAL = "com.example.spotifyconnectonlegacy";
    static final String LEGACY = UNIVERSAL + ".legacy32";
    static final String PERMISSION = UNIVERSAL + ".permission.RENDER_SONY";
    static final int UPDATE = 1;
    static final int CLOSE = 2;
    static final int FRAMES = 3;
    static final int FAILED = 4;
    private static final ComponentName SERVICE = new ComponentName(LEGACY, SonyRenderService.class.getName());

    private final Handler main = new Handler(Looper.getMainLooper());
    private final int rendererUid;
    private final Messenger callbacks = new Messenger(new Handler(Looper.getMainLooper(), this::receive));
    private Messenger service;
    private final Runnable flush = this::send;
    private SonyVisualizer.Track track;
    private SonyVisualizer.Track sentTrack;
    private SonyVisualizer.Playback playback = new SonyVisualizer.Playback(0, false);
    private byte[] nextArtwork;
    private byte[] sentNextArtwork;
    private long frameBase;
    private int remoteFrames;
    private int generation;
    private int width;
    private int height;
    private int preset;
    private int fps = 30;
    private float refresh = 60;
    private boolean attachSurface;
    private boolean bound;
    private boolean closed;

    static boolean isAvailable(Context context) {
        if (Build.VERSION.SDK_INT < 21 || !UNIVERSAL.equals(context.getPackageName())) return false;
        PackageManager packageManager = context.getPackageManager();
        try {
            android.content.pm.ServiceInfo renderer = packageManager.getServiceInfo(SERVICE, 0);
            return renderer.enabled && renderer.exported && PERMISSION.equals(renderer.permission)
                    && packageManager.checkSignatures(UNIVERSAL, LEGACY) == PackageManager.SIGNATURE_MATCH
                    && packageManager.checkPermission(PERMISSION, UNIVERSAL) == PackageManager.PERMISSION_GRANTED;
        } catch (PackageManager.NameNotFoundException missing) {
            return false;
        }
    }

    SonyRenderClient(Context context) {
        super(context);
        int uid = -1;
        try {
            uid = context.getPackageManager().getApplicationInfo(LEGACY, 0).uid;
        } catch (PackageManager.NameNotFoundException removed) {
            // The companion may have been removed between opening the menu and creating the view.
        }
        rendererUid = uid;
        getHolder().addCallback(this);
    }

    void update(SonyVisualizer.Track track, SonyVisualizer.Playback playback, byte[] nextArtwork,
            int preset, int fps, float refresh) {
        this.track = track;
        this.playback = playback;
        this.nextArtwork = nextArtwork;
        this.preset = preset;
        this.fps = fps;
        this.refresh = refresh;
        scheduleSend();
    }

    long renderedFrames() {
        return frameBase + remoteFrames;
    }

    @Override public void surfaceCreated(SurfaceHolder holder) { }

    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (closed) return;
        this.width = width;
        this.height = height;
        attachSurface = true;
        if (!bound) {
            try {
                bound = getContext().bindService(new Intent().setComponent(SERVICE), this, Context.BIND_AUTO_CREATE);
            } catch (SecurityException denied) {
                bound = false;
            }
            if (!bound) showUnavailable();
        }
        scheduleSend();
    }

    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        detach();
    }

    @Override public void onServiceConnected(ComponentName name, IBinder binder) {
        if (!bound || closed) return;
        service = new Messenger(binder);
        attachSurface = true;
        scheduleSend();
    }

    @Override public void onServiceDisconnected(ComponentName name) {
        detach();
        if (!closed) showUnavailable();
    }

    @Override public void onBindingDied(ComponentName name) {
        detach();
        if (!closed) showUnavailable();
    }

    @Override public void onNullBinding(ComponentName name) {
        detach();
        if (!closed) showUnavailable();
    }

    private boolean receive(Message message) {
        if (Build.VERSION.SDK_INT < 21 || !bound || closed
                || message.sendingUid != rendererUid || message.arg2 != generation) return true;
        if (message.what == FRAMES) remoteFrames = Math.max(remoteFrames, message.arg1);
        if (message.what == FAILED) {
            detach();
            showUnavailable();
        }
        return true;
    }

    private void scheduleSend() {
        main.removeCallbacks(flush);
        if (!closed && service != null) main.post(flush);
    }

    private void send() {
        if (closed || service == null || !getHolder().getSurface().isValid()) return;
        Bundle state = new Bundle();
        if (attachSurface) {
            frameBase += remoteFrames;
            remoteFrames = 0;
            generation++;
            state.putParcelable("surface", getHolder().getSurface());
        }
        state.putInt("width", width);
        state.putInt("height", height);
        state.putInt("preset", preset);
        state.putInt("fps", fps);
        state.putFloat("refresh", refresh);
        state.putLong("position", playback.position);
        state.putLong("updatedAt", playback.updatedAt);
        state.putBoolean("playing", playback.playing);
        if (track != null && (attachSurface || track != sentTrack)) {
            state.putString("uri", track.uri);
            state.putString("title", track.title);
            state.putString("artist", track.artist);
            state.putString("album", track.album);
            state.putInt("duration", track.duration);
            state.putByteArray("art", track.artwork);
        }
        if (attachSurface || nextArtwork != sentNextArtwork) state.putByteArray("next", nextArtwork);
        Message update = Message.obtain(null, UPDATE, 0, generation);
        update.replyTo = callbacks;
        update.setData(state);
        try {
            service.send(update);
            attachSurface = false;
            sentTrack = track;
            sentNextArtwork = nextArtwork;
        } catch (RemoteException disconnected) {
            service = null;
        }
    }

    private void detach() {
        main.removeCallbacks(flush);
        if (service != null) {
            Message stop = Message.obtain(null, CLOSE);
            stop.replyTo = callbacks;
            try {
                service.send(stop);
            } catch (RemoteException disconnected) {
                // The renderer process has already released the surface.
            }
        }
        service = null;
        frameBase += remoteFrames;
        remoteFrames = 0;
        if (bound) {
            getContext().unbindService(this);
            bound = false;
        }
    }

    void close() {
        closed = true;
        getHolder().removeCallback(this);
        detach();
    }

    private void showUnavailable() {
        Toast.makeText(getContext(), "Sony 렌더러에 연결할 수 없습니다. 같은 서명의 최신 Legacy32 앱을 확인하세요.",
                Toast.LENGTH_SHORT).show();
    }
}
