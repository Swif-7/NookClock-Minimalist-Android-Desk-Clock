package com.nookclock;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public final class BackgroundView extends View {
    private final BackgroundStore store;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final Rect sourceRect = new Rect();
    private final Rect destinationRect = new Rect();
    private final Map<String, File> files = new HashMap<>();

    private ClockSettings settings = new ClockSettings();
    private Bitmap currentBitmap;
    private String currentId = "";
    private String loadingId = "";
    private int slideshowIndex;
    private boolean running;
    private volatile boolean released;
    private volatile int generation;

    private final Runnable slideshowTick = new Runnable() {
        @Override
        public void run() {
            if (!running || settings.backgroundMode != ClockSettings.BACKGROUND_SLIDESHOW) {
                return;
            }
            List<String> ids = validSlideshowIds();
            if (ids.size() > 1) {
                slideshowIndex = (slideshowIndex + 1) % ids.size();
                loadImage(ids.get(slideshowIndex), false);
            }
            scheduleTasks();
        }
    };

    private final Runnable dayNightTick = new Runnable() {
        @Override
        public void run() {
            if (!running || settings.backgroundMode != ClockSettings.BACKGROUND_DAY_NIGHT) {
                return;
            }
            showResolvedImage();
            scheduleTasks();
        }
    };

    public BackgroundView(Context context, BackgroundStore store) {
        super(context);
        this.store = store;
        setBackgroundColor(Color.BLACK);
    }

    public void configure(ClockSettings newSettings) {
        settings = newSettings;
        files.clear();
        for (BackgroundStore.BackgroundItem item : store.getItems()) {
            files.put(item.id, store.getFile(item));
        }
        showResolvedImage();
        scheduleTasks();
    }

    public void start() {
        if (released || running) {
            return;
        }
        running = true;
        showResolvedImage();
        scheduleTasks();
    }

    public void stop() {
        running = false;
        handler.removeCallbacks(slideshowTick);
        handler.removeCallbacks(dayNightTick);
    }

    public void release() {
        if (released) {
            return;
        }
        stop();
        released = true;
        generation++;
        loader.shutdownNow();
        recycleCurrent();
    }

    private void showResolvedImage() {
        String id = "";
        if (settings.backgroundMode == ClockSettings.BACKGROUND_STATIC) {
            if (files.containsKey(settings.staticBackgroundId)) {
                id = settings.staticBackgroundId;
            }
        } else if (settings.backgroundMode == ClockSettings.BACKGROUND_SLIDESHOW) {
            List<String> ids = validSlideshowIds();
            if (!ids.isEmpty()) {
                int currentIndex = ids.indexOf(currentId);
                if (currentIndex >= 0) {
                    slideshowIndex = currentIndex;
                }
                slideshowIndex = (slideshowIndex % ids.size() + ids.size()) % ids.size();
                id = ids.get(slideshowIndex);
            }
        } else if (settings.backgroundMode == ClockSettings.BACKGROUND_DAY_NIGHT) {
            id = isDaytime() ? settings.dayBackgroundId : settings.nightBackgroundId;
            if (!files.containsKey(id)) {
                id = "";
            }
        }
        if (id.isEmpty()) {
            clearImage();
        } else {
            loadImage(id, false);
        }
    }

    private List<String> validSlideshowIds() {
        List<String> ids = new ArrayList<>();
        for (String id : settings.slideshowIds) {
            if (files.containsKey(id) && !ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

    private boolean isDaytime() {
        Calendar now = Calendar.getInstance();
        int minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        if (settings.dayStartMinutes == settings.nightStartMinutes) {
            return true;
        }
        if (settings.dayStartMinutes < settings.nightStartMinutes) {
            return minutes >= settings.dayStartMinutes && minutes < settings.nightStartMinutes;
        }
        return minutes >= settings.dayStartMinutes || minutes < settings.nightStartMinutes;
    }

    private void loadImage(final String id, boolean force) {
        if (released || id.isEmpty()) {
            return;
        }
        if (!force && (id.equals(currentId) || id.equals(loadingId))) {
            return;
        }
        final File file = files.get(id);
        if (file == null) {
            clearImage();
            return;
        }
        final int token = ++generation;
        loadingId = id;
        final int width = targetWidth();
        final int height = targetHeight();
        try {
            loader.execute(new Runnable() {
                @Override
                public void run() {
                    if (released || token != generation) {
                        return;
                    }
                    final Bitmap bitmap = ScaledBitmapLoader.load(file, width, height);
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (released || token != generation) {
                                recycle(bitmap);
                                return;
                            }
                            loadingId = "";
                            recycleCurrent();
                            if (bitmap != null) {
                                currentBitmap = bitmap;
                                currentId = id;
                            }
                            invalidate();
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ignored) {
        }
    }

    private void clearImage() {
        generation++;
        loadingId = "";
        recycleCurrent();
        invalidate();
    }

    private int targetWidth() {
        if (getWidth() > 0) {
            return getWidth();
        }
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        return Math.max(metrics.widthPixels, metrics.heightPixels);
    }

    private int targetHeight() {
        if (getHeight() > 0) {
            return getHeight();
        }
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        return Math.min(metrics.widthPixels, metrics.heightPixels);
    }

    private void scheduleTasks() {
        handler.removeCallbacks(slideshowTick);
        handler.removeCallbacks(dayNightTick);
        if (!running || released) {
            return;
        }
        if (settings.backgroundMode == ClockSettings.BACKGROUND_SLIDESHOW
                && validSlideshowIds().size() > 1) {
            handler.postDelayed(slideshowTick, settings.slideshowIntervalSeconds * 1000L);
        } else if (settings.backgroundMode == ClockSettings.BACKGROUND_DAY_NIGHT) {
            long now = System.currentTimeMillis();
            handler.postDelayed(dayNightTick, 60_000L - now % 60_000L + 100L);
        }
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        String id = !loadingId.isEmpty() ? loadingId : currentId;
        if (!id.isEmpty()) {
            loadImage(id, true);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.BLACK);
        Bitmap bitmap = currentBitmap;
        if (bitmap == null || bitmap.isRecycled() || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        int bitmapWidth = bitmap.getWidth();
        int bitmapHeight = bitmap.getHeight();
        float scale = Math.max((float) getWidth() / bitmapWidth, (float) getHeight() / bitmapHeight);
        int visibleWidth = Math.max(1, Math.min(bitmapWidth, Math.round(getWidth() / scale)));
        int visibleHeight = Math.max(1, Math.min(bitmapHeight, Math.round(getHeight() / scale)));
        sourceRect.set((bitmapWidth - visibleWidth) / 2, (bitmapHeight - visibleHeight) / 2,
                (bitmapWidth + visibleWidth) / 2, (bitmapHeight + visibleHeight) / 2);
        destinationRect.set(0, 0, getWidth(), getHeight());
        canvas.drawBitmap(bitmap, sourceRect, destinationRect, bitmapPaint);
        if (!ClockSettings.isSwissPreset(settings.presetId)) {
            canvas.drawColor(0x14000000);
        }
    }

    private void recycleCurrent() {
        currentId = "";
        if (currentBitmap != null) {
            recycle(currentBitmap);
            currentBitmap = null;
        }
    }

    private static void recycle(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
    }
}
