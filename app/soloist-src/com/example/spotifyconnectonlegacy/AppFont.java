package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;

final class AppFont {
    static final String EXTRA_CHANGED = "app_font_changed";
    private static final long MAX_BYTES = 32L * 1024 * 1024;
    private static final String FILE_NAME = "app-font.ttf";
    private static Typeface active;
    private static boolean loaded;

    private AppFont() {}

    static synchronized Typeface current(Context context) {
        if (!loaded) {
            File file = fontFile(context);
            if (file.isFile()) {
                try {
                    active = load(file);
                } catch (IOException ignored) {
                    // Keep the system font available if a stored file can no longer be loaded.
                }
            }
            loaded = true;
        }
        return active;
    }

    static void install(Context context, Uri uri) throws IOException {
        File destination = fontFile(context);
        File temporary = File.createTempFile("app-font-", ".ttf", destination.getParentFile());
        try {
            try (InputStream input = context.getContentResolver().openInputStream(uri);
                 FileOutputStream output = new FileOutputStream(temporary)) {
                if (input == null) throw new IOException("The selected font could not be opened");
                byte[] buffer = new byte[8192];
                long total = 0;
                int count;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > MAX_BYTES) throw new IOException("The font exceeds 32 MB");
                    output.write(buffer, 0, count);
                }
            }
            Typeface selected = load(temporary);
            synchronized (AppFont.class) {
                if (!temporary.renameTo(destination)) throw new IOException("Could not save the font");
                active = selected;
                loaded = true;
            }
        } finally {
            temporary.delete();
        }
    }

    static synchronized void reset(Context context) throws IOException {
        File file = fontFile(context);
        if (file.exists() && !file.delete()) throw new IOException("Could not remove the font");
        active = null;
        loaded = true;
    }

    private static File fontFile(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    private static Typeface load(File file) throws IOException {
        validateTrueType(file);
        try {
            Typeface font = Typeface.createFromFile(file);
            if (font == null) throw new IOException("Android did not load the font");
            return font;
        } catch (RuntimeException error) {
            throw LegacyFiles.ioException("Android did not load the font", error);
        }
    }

    private static void validateTrueType(File file) throws IOException {
        try (RandomAccessFile input = new RandomAccessFile(file, "r")) {
            long size = input.length();
            if (size < 12 || size > MAX_BYTES) throw new IOException("Invalid TrueType file size");
            int signature = input.readInt();
            if (signature != 0x00010000 && signature != 0x74727565) {
                throw new IOException("Expected a TrueType font");
            }
            int tables = input.readUnsignedShort();
            long directoryEnd = 12L + 16L * tables;
            if (tables == 0 || directoryEnd > size) throw new IOException("Invalid TrueType directory");
            input.seek(12);
            for (int i = 0; i < tables; i++) {
                input.readLong(); // Table tag and checksum.
                long offset = input.readInt() & 0xffffffffL;
                long length = input.readInt() & 0xffffffffL;
                if (offset < directoryEnd || offset > size || length > size - offset) {
                    throw new IOException("Invalid TrueType table");
                }
            }
        }
    }

    static void apply(View view, Typeface font) {
        if (font == null) return;
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            text.setTypeface(font, styleOf(text.getTypeface()));
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) apply(group.getChildAt(i), font);
        }
    }

    static CharSequence menuTitle(String title, Typeface font) {
        if (font == null) return title;
        SpannableString styled = new SpannableString(title);
        styled.setSpan(new MetricAffectingSpan() {
            @Override public void updateDrawState(TextPaint paint) {
                updateMeasureState(paint);
            }

            @Override public void updateMeasureState(TextPaint paint) {
                paint.setTypeface(Typeface.create(font, styleOf(paint.getTypeface())));
            }
        }, 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return styled;
    }

    private static int styleOf(Typeface typeface) {
        return typeface == null ? Typeface.NORMAL : typeface.getStyle();
    }
}
