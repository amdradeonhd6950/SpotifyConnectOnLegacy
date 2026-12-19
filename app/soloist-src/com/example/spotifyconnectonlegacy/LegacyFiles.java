package com.example.spotifyconnectonlegacy;

import android.annotation.TargetApi;
import android.content.pm.ApplicationInfo;
import android.os.Build;

import java.io.File;
import java.io.IOException;

final class LegacyFiles {
    private LegacyFiles() {}

    static File nativeLibraryDirectory(ApplicationInfo app) {
        if (Build.VERSION.SDK_INT >= 9) return Api9.nativeLibraryDirectory(app);
        return new File(app.dataDir, "lib");
    }

    static boolean canExecute(File file) {
        if (Build.VERSION.SDK_INT >= 9) return Api9.canExecute(file);
        return run("/system/bin/sh", "-c", "test -x \"$1\"", "sh", file.getAbsolutePath());
    }

    static boolean setExecutable(File file, boolean ownerOnly) {
        if (Build.VERSION.SDK_INT >= 9) return Api9.setExecutable(file, ownerOnly);
        return chmod(file, ownerOnly ? "700" : "755");
    }

    static boolean setReadable(File file, boolean ownerOnly) {
        if (Build.VERSION.SDK_INT >= 9) return Api9.setReadable(file, ownerOnly);
        if (file.isDirectory() || canExecute(file)) return chmod(file, ownerOnly ? "700" : "755");
        return chmod(file, ownerOnly ? "600" : "644");
    }

    static boolean setOwnerWritable(File file) {
        if (Build.VERSION.SDK_INT >= 9) return Api9.setOwnerWritable(file);
        if (file.isDirectory() || canExecute(file)) return chmod(file, "700");
        return chmod(file, "600");
    }

    static IOException ioException(String message, Throwable cause) {
        IOException failure = new IOException(message);
        failure.initCause(cause);
        return failure;
    }

    private static boolean chmod(File file, String mode) {
        return run("/system/bin/chmod", mode, file.getAbsolutePath());
    }

    private static boolean run(String... args) {
        try {
            return new ProcessBuilder(args).start().waitFor() == 0;
        } catch (IOException error) {
            return false;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @TargetApi(9)
    private static final class Api9 {
        static File nativeLibraryDirectory(ApplicationInfo app) {
            return new File(app.nativeLibraryDir);
        }

        static boolean canExecute(File file) {
            return file.canExecute();
        }

        static boolean setExecutable(File file, boolean ownerOnly) {
            return file.setExecutable(true, ownerOnly);
        }

        static boolean setReadable(File file, boolean ownerOnly) {
            return file.setReadable(true, ownerOnly);
        }

        static boolean setOwnerWritable(File file) {
            return file.setWritable(true, true);
        }
    }
}
