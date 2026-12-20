package com.example.spotifyconnectonlegacy;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.PendingIntent;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.io.File;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/** Keeps the foreground notification connected even while the activity is hidden. */
final class SoloistPlaybackNotification {
    static final String PREVIOUS = "skip_prev";
    static final String NEXT = "skip_next";
    static final String PLAY = "play";
    static final String PAUSE = "pause";

    private final SpotifyConnectService service;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final OkHttpClient client = Build.VERSION.SDK_INT >= 9
            ? new OkHttpClient.Builder().pingInterval(30, TimeUnit.SECONDS).build() : null;
    private final Runnable reconnect = this::connect;
    private final Api21Media media;
    private File portFile;
    private WebSocket socket;
    private boolean connected;
    private boolean activeDevice;
    private volatile boolean activePlayback;
    private int restoringVolume = -1;
    private long volumeRestoreDeadline;
    private long reconnectDelayMs = 750L;
    private volatile boolean playing;
    private volatile boolean sessionAuthenticated;
    private String title = "";
    private String artist = "";
    private String albumName = "";
    private String artworkUrl = "";
    private Bitmap artwork;
    private ArtworkRequest artworkCall;
    private Bitmap previousIcon;
    private Bitmap nextIcon;
    private Bitmap playGlyph;
    private Bitmap pauseGlyph;

    SoloistPlaybackNotification(SpotifyConnectService service) {
        this.service = service;
        media = Build.VERSION.SDK_INT >= 21 ? new Api21Media() : null;
    }

    boolean isPlaying() {
        return playing;
    }

    boolean hasActivePlayback() {
        return activePlayback;
    }

    boolean wasAuthenticated() {
        return sessionAuthenticated;
    }

    void start(File dataDir) {
        main.post(() -> {
            if (!service.isReceiverRunning()) return;
            sessionAuthenticated = false;
            portFile = new File(dataDir, "ws.port");
            reconnectDelayMs = 750L;
            connect();
        });
    }

    void stop() {
        main.post(() -> {
            portFile = null;
            main.removeCallbacks(reconnect);
            if (socket != null) socket.cancel();
            socket = null;
            if (artworkCall != null) artworkCall.stop();
            artworkCall = null;
            connected = false;
            activeDevice = false;
            activePlayback = false;
            restoringVolume = -1;
            playing = false;
            title = artist = albumName = artworkUrl = "";
            artwork = null;
            if (media != null) media.release();
        });
    }

    boolean send(String command) {
        return connected && socket != null && service.isReceiverRunning()
                && socket.send("{\"type\":\"command\",\"command\":\"" + command + "\"}");
    }

    private void connect() {
        if (client == null || portFile == null || socket != null || !service.isReceiverRunning()) return;
        int port;
        try {
            port = Integer.parseInt(SoloistMainActivity.readSmallFile(portFile).trim());
        } catch (Exception ignored) {
            scheduleReconnect();
            return;
        }
        if (port < 1 || port > 65535) {
            scheduleReconnect();
            return;
        }
        Request request = new Request.Builder().url("ws://127.0.0.1:" + port).build();
        socket = client.newWebSocket(request, new WebSocketListener() {
            @Override public void onOpen(WebSocket connection, Response response) {
                main.post(() -> {
                    if (!isCurrent(connection)) return;
                    connected = true;
                    reconnectDelayMs = 1000L;
                    send("get_auth_state");
                    service.refreshPlaybackNotification();
                });
            }

            @Override public void onMessage(WebSocket connection, String text) {
                main.post(() -> {
                    if (!isCurrent(connection)) return;
                    try {
                        handleEvent(new JSONObject(text));
                    } catch (org.json.JSONException ignored) { }
                });
            }

            @Override public void onClosing(WebSocket connection, int code, String reason) {
                connection.close(code, "");
                disconnected(connection);
            }

            @Override public void onClosed(WebSocket connection, int code, String reason) {
                disconnected(connection);
            }

            @Override public void onFailure(WebSocket connection, Throwable error, Response response) {
                disconnected(connection);
            }
        });
    }

    private boolean isCurrent(WebSocket connection) {
        return socket == connection && service.isReceiverRunning();
    }

    private void disconnected(WebSocket connection) {
        main.post(() -> {
            if (!isCurrent(connection)) return;
            socket = null;
            connected = false;
            activePlayback = false;
            service.refreshPlaybackNotification();
            scheduleReconnect();
        });
    }

    private void scheduleReconnect() {
        main.removeCallbacks(reconnect);
        main.postDelayed(reconnect, reconnectDelayMs);
        reconnectDelayMs = Math.min(15000L, reconnectDelayMs * 2);
    }

