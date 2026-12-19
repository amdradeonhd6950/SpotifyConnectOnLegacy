package com.example.spotifyconnectonlegacy;

import android.annotation.TargetApi;
import android.content.SharedPreferences;
import android.os.Build;

final class LegacyPreferences {
    private LegacyPreferences() {}

    static void apply(SharedPreferences.Editor editor) {
        if (Build.VERSION.SDK_INT >= 9) {
            Api9.apply(editor);
        } else {
            editor.commit();
        }
    }

    @TargetApi(9)
    private static final class Api9 {
        static void apply(SharedPreferences.Editor editor) {
            editor.apply();
        }
    }
}
