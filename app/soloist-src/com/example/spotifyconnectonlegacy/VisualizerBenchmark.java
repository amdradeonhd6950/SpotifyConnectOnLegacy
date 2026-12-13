package com.example.spotifyconnectonlegacy;

import android.opengl.GLES20;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;

/** Measures completed frames on a fixed offscreen surface, independent of display refresh. */
final class VisualizerBenchmark {
    static final int WIDTH = 640;
    static final int HEIGHT = 360;
    static final int DURATION_SECONDS = 10;
    private static final long SECOND_NS = 1_000_000_000L;
    private static final long WARMUP_NS = 350_000_000L;
    private static final int EGL_RENDERABLE_TYPE = 0x3040;
    private static final int EGL_OPENGL_ES2_BIT = 0x0004;
    private static final int EGL_CONTEXT_CLIENT_VERSION = 0x3098;
    private static final AtomicBoolean RUNNING = new AtomicBoolean();

    private static final String VERTEX_SHADER =
            "attribute vec2 aPosition;\n"
            + "varying mediump vec2 position;\n"
            + "void main() {\n"
            + "    position = aPosition;\n"
            + "    gl_Position = vec4(aPosition, 0.0, 1.0);\n"
            + "}\n";

    private static final String FRAGMENT_SHADER =
            "precision mediump float;\n"
            + "varying mediump vec2 position;\n"
            + "uniform float phase;\n"
            + "void main() {\n"
            + "    vec2 p = position * vec2(1.7778, 1.0);\n"
            + "    float sum = 0.0;\n"
            + "    for (int i = 0; i < 16; ++i) {\n"
            + "        p = mat2(0.8, 0.6, -0.6, 0.8) * p;\n"
            + "        float a = sin(p.x * 4.0 + p.y * 2.0 + phase + float(i) * 0.31);\n"
            + "        float b = cos(p.y * 5.0 - p.x + phase * 0.63);\n"
            + "        sum += a * b;\n"
            + "        p += vec2(a, b) * 0.12;\n"
            + "    }\n"
            + "    vec3 color = 0.5 + 0.5 * cos(vec3(0.0, 2.1, 4.2) + sum * 0.65);\n"
            + "    gl_FragColor = vec4(color, 1.0);\n"
            + "}\n";

    interface Listener {
        void onProgress(int seconds, int frames);
        void onMeasured(int frames, double fps);
        void onFailed(String message);
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Listener listener;
    private volatile boolean stopped;

    VisualizerBenchmark(Listener listener) {
        this.listener = listener;
    }

    void start() {
        if (!RUNNING.compareAndSet(false, true)) {
            listener.onFailed("이전 그래픽 측정이 종료되는 중입니다. 잠시 후 다시 시도하세요.");
            return;
        }
        Thread worker = new Thread(this::run, "GraphicsBenchmark");
        worker.setDaemon(true);
        worker.start();
    }

    void stop() {
        stopped = true;
        main.removeCallbacksAndMessages(null);
    }

    private void run() {
        try {
            measureOffscreen();
        } catch (RuntimeException error) {
            Log.w("GraphicsBenchmark", "Offscreen OpenGL benchmark failed", error);
            deliver(() -> listener.onFailed("이 기기에서 OpenGL ES 2.0 측정을 완료할 수 없습니다."));
        } finally {
            RUNNING.set(false);
        }
    }

    private void deliver(Runnable event) {
        if (!stopped) main.post(() -> {
            if (!stopped) event.run();
        });
    }

    private void measureOffscreen() {
        EGL10 egl = (EGL10) EGLContext.getEGL();
        EGLDisplay display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY);
        if (display == EGL10.EGL_NO_DISPLAY || !egl.eglInitialize(display, new int[2])) {
            throw new IllegalStateException("Could not initialize EGL");
        }

