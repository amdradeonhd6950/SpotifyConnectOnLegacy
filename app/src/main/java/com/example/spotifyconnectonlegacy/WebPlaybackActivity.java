package com.example.spotifyconnectonlegacy;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public final class WebPlaybackActivity extends Activity {
    private ServerSocket server;
    private volatile boolean serving;
    private TextView status;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 32, 24, 24);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        status = new TextView(this);
        status.setTextSize(18);
        status.setText(Build.VERSION.SDK_INT <= 15
                ? "Android 4.0에서는 내장 Crosswalk 엔진으로 Spotify Web Player를 엽니다."
                : "Spotify Web Player를 기기의 기본 브라우저에서 엽니다.");
        Button crosswalk = new Button(this);
        crosswalk.setText("Spotify Web Player 열기");
        crosswalk.setEnabled(Build.VERSION.SDK_INT >= 14);
        Button open = new Button(this);
        open.setText("Web Playback SDK 진단 페이지");
        layout.addView(status, new LinearLayout.LayoutParams(-1, -2));
        layout.addView(crosswalk, new LinearLayout.LayoutParams(-1, -2));
        layout.addView(open, new LinearLayout.LayoutParams(-1, -2));
        setContentView(layout);
        crosswalk.setOnClickListener(v -> openSpotifyHome());
        open.setOnClickListener(v -> openInChrome());
        if (state == null) openSpotifyHome();
    }

    private void openSpotifyHome() {
        // Crosswalk 19 bundles Chromium 49. It is retained only for Android 4.0/API 14-15;
        // newer Android versions use their maintained system browser instead.
        if (Build.VERSION.SDK_INT <= 15) {
            openInCrosswalk();
            return;
        }
        openInBrowser();
    }

    private void openInBrowser() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/"));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
            status.setText("기본 브라우저에서 Spotify Web Player를 열었습니다.");
        } catch (Exception error) {
            status.setText("Spotify Web Player를 열지 못했습니다. 브라우저가 설치되어 있는지 확인하세요: " + error);
        }
    }

    private void openInCrosswalk() {
        try {
            Intent intent = new Intent(this, CrosswalkPlaybackActivity.class);
            intent.putExtra(CrosswalkPlaybackActivity.EXTRA_PAGE_URL, "https://open.spotify.com/");
            startActivity(intent);
        } catch (Exception error) {
            status.setText("Crosswalk에서 Spotify Web Player를 열지 못했습니다: " + error);
        }
    }

    private void openInChrome() {
        try {
            if (server == null || server.isClosed()) startLocalPageServer();
            Uri page = Uri.parse("http://127.0.0.1:" + server.getLocalPort() + "/");
            Intent intent = new Intent(Intent.ACTION_VIEW, page);
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(intent);
            status.setText("Chrome에서 플레이어 페이지를 열었습니다. Chrome에서 Premium OAuth 토큰을 입력하고 연결하세요.");
        } catch (Exception error) {
            status.setText("Chrome 플레이어를 열지 못했습니다: " + error);
        }
    }

    private void startLocalPageServer() throws Exception {
        server = new ServerSocket(0, 4, InetAddress.getByName("127.0.0.1"));
        serving = true;
        final ServerSocket listening = server;
        Thread thread = new Thread(() -> {
            while (serving && !listening.isClosed()) {
                Socket client = null;
                try {
                    client = listening.accept();
                    client.setSoTimeout(5000);
                    InputStream request = client.getInputStream();
                    int previous = 0, current;
                    while ((current = request.read()) != -1) {
                        if (previous == 13 && current == 10) break;
                        previous = current;
                    }
                    InputStream asset = getAssets().open("web-playback/index.html");
                    ByteArrayOutputStream body = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = asset.read(buffer)) != -1) body.write(buffer, 0, count);
                    asset.close();
                    OutputStream output = client.getOutputStream();
                    byte[] content = body.toByteArray();
                    output.write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\n"
                            + "Content-Length: " + content.length + "\r\n"
                            + "Connection: close\r\nCache-Control: no-store\r\n\r\n")
                            .getBytes("US-ASCII"));
                    output.write(content);
                    output.flush();
                } catch (Exception ignored) {
                    if (!serving) break;
                } finally {
                    if (client != null) try { client.close(); } catch (Exception ignored) { }
                }
            }
        }, "SpotifyWebPlaybackLocalServer");
        thread.setDaemon(true);
        thread.start();
    }

    @Override protected void onDestroy() {
        serving = false;
        if (server != null) try { server.close(); } catch (Exception ignored) { }
        super.onDestroy();
    }
}
