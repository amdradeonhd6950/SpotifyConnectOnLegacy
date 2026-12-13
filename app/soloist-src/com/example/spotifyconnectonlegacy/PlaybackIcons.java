package com.example.spotifyconnectonlegacy;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

final class PlaybackIcons {
    private PlaybackIcons() { }

    static Bitmap load(Context context, int resource, int sizeDp) {
        int density = context.getResources().getDisplayMetrics().densityDpi;
        int pixels = Math.max(1, Math.round(sizeDp * context.getResources().getDisplayMetrics().density));
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap image = BitmapFactory.decodeResource(context.getResources(), resource, options);
        Bitmap scaled = Bitmap.createScaledBitmap(image, pixels, pixels, true);
        scaled.setDensity(density);
        return scaled;
    }
}
