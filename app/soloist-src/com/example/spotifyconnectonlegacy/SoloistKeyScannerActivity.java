package com.example.spotifyconnectonlegacy;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.ReaderException;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SuppressWarnings("deprecation")
@android.annotation.TargetApi(9)
public final class SoloistKeyScannerActivity extends Activity implements SurfaceHolder.Callback {
    static final String EXTRA_KEY = "soloist_key_qr";

    private static final int REQUEST_CAMERA = 1;
    private static final int TARGET_PREVIEW_PIXELS = 960 * 540;
    private static final int SCAN_INTERVAL_MS = 300;
    private static final int MAX_KEY_LENGTH = 4096;
    private static final String STATE_CAMERA_DENIED = "camera_denied";
    private android.content.res.Resources languageResources;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService decoder = Executors.newSingleThreadExecutor();
    private final Runnable refocus = this::refocusCamera;

    private FrameLayout previewFrame;
    private SurfaceView preview;
    private View guide;
    private TextView status;
    private Button action;
    private Camera camera;
    private int previewWidth;
    private int previewHeight;
    private int rotation;
    private boolean manualFocus;
    private boolean resumed;
    private boolean cameraDenied;
    private long nextScanTime;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        languageResources = AppLanguage.resources(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        cameraDenied = state != null && state.getBoolean(STATE_CAMERA_DENIED);
        buildScreen();
        if (state == null && Build.VERSION.SDK_INT >= 23 && !hasCameraPermission()
                && !shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            requestCameraPermission();
        }
    }

