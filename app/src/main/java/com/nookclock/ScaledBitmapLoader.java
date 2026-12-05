package com.nookclock;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.File;

public final class ScaledBitmapLoader {
    private ScaledBitmapLoader() {
    }

    public static Bitmap load(File file, int requestedWidth, int requestedHeight) {
        int width = Math.max(1, requestedWidth);
        int height = Math.max(1, requestedHeight);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null;
        }

        int sampleSize = 1;
        while (sampleSize < 64
                && options.outWidth / (sampleSize * 2) >= width
                && options.outHeight / (sampleSize * 2) >= height) {
            sampleSize *= 2;
        }
        long maximumPixels = Math.max(1L, width) * Math.max(1L, height) * 2L;
        while (sampleSize < 64
                && (long) (options.outWidth / sampleSize) * (options.outHeight / sampleSize) > maximumPixels) {
            sampleSize *= 2;
        }

        options.inJustDecodeBounds = false;
        options.inSampleSize = sampleSize;
        options.inDither = true;
        if ("image/jpeg".equals(options.outMimeType)) {
            options.inPreferredConfig = Bitmap.Config.RGB_565;
        } else {
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        }
        try {
            return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        } catch (OutOfMemoryError | RuntimeException error) {
            return null;
        }
    }
}