    private void updateConnectVolume(JSONObject event, String type) {
        if ("auth_state".equals(type) && !event.optBoolean("logged_in")) {
            activeDevice = false;
            restoringVolume = -1;
            return;
        }
        boolean snapshot = "playback_state".equals(type);
        if (event.has("is_active") && (snapshot || "auth_state".equals(type)
                || "device_changed".equals(type))) {
            boolean active = event.optBoolean("is_active");
            if (!active) {
                activeDevice = false;
                restoringVolume = -1;
                return;
            }
            if (!activeDevice) {
                int saved = service.savedSpotifyVolume();
                if (saved >= 0 && event.optInt("volume", -1) != saved) {
                    if (!socket.send("{\"type\":\"command\",\"command\":\"set_volume\",\"volume\":" + saved + "}")) {
                        return;
                    }
                    restoringVolume = saved;
                    volumeRestoreDeadline = android.os.SystemClock.elapsedRealtime() + 2000L;
                }
                activeDevice = true;
            }
        }

        if (!activeDevice || (!snapshot && !"volume_changed".equals(type))) return;
        int volume = event.optInt("volume", -1);
        if (volume < 0 || volume > 100) return;
        if (restoringVolume >= 0) {
            // Allow the receiver to settle after a transfer before storing a different volume.
            if (volume != restoringVolume
                    && android.os.SystemClock.elapsedRealtime() < volumeRestoreDeadline) return;
            restoringVolume = -1;
        }
        service.rememberSpotifyVolume(volume);
    }

    private void handleEvent(JSONObject event) {
        String type = event.optString("type");
        updateConnectVolume(event, type);
        if (!activeDevice) activePlayback = false;
        switch (type) {
            case "auth_state":
                if (event.optBoolean("logged_in")) {
                    sessionAuthenticated = true;
                    service.soloistAuthenticated();
                    send("get_state");
                } else {
                    title = artist = albumName = "";
                    playing = false;
                    updateArtwork("");
                }
                break;
            case "playback_state":
            case "track_changed":
            case "playback_changed":
                String state = event.optString("status");
                if (state.length() != 0) {
                    playing = "playing".equals(state);
                    activePlayback = connected && activeDevice && playing;
                }
                if (!"playback_changed".equals(type)) updateTrack(event.optJSONObject("item"));
                break;
            default:
                return;
        }
        service.refreshPlaybackNotification();
    }

    private static JSONObject child(JSONObject object, String key) {
        return object == null ? null : object.optJSONObject(key);
    }

    private static String nameOf(JSONObject decorations) {
        JSONObject identity = child(decorations, "identity");
        return identity == null ? "" : identity.optString("name");
    }

    private void updateTrack(JSONObject item) {
        JSONObject decorations = child(item, "decorations");
        JSONObject album = child(child(child(decorations, "parent"), "entity"), "decorations");
        JSONObject visual = child(decorations, "visual_identity");
        JSONObject albumVisual = child(album, "visual_identity");
        title = nameOf(decorations);
        artist = SoloistMainActivity.trackArtists(item, decorations);
        albumName = nameOf(album);
        String cover = SoloistMainActivity.selectBestCover(visual == null ? null : visual.optJSONArray("cover"));
        if (cover.length() == 0 && albumVisual != null) {
            cover = SoloistMainActivity.selectBestCover(albumVisual.optJSONArray("cover"));
        }
        updateArtwork(cover);
    }

    private void updateArtwork(String url) {
        if (url.equals(artworkUrl)) return;
        artworkUrl = url;
        artwork = null;
        if (artworkCall != null) artworkCall.stop();
        artworkCall = null;
        if (!url.startsWith("https://")) return;
        artworkCall = ArtworkRequest.start(service, url, 2, (image, error) -> {
            if (!url.equals(artworkUrl) || image == null || !service.isReceiverRunning()) return;
            artwork = image;
            service.refreshPlaybackNotification();
        });
    }

    Notification makeLegacyNotification(PendingIntent open) {
        Notification notification = new Notification(android.R.drawable.ic_media_play, null, 0);
        notification.flags |= Notification.FLAG_ONGOING_EVENT | Notification.FLAG_ONLY_ALERT_ONCE;
        notification.contentIntent = open;
        android.content.res.Resources strings = AppLanguage.resources(service);
        RemoteViews views = new RemoteViews(service.getPackageName(), R.layout.notification_playback);
        views.setTextViewText(R.id.notification_track,
                title.length() == 0 ? strings.getString(R.string.app_name) : title);
        views.setTextViewText(R.id.notification_details,
                artist.length() == 0 ? strings.getString(R.string.connect_waiting) : artist);
        views.setViewVisibility(R.id.notification_previous, android.view.View.GONE);
        views.setViewVisibility(R.id.notification_toggle, android.view.View.GONE);
        views.setViewVisibility(R.id.notification_next, android.view.View.GONE);
        notification.contentView = views;
        return notification;
    }

