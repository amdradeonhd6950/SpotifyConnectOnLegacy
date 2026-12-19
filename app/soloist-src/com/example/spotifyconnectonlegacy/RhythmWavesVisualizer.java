package com.example.spotifyconnectonlegacy;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** OpenGL ES port of the Rhythm and Waves scene in MediaPlayer_9.dll. */
@android.annotation.TargetApi(9)
final class RhythmWavesVisualizer extends GLSurfaceView {
    private static final String TAG = "RhythmWaves";
    private static final String ASSETS = "wmp9-waves/";
    private static final int COLUMNS = 64;
    private static final int ROWS = 38;
    // Adjacent rows share one strip, joined with two degenerate indices.
    private static final int INDEX_COUNT = 2 * (COLUMNS + 1) * ROWS + 2 * (ROWS - 1);
    private static final int METER_WIDTH = 32;
    private static final int METER_BANDS = 29;
    private static final float METER_ATTACK_MS = 13f;
    private static final float METER_RELEASE_MS = 95f;

    private final VisualizerPcm pcm = new VisualizerPcm();
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile boolean closed;
    private final Runnable nextFrame = () -> {
        if (!closed) requestRender();
    };
    private volatile int fps = 30;
    private volatile float refresh = 60f;
    private final AtomicLong renderedFrames = new AtomicLong();

    static boolean isSupported(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ConfigurationInfo configuration = manager == null ? null : manager.getDeviceConfigurationInfo();
        return configuration != null && configuration.reqGlEsVersion >= 0x20000;
    }