    private void buildScreen() {
        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(0xFF121212);
        if (Build.VERSION.SDK_INT >= 14) screen.setFitsSystemWindows(true);

        TextView title = new TextView(this);
        title.setText(languageResources.getString(R.string.qr_title));
        title.setTextSize(20);
        title.setTextColor(0xFFFFFFFF);
        title.setPadding(dp(20), dp(14), dp(20), dp(14));
        screen.addView(title);

        previewFrame = new FrameLayout(this);
        previewFrame.setBackgroundColor(0xFF000000);
        screen.addView(previewFrame, new LinearLayout.LayoutParams(-1, 0, 1f));

        preview = new SurfaceView(this);
        preview.getHolder().addCallback(this);
        previewFrame.addView(preview, centered(-1, -1));
        if (Build.VERSION.SDK_INT >= 11) {
            previewFrame.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop,
                    oldRight, oldBottom) -> updatePreviewLayout());
        }

        guide = new View(this);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(0x00000000);
        frame.setCornerRadius(dp(10));
        frame.setStroke(dp(2), 0xFF1ED760);
        guide.setBackgroundDrawable(frame);
        guide.setVisibility(View.GONE);
        previewFrame.addView(guide, centered(1, 1));

        status = new TextView(this);
        status.setTextSize(15);
        status.setTextColor(0xFFEEEEEE);
        status.setPadding(dp(16), dp(12), dp(16), dp(8));
        screen.addView(status);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setGravity(Gravity.RIGHT);
        buttons.setPadding(dp(10), 0, dp(10), dp(8));
        screen.addView(buttons);

        action = new Button(this);
        action.setVisibility(View.GONE);
        buttons.addView(action);

        Button cancel = new Button(this);
        cancel.setText(languageResources.getString(R.string.cancel));
        cancel.setOnClickListener(v -> finish());
        buttons.addView(cancel);

        AppFont.apply(screen, AppFont.current(this));
        setContentView(screen);
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        if (hasCameraPermission()) startCamera();
        else showPermissionControls();
    }

    @Override protected void onPause() {
        resumed = false;
        stopCamera();
        super.onPause();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean(STATE_CAMERA_DENIED, cameraDenied);
        super.onSaveInstanceState(state);
    }

    @Override protected void onDestroy() {
        decoder.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private boolean hasCameraPermission() {
        return checkCallingOrSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[] {Manifest.permission.CAMERA}, REQUEST_CAMERA);
        }
    }

    @android.annotation.TargetApi(23)
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_CAMERA || grantResults.length == 0) return;
        if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            cameraDenied = false;
            startCamera();
        } else {
            cameraDenied = !shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
            showPermissionControls();
        }
    }

    private void showPermissionControls() {
        status.setText(languageResources.getString(R.string.qr_permission));
        if (cameraDenied) {
            showAction(languageResources.getString(R.string.open_app_settings), () -> startActivity(
                    new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", getPackageName(), null))));
        } else {
            showAction(languageResources.getString(R.string.allow_camera), this::requestCameraPermission);
        }
    }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        startCamera();
    }

    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) { }

    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        stopCamera();
    }

    private void startCamera() {
        if (!resumed || isFinishing() || camera != null || !hasCameraPermission()
                || !preview.getHolder().getSurface().isValid()) return;

        try {
            Camera.CameraInfo info = new Camera.CameraInfo();
            int count = Camera.getNumberOfCameras();
            if (count == 0) {
                status.setText(languageResources.getString(R.string.camera_unavailable));
                action.setVisibility(View.GONE);
                return;
            }
            int cameraId = 0;
            for (int id = 0; id < count; id++) {
                Camera.getCameraInfo(id, info);
                if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) {
                    cameraId = id;
                    break;
                }
            }
            Camera.getCameraInfo(cameraId, info);
            camera = Camera.open(cameraId);
            Camera.Parameters parameters = camera.getParameters();
            Camera.Size size = choosePreviewSize(parameters);
            parameters.setPreviewSize(size.width, size.height);
            parameters.setPreviewFormat(ImageFormat.NV21);

            List<String> focusModes = parameters.getSupportedFocusModes();
            manualFocus = false;
            if (Build.VERSION.SDK_INT >= 14 && focusModes != null
                    && focusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE)) {
                parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
            } else if (focusModes != null && focusModes.contains(Camera.Parameters.FOCUS_MODE_AUTO)) {
                parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_AUTO);
                manualFocus = true;
            }
            camera.setParameters(parameters);

            size = camera.getParameters().getPreviewSize();
            previewWidth = size.width;
            previewHeight = size.height;
            rotation = displayOrientation(info);
            camera.setDisplayOrientation(rotation);
            updatePreviewLayout();
            camera.setPreviewDisplay(preview.getHolder());
            camera.setErrorCallback((error, source) -> {
                if (camera == source) showCameraError();
            });
            camera.setPreviewCallbackWithBuffer(this::onPreviewFrame);
            camera.addCallbackBuffer(new byte[previewWidth * previewHeight * 3 / 2]);
            nextScanTime = 0;
            camera.startPreview();
            preview.setKeepScreenOn(true);
            status.setText(languageResources.getString(R.string.qr_hint));
            guide.setVisibility(View.VISIBLE);
            action.setVisibility(View.GONE);
            if (manualFocus) mainHandler.postDelayed(refocus, 350);
        } catch (RuntimeException | IOException cameraError) {
            showCameraError();
        }
    }

    private static Camera.Size choosePreviewSize(Camera.Parameters parameters) {
        Camera.Size best = parameters.getPreviewSize();
        List<Camera.Size> sizes = parameters.getSupportedPreviewSizes();
        if (sizes == null) return best;
        for (Camera.Size size : sizes) {
            if (Math.abs(size.width * size.height - TARGET_PREVIEW_PIXELS)
                    < Math.abs(best.width * best.height - TARGET_PREVIEW_PIXELS)) {
                best = size;
            }
        }
        return best;
    }

    private int displayOrientation(Camera.CameraInfo info) {
        int degrees;
        switch (getWindowManager().getDefaultDisplay().getRotation()) {
            case Surface.ROTATION_90: degrees = 90; break;
            case Surface.ROTATION_180: degrees = 180; break;
            case Surface.ROTATION_270: degrees = 270; break;
            default: degrees = 0;
        }
        if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            return (360 - (info.orientation + degrees) % 360) % 360;
        }
        return (info.orientation - degrees + 360) % 360;
    }

    private void updatePreviewLayout() {
        if (previewWidth == 0 || previewFrame.getWidth() == 0 || previewFrame.getHeight() == 0) return;
        boolean sideways = rotation == 90 || rotation == 270;
        int width = sideways ? previewHeight : previewWidth;
        int height = sideways ? previewWidth : previewHeight;
        float scale = Math.min(previewFrame.getWidth() / (float) width,
                previewFrame.getHeight() / (float) height);
        int scaledWidth = Math.max(1, Math.round(width * scale));
        int scaledHeight = Math.max(1, Math.round(height * scale));
        resize(preview, scaledWidth, scaledHeight);
        int side = Math.max(1, Math.round(Math.min(scaledWidth, scaledHeight) * 0.86f));
        resize(guide, side, side);
    }

    private static void resize(View view, int width, int height) {
        if (view.getLayoutParams().width != width || view.getLayoutParams().height != height) {
            view.setLayoutParams(centered(width, height));
        }
    }

    private static FrameLayout.LayoutParams centered(int width, int height) {
        return new FrameLayout.LayoutParams(width, height, Gravity.CENTER);
    }

    private void refocusCamera() {
        Camera source = camera;
        if (source == null || !manualFocus) return;
        try {
            source.cancelAutoFocus();
            source.autoFocus((success, focused) -> {
                if (camera == focused) mainHandler.postDelayed(refocus, 1500);
            });
        } catch (RuntimeException focusError) {
            if (camera == source) mainHandler.postDelayed(refocus, 1500);
        }
    }

    private void onPreviewFrame(byte[] data, Camera source) {
        if (camera != source || data == null) return;
        long now = SystemClock.elapsedRealtime();
        if (now < nextScanTime) {
            returnPreviewBuffer(source, data);
            return;
        }
        nextScanTime = now + SCAN_INTERVAL_MS;
        int width = previewWidth;
        int height = previewHeight;
        decoder.execute(() -> {
            String decoded = decodeQr(data, width, height);
            mainHandler.post(() -> scanCompleted(source, data, decoded));
        });
    }

    private static String decodeQr(byte[] data, int width, int height) {
        if (data.length < width * height) return null;
        int side = Math.round(Math.min(width, height) * 0.86f);
        PlanarYUVLuminanceSource image = new PlanarYUVLuminanceSource(data, width, height,
                (width - side) / 2, (height - side) / 2, side, side, false);
        try {
            return new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(image))).getText();
        } catch (ReaderException unreadable) {
            return null;
        }
    }

    private void scanCompleted(Camera source, byte[] buffer, String decoded) {
        if (camera != source || isFinishing()) return;
        if (decoded != null) {
            String key = decoded.trim();
            if (isKeyText(key)) {
                setResult(RESULT_OK, new Intent().putExtra(EXTRA_KEY, key));
                stopCamera();
                finish();
                return;
            }
            status.setText(languageResources.getString(R.string.qr_single_line));
        }
        returnPreviewBuffer(source, buffer);
    }

    private static boolean isKeyText(String key) {
        if (key.length() == 0 || key.length() > MAX_KEY_LENGTH || key.contains("://")) return false;
        for (int index = 0; index < key.length(); index++) {
            char character = key.charAt(index);
            if (character <= ' ' || character > '~') return false;
        }
        return true;
    }

    private void returnPreviewBuffer(Camera source, byte[] buffer) {
        try {
            source.addCallbackBuffer(buffer);
        } catch (RuntimeException previewError) {
            if (camera == source) showCameraError();
        }
    }

    private void showAction(String label, Runnable callback) {
        action.setText(label);
        action.setOnClickListener(v -> callback.run());
        action.setVisibility(View.VISIBLE);
    }

    private void showCameraError() {
        stopCamera();
        status.setText(languageResources.getString(R.string.camera_error));
        showAction(languageResources.getString(R.string.retry), this::startCamera);
    }

    private void stopCamera() {
        mainHandler.removeCallbacks(refocus);
        if (camera == null) return;
        Camera source = camera;
        camera = null;
        preview.setKeepScreenOn(false);
        guide.setVisibility(View.GONE);
        try {
            source.setPreviewCallbackWithBuffer(null);
            source.stopPreview();
        } catch (RuntimeException ignored) {
            // A disconnected camera can reject preview calls but still needs to be released.
        }
        try {
            source.release();
        } catch (RuntimeException ignored) {
            // The camera service may already have disconnected.
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
