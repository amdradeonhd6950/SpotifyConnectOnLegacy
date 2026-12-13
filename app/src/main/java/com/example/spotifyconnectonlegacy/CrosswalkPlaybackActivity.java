package com.example.spotifyconnectonlegacy;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.xwalk.core.XWalkActivity;
import org.xwalk.core.XWalkView;

/**
 * Experimental embedded Chromium path for testing Web Playback on legacy Android.
 * Crosswalk bundles its own Chromium engine; it does not install OS TLS or DRM
 * components, so EME/Widevine availability must still be checked on-device.
 */
public final class CrosswalkPlaybackActivity extends XWalkActivity {
    public static final String EXTRA_PAGE_URL =
            "com.example.spotifyconnectonlegacy.extra.PAGE_URL";

    private FrameLayout container;
    private TextView status;
    private XWalkView crosswalkView;
    private String pageUrl;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        pageUrl = getIntent().getStringExtra(EXTRA_PAGE_URL);
        if (pageUrl == null || pageUrl.length() == 0) {
            pageUrl = "https://open.spotify.com/";
        }

        container = new FrameLayout(this);
        status = new TextView(this);
        status.setText("Crosswalk Chromium 49을 준비하고 Spotify Web Player를 여는 중…");
        status.setTextColor(0xffffffff);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        container.addView(status, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(container);
    }

    @Override
    public void onXWalkReady() {
        crosswalkView = new XWalkView(this, this);
        container.removeAllViews();
        container.addView(crosswalkView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        if (pageUrl == null || pageUrl.length() == 0) {
            status = new TextView(this);
            status.setText("플레이어 URL을 받지 못했습니다. 앱의 이전 화면에서 다시 시작하세요.");
            status.setTextColor(0xffffffff);
            status.setGravity(Gravity.CENTER);
            container.addView(status);
            return;
        }
        crosswalkView.load(pageUrl, null);
    }

    @Override
    protected void onDestroy() {
        if (crosswalkView != null) {
            crosswalkView.onDestroy();
            crosswalkView = null;
        }
        super.onDestroy();
    }
}