    @TargetApi(11)
    void apply(Notification.Builder builder, PendingIntent open) {
        android.content.res.Resources strings = AppLanguage.resources(service);
        String displayTitle = title.length() == 0 ? "Spotify Connect on Legacy" : title;
        String details = artist.length() == 0 ? albumName : albumName.length() == 0 ? artist : artist + " · " + albumName;
        if (details.length() == 0) details = strings.getString(R.string.connect_waiting);
        builder.setContentTitle(displayTitle).setContentText(details).setLargeIcon(artwork);
        if (!connected) {
            if (media != null) media.release();
            return;
        }

        PendingIntent previous = service.playbackAction(PREVIOUS);
        PendingIntent next = service.playbackAction(NEXT);
        PendingIntent toggle = service.playbackAction(playing ? PAUSE : PLAY);
        int playIcon = playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play;
        String playLabel = playing ? strings.getString(R.string.pause) : strings.getString(R.string.play);
        if (media != null) {
            media.apply(builder, open, previous, toggle, next, playIcon, playLabel, strings);
        }
        if (Build.VERSION.SDK_INT < 31) {
            if (previousIcon == null) {
                previousIcon = PlaybackIcons.load(service, R.drawable.transport_previous, 20);
                nextIcon = PlaybackIcons.load(service, R.drawable.transport_next, 20);
                playGlyph = PlaybackIcons.load(service, R.drawable.transport_play, 30);
                pauseGlyph = PlaybackIcons.load(service, R.drawable.transport_pause, 30);
            }
            RemoteViews views = new RemoteViews(service.getPackageName(), R.layout.notification_playback);
            views.setTextViewText(R.id.notification_track, displayTitle);
            views.setTextViewText(R.id.notification_details, details);
            if (artwork != null) views.setImageViewBitmap(R.id.notification_artwork, artwork);
            views.setImageViewBitmap(R.id.notification_previous, previousIcon);
            views.setImageViewBitmap(R.id.notification_toggle, playing ? pauseGlyph : playGlyph);
            views.setImageViewBitmap(R.id.notification_next, nextIcon);
            views.setCharSequence(R.id.notification_previous, "setContentDescription",
                    strings.getString(R.string.previous_track));
            views.setCharSequence(R.id.notification_toggle, "setContentDescription", playLabel);
            views.setCharSequence(R.id.notification_next, "setContentDescription",
                    strings.getString(R.string.next_track));
            views.setOnClickPendingIntent(R.id.notification_track_info, open);
            views.setOnClickPendingIntent(R.id.notification_previous, previous);
            views.setOnClickPendingIntent(R.id.notification_toggle, toggle);
            views.setOnClickPendingIntent(R.id.notification_next, next);
            builder.setContent(views);
        }
    }

    @TargetApi(21)
    private final class Api21Media {
        private MediaSession session;

        void apply(Notification.Builder builder, PendingIntent open, PendingIntent previous,
                   PendingIntent toggle, PendingIntent next, int playIcon, String playLabel,
                   android.content.res.Resources strings) {
            if (session == null) {
                session = new MediaSession(service, "SpotifySoloist");
                session.setSessionActivity(open);
                session.setFlags(MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS
                        | MediaSession.FLAG_HANDLES_MEDIA_BUTTONS);
                session.setCallback(new MediaSession.Callback() {
                    @Override public void onPlay() { send(PLAY); }
                    @Override public void onPause() { send(PAUSE); }
                    @Override public void onSkipToPrevious() { send(PREVIOUS); }
                    @Override public void onSkipToNext() { send(NEXT); }
                }, main);
                session.setActive(true);
            }
            MediaMetadata.Builder metadata = new MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                    .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
                    .putString(MediaMetadata.METADATA_KEY_ALBUM, albumName);
            if (artwork != null) metadata.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork);
            session.setMetadata(metadata.build());
            session.setPlaybackState(new PlaybackState.Builder()
                    .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                            | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                            | PlaybackState.ACTION_SKIP_TO_NEXT)
                    .setState(playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED,
                            PlaybackState.PLAYBACK_POSITION_UNKNOWN, playing ? 1f : 0f)
                    .build());
            builder.setVisibility(Notification.VISIBILITY_PUBLIC);
            if (Build.VERSION.SDK_INT >= 31) {
                builder.addAction(android.R.drawable.ic_media_previous, strings.getString(R.string.previous_track), previous)
                        .addAction(playIcon, playLabel, toggle)
                        .addAction(android.R.drawable.ic_media_next, strings.getString(R.string.next_track), next)
                        .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken())
                                .setShowActionsInCompactView(0, 1, 2));
            } else {
                android.os.Bundle extras = new android.os.Bundle();
                extras.putParcelable(Notification.EXTRA_MEDIA_SESSION, session.getSessionToken());
                builder.setExtras(extras);
            }
        }

        void release() {
            if (session == null) return;
            session.release();
            session = null;
        }
    }
}