        EGLContext context = EGL10.EGL_NO_CONTEXT;
        EGLSurface surface = EGL10.EGL_NO_SURFACE;
        try {
            EGLConfig[] configs = new EGLConfig[1];
            int[] count = new int[1];
            int[] attributes = {
                    EGL10.EGL_SURFACE_TYPE, EGL10.EGL_PBUFFER_BIT,
                    EGL_RENDERABLE_TYPE, EGL_OPENGL_ES2_BIT,
                    EGL10.EGL_RED_SIZE, 8, EGL10.EGL_GREEN_SIZE, 8, EGL10.EGL_BLUE_SIZE, 8,
                    EGL10.EGL_NONE
            };
            if (!egl.eglChooseConfig(display, attributes, configs, configs.length, count)
                    || count[0] == 0) {
                throw new IllegalStateException("No RGB888 OpenGL ES 2.0 pbuffer config");
            }
            context = egl.eglCreateContext(display, configs[0], EGL10.EGL_NO_CONTEXT,
                    new int[] {EGL_CONTEXT_CLIENT_VERSION, 2, EGL10.EGL_NONE});
            if (context == EGL10.EGL_NO_CONTEXT) throw new IllegalStateException("Could not create context");
            surface = egl.eglCreatePbufferSurface(display, configs[0],
                    new int[] {EGL10.EGL_WIDTH, WIDTH, EGL10.EGL_HEIGHT, HEIGHT, EGL10.EGL_NONE});
            if (surface == EGL10.EGL_NO_SURFACE || !egl.eglMakeCurrent(display, surface, surface, context)) {
                throw new IllegalStateException("Could not make pbuffer current");
            }

            int program = createProgram();
            try {
                measureFrames(program);
            } finally {
                GLES20.glDeleteProgram(program);
            }
        } finally {
            egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT);
            if (surface != EGL10.EGL_NO_SURFACE) egl.eglDestroySurface(display, surface);
            if (context != EGL10.EGL_NO_CONTEXT) egl.eglDestroyContext(display, context);
            egl.eglTerminate(display);
        }
    }

    private void measureFrames(int program) {
        FloatBuffer quad = ByteBuffer.allocateDirect(8 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        quad.put(new float[] {-1, -1, 1, -1, -1, 1, 1, 1});
        quad.position(0);
        int position = GLES20.glGetAttribLocation(program, "aPosition");
        int phase = GLES20.glGetUniformLocation(program, "phase");
        int[] buffers = new int[1];
        GLES20.glGenBuffers(1, buffers, 0);
        try {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffers[0]);
            GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, quad.remaining() * 4, quad, GLES20.GL_STATIC_DRAW);
            GLES20.glUseProgram(program);
            GLES20.glViewport(0, 0, WIDTH, HEIGHT);
            GLES20.glEnableVertexAttribArray(position);
            GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 0, 0);
            checkGlError();
            countFrames(phase);
        } finally {
            GLES20.glDeleteBuffers(1, buffers, 0);
        }
    }

    private void countFrames(int phase) {
        long warmupStart = System.nanoTime();
        int warmupFrame = 0;
        while (!stopped && System.nanoTime() - warmupStart < WARMUP_NS) {
            drawFrame(phase, warmupFrame++);
        }
        checkGlError();
        long start = System.nanoTime();
        int frames = 0;
        int lastSecond = 0;
        while (!stopped) {
            drawFrame(phase, frames++);
            long elapsed = System.nanoTime() - start;
            if (elapsed >= DURATION_SECONDS * SECOND_NS) {
                checkGlError();
                int totalFrames = frames;
                double fps = totalFrames * (double) SECOND_NS / elapsed;
                deliver(() -> listener.onMeasured(totalFrames, fps));
                return;
            }
            int seconds = (int) (elapsed / SECOND_NS);
            if (seconds != lastSecond) {
                checkGlError();
                lastSecond = seconds;
                int completed = frames;
                deliver(() -> listener.onProgress(seconds, completed));
            }
        }
    }

    private static void drawFrame(int phase, int frame) {
        GLES20.glUniform1f(phase, (frame & 511) * 0.027f);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        // Count GPU-completed frames instead of commands waiting in the driver queue.
        GLES20.glFinish();
    }

    private static void checkGlError() {
        int error = GLES20.glGetError();
        if (error != GLES20.GL_NO_ERROR) {
            throw new IllegalStateException("OpenGL error 0x" + Integer.toHexString(error));
        }
    }

    private static int compile(int type, String source) {
        int shader = GLES20.glCreateShader(type);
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

    private static int createProgram() {
        int vertex = compile(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER);
        int fragment = 0;
        try {
            fragment = compile(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER);
            int program = GLES20.glCreateProgram();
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
            return program;
        } finally {
            GLES20.glDeleteShader(vertex);
            if (fragment != 0) GLES20.glDeleteShader(fragment);
        }
    }
}