    RhythmWavesVisualizer(Context context) {
        super(context);
        setFocusable(false);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 0, 16, 0);
        setRenderer(new Scene());
        setRenderMode(RENDERMODE_WHEN_DIRTY);
        DockVisualizer.startPcmCapture(pcm);
    }

    void setRenderSettings(int fps, float refresh) {
        this.fps = fps;
        this.refresh = refresh;
    }

    long renderedFrames() {
        return renderedFrames.get();
    }

    void close() {
        closed = true;
        main.removeCallbacks(nextFrame);
        DockVisualizer.stopPcmCapture(pcm);
    }

    private final class Scene implements Renderer {
        private final VisualizerFrameCadence cadence = new VisualizerFrameCadence();
        private final Spectrum spectrum = new Spectrum();
        private final float[] meter = new float[METER_BANDS];
        private final ByteBuffer meterPixels = ByteBuffer.allocateDirect(METER_WIDTH);
        private final float[] mediaBounds = new float[4];
        private final float[] microsoftBounds = new float[4];
        private RenderPass water;
        private RenderPass sky;
        private RenderPass logo;
        private int quad;
        private int waterVertices;
        private int waterIndices;
        private int sparkTexture;
        private int meterTexture;
        private int mediaTexture;
        private int microsoftTexture;
        private float aspect;
        private long origin;
        private long lastFrameTime;
        private int audioSequence;
        private float energy;
        private boolean hadAudio;

        @Override public void onSurfaceCreated(GL10 unused, EGLConfig config) {
            GLES20.glClearColor(130f / 255f, 176f / 255f, 230f / 255f, 1f);
            origin = lastFrameTime = SystemClock.uptimeMillis();
            water = null;
            sky = null;
            logo = null;
            try {
                createGeometry();
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
                meterTexture = createTexture(GLES20.GL_NEAREST);
                GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_LUMINANCE, METER_WIDTH, 1,
                        0, GLES20.GL_LUMINANCE, GLES20.GL_UNSIGNED_BYTE, meterPixels);
                sparkTexture = loadTexture("spark.jpg");
                mediaTexture = loadTexture("wm_9_ha.png");
                microsoftTexture = loadTexture("Msft_logo.png");
                sky = new RenderPass("lights");
                water = new RenderPass("water");
                logo = new RenderPass("logo");
            } catch (IOException | IllegalStateException error) {
                Log.e(TAG, "Could not initialize Rhythm and Waves", error);
            }
        }

        @Override public void onSurfaceChanged(GL10 unused, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            // water.vert starts the opaque sheet at y=0.655 with zero displacement.
            // Keep a margin at the horizon, skip sky fragments hidden under the water.
            int skyBottom = (int) (height * 0.32f);
            GLES20.glScissor(0, skyBottom, width, height - skyBottom);
            float surfaceWidth = Math.max(1, width);
            float surfaceHeight = Math.max(1, height);
            aspect = surfaceWidth / surfaceHeight;
            float scale = Math.min(surfaceWidth / 768f, surfaceHeight / 576f);
            mediaBounds[2] = 230f * scale / surfaceWidth;
            mediaBounds[3] = 230f / 510f * 163f * scale / surfaceHeight;
            microsoftBounds[0] = 1f - 120f * scale / surfaceWidth;
            microsoftBounds[1] = 4f * scale / surfaceHeight;
            microsoftBounds[2] = 116f * scale / surfaceWidth;
            microsoftBounds[3] = 116f / 500f * 80f * scale / surfaceHeight;
        }

        @Override public void onDrawFrame(GL10 unused) {
            if (closed) return;
            long started = System.nanoTime();
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            if (water == null || sky == null || logo == null) return;

            long now = SystemClock.uptimeMillis();
            long elapsed = Math.max(1L, now - lastFrameTime);
            lastFrameTime = now;
            boolean playing = pcm.read(now);
            updateAudio(playing, elapsed);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glEnable(GLES20.GL_SCISSOR_TEST);
            sky.begin(quad, meterTexture);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
            sky.end();
            GLES20.glDisable(GLES20.GL_SCISSOR_TEST);

            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            water.begin(waterVertices, sparkTexture);
            GLES20.glUniform1f(water.aspect, aspect);
            GLES20.glUniform1f(water.time, (now - origin) / 1000f);
            GLES20.glUniform1f(water.energy, energy);
            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, waterIndices);
            GLES20.glDrawElements(GLES20.GL_TRIANGLE_STRIP, INDEX_COUNT, GLES20.GL_UNSIGNED_SHORT, 0);
            water.end();
            GLES20.glDisable(GLES20.GL_DEPTH_TEST);

            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            logo.begin(quad, mediaTexture);
            drawLogo(mediaBounds);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, microsoftTexture);
            drawLogo(microsoftBounds);
            logo.end();
            GLES20.glDisable(GLES20.GL_BLEND);
            renderedFrames.incrementAndGet();

            long delayMs = cadence.frameDelayMs(fps, refresh, started, playing);
            main.removeCallbacks(nextFrame);
            if (!closed) main.postDelayed(nextFrame, delayMs);
        }

        private void createGeometry() {
            FloatBuffer sheet = floatBuffer(8);
            sheet.put(-1f).put(0f).put(1f).put(0f).put(-1f).put(1f).put(1f).put(1f);
            ((Buffer) sheet).flip();
            FloatBuffer grid = floatBuffer((COLUMNS + 1) * (ROWS + 1) * 2);
            ShortBuffer indices = ByteBuffer.allocateDirect(INDEX_COUNT * 2)
                    .order(ByteOrder.nativeOrder()).asShortBuffer();
            for (int y = 0; y <= ROWS; y++) {
                for (int x = 0; x <= COLUMNS; x++) {
                    grid.put(x * 2f / COLUMNS - 1f).put(y / (float) ROWS);
                }
            }
            for (int y = 0; y < ROWS; y++) {
                int start = y * (COLUMNS + 1);
                if (y > 0) {
                    indices.put((short) (start + COLUMNS)).put((short) start);
                }
                for (int x = 0; x <= COLUMNS; x++) {
                    indices.put((short) (start + x)).put((short) (start + x + COLUMNS + 1));
                }
            }
            ((Buffer) grid).flip();
            ((Buffer) indices).flip();
            quad = createBuffer(GLES20.GL_ARRAY_BUFFER, sheet, sheet.remaining() * 4);
            waterVertices = createBuffer(GLES20.GL_ARRAY_BUFFER, grid, grid.remaining() * 4);
            waterIndices = createBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indices, indices.remaining() * 2);
        }

        private void drawLogo(float[] rect) {
            GLES20.glUniform4fv(logo.bounds, 1, rect, 0);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        }

        private void updateAudio(boolean playing, long elapsed) {
            if (playing && pcm.sequence() != audioSequence) {
                audioSequence = pcm.sequence();
                spectrum.read(pcm.snapshot());
            } else if (!playing && hadAudio) {
                spectrum.reset();
            }
            float response = Math.min(1f, elapsed / 85f);
            energy += ((playing ? spectrum.energy : 0f) - energy) * response;
            float attack = elapsed / (METER_ATTACK_MS + elapsed);
            float release = elapsed / (METER_RELEASE_MS + elapsed);
            boolean changing = false;
            for (int i = 0; i < METER_BANDS; i++) {
                float delta = spectrum.levels[i] - meter[i];
                float level = meter[i] + delta * (delta > 0f ? attack : release);
                int value = Math.round(level * 255f);
                changing |= (meterPixels.get(i) & 255) != value;
                meterPixels.put(i, (byte) value);
                meter[i] = level;
            }
            if (changing) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, meterTexture);
                GLES20.glTexSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, METER_WIDTH, 1,
                        GLES20.GL_LUMINANCE, GLES20.GL_UNSIGNED_BYTE, meterPixels);
            }
            hadAudio = playing;
        }
    }

    private static int createBuffer(int target, Buffer contents, int bytes) {
        int[] ids = new int[1];
        GLES20.glGenBuffers(1, ids, 0);
        GLES20.glBindBuffer(target, ids[0]);
        GLES20.glBufferData(target, bytes, contents, GLES20.GL_STATIC_DRAW);
        return ids[0];
    }

    private static int createTexture(int filter) {
        int[] ids = new int[1];
        GLES20.glGenTextures(1, ids, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, filter);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, filter);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        return ids[0];
    }

    private int loadTexture(String name) throws IOException {
        Bitmap image;
        try (InputStream input = getContext().getAssets().open(ASSETS + name)) {
            image = BitmapFactory.decodeStream(input);
        }
        if (image == null) throw new IOException("Invalid Rhythm and Waves texture: " + name);
        try {
            int texture = createTexture(GLES20.GL_LINEAR);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, image, 0);
            return texture;
        } finally {
            image.recycle();
        }
    }

    private String readShader(String name) throws IOException {
        try (InputStream input = getContext().getAssets().open(ASSETS + name)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] bytes = new byte[2048];
            int count;
            while ((count = input.read(bytes)) != -1) output.write(bytes, 0, count);
            return output.toString("UTF-8");
        }
    }

    private static FloatBuffer floatBuffer(int size) {
        return ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }

    private static int compileShader(int kind, String source) {
        int shader = GLES20.glCreateShader(kind);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] status = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
        if (status[0] == 0) {
            String message = GLES20.glGetShaderInfoLog(shader);
            GLES20.glDeleteShader(shader);
            throw new IllegalStateException(message);
        }
        return shader;
    }

    private final class RenderPass {
        private final int program;
        private final int position;
        private final int aspect;
        private final int time;
        private final int energy;
        private final int bounds;

        RenderPass(String name) throws IOException {
            String vertexSource = readShader(name + ".vert");
            String fragmentSource = readShader(name + ".frag");
            int vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource);
            try {
                int fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
                try {
                    program = GLES20.glCreateProgram();
                    GLES20.glAttachShader(program, vertex);
                    GLES20.glAttachShader(program, fragment);
                    GLES20.glLinkProgram(program);
                    int[] status = new int[1];
                    GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0);
                    if (status[0] == 0) {
                        String message = GLES20.glGetProgramInfoLog(program);
                        GLES20.glDeleteProgram(program);
                        throw new IllegalStateException(message);
                    }
                } finally {
                    GLES20.glDeleteShader(fragment);
                }
            } finally {
                GLES20.glDeleteShader(vertex);
            }
            position = GLES20.glGetAttribLocation(program, "aGrid");
            aspect = GLES20.glGetUniformLocation(program, "uAspect");
            time = GLES20.glGetUniformLocation(program, "uTime");
            energy = GLES20.glGetUniformLocation(program, "uEnergy");
            bounds = GLES20.glGetUniformLocation(program, "uBounds");
            GLES20.glUseProgram(program);
            GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "uTexture"), 0);
        }

        void begin(int vertices, int texture) {
            GLES20.glUseProgram(program);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture);
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertices);
            GLES20.glEnableVertexAttribArray(position);
            GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 0, 0);
        }

        void end() {
            GLES20.glDisableVertexAttribArray(position);
        }
    }

    private static final class Spectrum {
        private static final int SIZE = VisualizerPcm.WINDOW_SAMPLES;
        private static final int GROUPS = SIZE / 8;

        private final float[] real = new float[SIZE];
        private final float[] imaginary = new float[SIZE];
        private final float[] window = new float[SIZE];
        private final float[] cosine = new float[SIZE / 2];
        private final float[] sine = new float[SIZE / 2];
        private final int[] reversed = new int[SIZE];
        private final float[] peaks = new float[GROUPS];
        private final float[] history = new float[10];
        private final float[] levels = new float[METER_BANDS];
        private int historyPosition;
        private float historySum;
        private float energy;

        Spectrum() {
            for (int i = 0; i < SIZE; i++) {
                reversed[i] = Integer.reverse(i) >>> (32 - Integer.numberOfTrailingZeros(SIZE));
                window[i] = 0.5f - 0.5f * (float) Math.cos(2 * Math.PI * i / (SIZE - 1));
            }
            for (int i = 0; i < SIZE / 2; i++) {
                double angle = -2 * Math.PI * i / SIZE;
                cosine[i] = (float) Math.cos(angle);
                sine[i] = (float) Math.sin(angle);
            }
        }

        void read(byte[] samples) {
            float power = 0f;
            for (int i = 0; i < SIZE; i++) {
                int offset = i * 4;
                float sample = (short) ((samples[offset] & 255) | samples[offset + 1] << 8) / 32768f;
                real[reversed[i]] = sample * window[i];
                imaginary[i] = 0f;
                power += sample * sample;
            }
            transform();

            // The DLL keeps the loudest of four FFT bins and averages ten energy samples.
            float sum = 0f;
            for (int group = 0; group < GROUPS; group++) {
                float highest = 0f;
                for (int bin = Math.max(1, group * 4); bin < group * 4 + 4; bin++) {
                    float re = real[bin];
                    float im = imaginary[bin];
                    highest = Math.max(highest, re * re + im * im);
                }
                float level = Math.min(1f, (float) Math.sqrt(Math.sqrt(highest) * 4f / SIZE));
                peaks[group] = level;
                if (group < GROUPS - 1) sum += level;
            }
            float frameEnergy = Math.min(1f, sum / 106f + (float) Math.sqrt(power / SIZE) * 2.7f);
            historySum += frameEnergy - history[historyPosition];
            history[historyPosition] = frameEnergy;
            historyPosition = (historyPosition + 1) % history.length;
            energy = historySum / history.length;
            for (int band = 0; band < METER_BANDS; band++) {
                int start = band * band * GROUPS / (METER_BANDS * METER_BANDS);
                int end = (band + 1) * (band + 1) * GROUPS / (METER_BANDS * METER_BANDS);
                float level = 0f;
                for (int group = start; group < Math.max(start + 1, end); group++) {
                    level = Math.max(level, peaks[group]);
                }
                // Lift quiet bands above the noise floor while leaving room for louder peaks.
                float signal = Math.max(0f, level - 0.024f);
                levels[band] = signal / (0.15f + 0.85f * signal);
            }
        }

        private void transform() {
            // The input is real. The first butterfly has phase zero and no imaginary part.
            for (int i = 0; i < SIZE; i += 2) {
                float even = real[i];
                float odd = real[i + 1];
                real[i] = even + odd;
                real[i + 1] = even - odd;
            }
            for (int span = 4; span <= SIZE; span <<= 1) {
                int half = span / 2;
                int step = SIZE / span;
                for (int start = 0; start < SIZE; start += span) {
                    for (int i = 0; i < half; i++) {
                        int a = start + i;
                        int b = a + half;
                        int phase = i * step;
                        float re = real[b] * cosine[phase] - imaginary[b] * sine[phase];
                        float im = real[b] * sine[phase] + imaginary[b] * cosine[phase];
                        // Only bins below Nyquist are consumed after the final stage.
                        if (span < SIZE) {
                            real[b] = real[a] - re;
                            imaginary[b] = imaginary[a] - im;
                        }
                        real[a] += re;
                        imaginary[a] += im;
                    }
                }
            }
        }

        void reset() {
            Arrays.fill(levels, 0f);
            Arrays.fill(history, 0f);
            historySum = 0f;
            historyPosition = 0;
            energy = 0f;
        }
    }
}
