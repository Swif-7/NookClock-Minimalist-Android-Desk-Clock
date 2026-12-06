package com.nookclock;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.OpenableColumns;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class BackgroundStore {
    public static final int MAX_IMAGES = 30;
    private static final long MAX_IMAGE_BYTES = 20L * 1024L * 1024L;
    private static final long MAX_SOURCE_PIXELS = 100_000_000L;
    private static final String CATALOG_KEY = "background_catalog";

    private final SharedPreferences preferences;
    private final File imageDirectory;

    public BackgroundStore(Context context) {
        preferences = context.getSharedPreferences("nook_clock", Context.MODE_PRIVATE);
        imageDirectory = new File(context.getFilesDir(), "backgrounds");
        if (!imageDirectory.exists()) {
            imageDirectory.mkdirs();
        }
    }

    public synchronized List<BackgroundItem> getItems() {
        List<BackgroundItem> items = new ArrayList<>();
        try {
            JSONArray catalog = new JSONArray(preferences.getString(CATALOG_KEY, "[]"));
            for (int i = 0; i < catalog.length(); i++) {
                JSONObject entry = catalog.optJSONObject(i);
                if (entry == null) {
                    continue;
                }
                String id = entry.optString("id", "");
                String name = entry.optString("name", "背景图片");
                if (!id.isEmpty() && getFile(id).isFile()) {
                    items.add(new BackgroundItem(id, name));
                }
            }
        } catch (JSONException ignored) {
        }
        return items;
    }

    public Set<String> getAvailableIds() {
        Set<String> ids = new HashSet<>();
        for (BackgroundItem item : getItems()) {
            ids.add(item.id);
        }
        return ids;
    }

    public ImportResult importImages(ContentResolver resolver, List<Uri> uris) {
        int imported = 0;
        int failed = 0;
        String lastError = "";
        for (Uri uri : uris) {
            if (getItems().size() >= MAX_IMAGES) {
                failed++;
                lastError = "最多保存 " + MAX_IMAGES + " 张图片";
                continue;
            }
            try {
                importImage(resolver, uri);
                imported++;
            } catch (IOException | RuntimeException error) {
                failed++;
                lastError = error.getMessage() == null ? "图片无法读取" : error.getMessage();
            }
        }
        return new ImportResult(imported, failed, lastError);
    }

    public synchronized void deleteItem(String id) {
        List<BackgroundItem> remaining = new ArrayList<>();
        for (BackgroundItem item : getItems()) {
            if (!item.id.equals(id)) {
                remaining.add(item);
            }
        }
        saveCatalog(remaining);
        getFile(id).delete();
    }

    public File getFile(BackgroundItem item) {
        return getFile(item.id);
    }

    private void importImage(ContentResolver resolver, Uri uri) throws IOException {
        String id = UUID.randomUUID().toString();
        File destination = getFile(id);
        long totalBytes = 0;
        try (InputStream input = resolver.openInputStream(uri)) {
            if (input == null) {
                throw new IOException("无法打开所选图片");
            }
            try (OutputStream output = new FileOutputStream(destination)) {
                byte[] buffer = new byte[16 * 1024];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    totalBytes += read;
                    if (totalBytes > MAX_IMAGE_BYTES) {
                        throw new IOException("单张图片不能超过 20 MB");
                    }
                    output.write(buffer, 0, read);
                }
            }
        } catch (IOException | RuntimeException error) {
            destination.delete();
            throw error;
        }

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(destination.getAbsolutePath(), bounds);
        boolean supportedType = "image/jpeg".equals(bounds.outMimeType)
                || "image/png".equals(bounds.outMimeType)
                || "image/webp".equals(bounds.outMimeType);
        long pixels = bounds.outWidth > 0 && bounds.outHeight > 0
                ? (long) bounds.outWidth * bounds.outHeight : 0L;
        if (!supportedType || pixels == 0L) {
            destination.delete();
            throw new IOException("仅支持可解码的 JPEG、PNG 或 WebP 图片");
        }
        if (pixels > MAX_SOURCE_PIXELS) {
            destination.delete();
            throw new IOException("图片像素尺寸过大");
        }

        String displayName = readDisplayName(resolver, uri);
        List<BackgroundItem> items = getItems();
        items.add(new BackgroundItem(id, displayName));
        saveCatalog(items);
    }

    private synchronized void saveCatalog(List<BackgroundItem> items) {
        JSONArray catalog = new JSONArray();
        for (BackgroundItem item : items) {
            JSONObject entry = new JSONObject();
            try {
                entry.put("id", item.id);
                entry.put("name", item.name);
                catalog.put(entry);
            } catch (JSONException ignored) {
            }
        }
        preferences.edit().putString(CATALOG_KEY, catalog.toString()).apply();
    }

    private File getFile(String id) {
        return new File(imageDirectory, id + ".img");
    }

    private static String readDisplayName(ContentResolver resolver, Uri uri) {
        String name = "背景图片";
        try (Cursor cursor = resolver.query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    name = cursor.getString(index);
                }
            }
        } catch (RuntimeException ignored) {
        }
        if (name == null || name.trim().isEmpty()) {
            return "背景图片";
        }
        name = name.trim();
        return name.length() > 60 ? name.substring(0, 60) : name;
    }

    public static final class BackgroundItem {
        public final String id;
        public final String name;

        BackgroundItem(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static final class ImportResult {
        public final int imported;
        public final int failed;
        public final String lastError;

        ImportResult(int imported, int failed, String lastError) {
            this.imported = imported;
            this.failed = failed;
            this.lastError = lastError;
        }
    }
}
