package com.nookclock;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

public final class ClockPreferences {
    private static final int CONFIG_VERSION = 4;
    private static final String FILE_NAME = "nook_clock";

    private final SharedPreferences preferences;
    private final BackgroundStore backgroundStore;
    private int presetId;
    private String prefix = "";

    public ClockPreferences(Context context, BackgroundStore backgroundStore) {
        preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
        this.backgroundStore = backgroundStore;
    }

    public ClockSettings load() {
        return loadPreset(preferences.getInt("active_preset", ClockSettings.PRESET_CLASSIC));
    }

    public ClockSettings loadPreset(int id) {
        presetId = id;
        prefix = "preset_" + id + "_";
        boolean initialized = preferences.getBoolean(prefix + "initialized", false);
        String readPrefix = id == ClockSettings.PRESET_CLASSIC && !initialized ? "" : prefix;
        ClockSettings settings = new ClockSettings();
        settings.presetId = id;
        if (id > ClockSettings.PRESET_CLASSIC && !initialized) {
            settings.backgroundMode = ClockSettings.BACKGROUND_PRESET_DEFAULT;
            settings.showSeconds = true;
        }
        settings.is24Hour = preferences.getBoolean(readPrefix + "is_24_hour", settings.is24Hour);
        settings.showSeconds = preferences.getBoolean(readPrefix + "show_seconds", settings.showSeconds);
        settings.showDate = preferences.getBoolean(readPrefix + "show_date", settings.showDate);
        settings.showWeekday = preferences.getBoolean(readPrefix + "show_weekday", settings.showWeekday);
        settings.verticalTime = preferences.getBoolean(readPrefix + "vertical_time", settings.verticalTime);
        settings.dateOnTop = preferences.getBoolean(readPrefix + "date_on_top", settings.dateOnTop);
        settings.alignment = clamp(preferences.getInt(readPrefix + "alignment", settings.alignment), 0, 2);
        settings.keepScreenOn = preferences.getBoolean(readPrefix + "keep_screen_on", settings.keepScreenOn);
        settings.brightness = clamp(preferences.getFloat(readPrefix + "brightness", settings.brightness), 0.05f, 1f);
        settings.asciiScale = clamp(preferences.getFloat(readPrefix + "ascii_scale", settings.asciiScale), 0.5f, 2.5f);

        loadLayout(settings.timeLayout, "time", readPrefix);
        loadLayout(settings.secondsLayout, "seconds", readPrefix);
        loadLayout(settings.meridiemLayout, "meridiem", readPrefix);
        loadLayout(settings.dateLayout, "date", readPrefix);
        loadLayout(settings.weekdayLayout, "weekday", readPrefix);

        settings.backgroundMode = clamp(preferences.getInt(readPrefix + "background_mode", settings.backgroundMode), 0, 3);
        settings.staticBackgroundId = preferences.getString(readPrefix + "static_background", "");
        settings.slideshowIntervalSeconds = clamp(preferences.getInt(readPrefix + "slideshow_interval", 60), 10, 3600);
        settings.dayBackgroundId = preferences.getString(readPrefix + "day_background", "");
        settings.nightBackgroundId = preferences.getString(readPrefix + "night_background", "");
        settings.dayStartMinutes = clamp(preferences.getInt(readPrefix + "day_start", settings.dayStartMinutes), 0, 1439);
        settings.nightStartMinutes = clamp(preferences.getInt(readPrefix + "night_start", settings.nightStartMinutes), 0, 1439);

        settings.slideshowIds.clear();
        String serializedIds = preferences.getString(readPrefix + "slideshow_ids", "[]");
        try {
            JSONArray ids = new JSONArray(serializedIds);
            for (int i = 0; i < ids.length(); i++) {
                String value = ids.optString(i, "");
                if (!value.isEmpty() && !settings.slideshowIds.contains(value)) {
                    settings.slideshowIds.add(value);
                }
            }
        } catch (JSONException ignored) {
        }
        if (settings.resolveMissingBackgrounds(backgroundStore.getAvailableIds())) {
            save(settings);
        }
        return settings;
    }

    public void save(ClockSettings settings) {
        presetId = settings.presetId;
        prefix = "preset_" + presetId + "_";
        JSONArray ids = new JSONArray();
        for (String id : settings.slideshowIds) {
            ids.put(id);
        }
        SharedPreferences.Editor editor = preferences.edit()
                .putInt("active_preset", presetId)
                .putBoolean(prefix + "initialized", true)
                .putInt(prefix + "config_version", CONFIG_VERSION)
                .putBoolean(prefix + "is_24_hour", settings.is24Hour)
                .putBoolean(prefix + "show_seconds", settings.showSeconds)
                .putBoolean(prefix + "show_date", settings.showDate)
                .putBoolean(prefix + "show_weekday", settings.showWeekday)
                .putBoolean(prefix + "vertical_time", settings.verticalTime)
                .putBoolean(prefix + "date_on_top", settings.dateOnTop)
                .putInt(prefix + "alignment", settings.alignment)
                .putBoolean(prefix + "keep_screen_on", settings.keepScreenOn)
                .putFloat(prefix + "brightness", settings.brightness)
                .putFloat(prefix + "ascii_scale", settings.asciiScale)
                .putInt(prefix + "background_mode", settings.backgroundMode)
                .putString(prefix + "static_background", settings.staticBackgroundId)
                .putString(prefix + "slideshow_ids", ids.toString())
                .putInt(prefix + "slideshow_interval", settings.slideshowIntervalSeconds)
                .putString(prefix + "day_background", settings.dayBackgroundId)
                .putString(prefix + "night_background", settings.nightBackgroundId)
                .putInt(prefix + "day_start", settings.dayStartMinutes)
                .putInt(prefix + "night_start", settings.nightStartMinutes);
        saveLayout(editor, "time", settings.timeLayout);
        saveLayout(editor, "seconds", settings.secondsLayout);
        saveLayout(editor, "meridiem", settings.meridiemLayout);
        saveLayout(editor, "date", settings.dateLayout);
        saveLayout(editor, "weekday", settings.weekdayLayout);
        editor.apply();
    }

    private void loadLayout(ClockElementLayout layout, String name, String readPrefix) {
        String key = readPrefix + "layout_" + name + "_";
        layout.positioned = preferences.getBoolean(key + "positioned", false);
        layout.x = clamp(preferences.getFloat(key + "x", 0.5f), 0f, 1f);
        layout.y = clamp(preferences.getFloat(key + "y", 0.5f), 0f, 1f);
        layout.scale = clamp(preferences.getFloat(key + "scale", 1f), 0.5f, 2.5f);
    }

    private void saveLayout(SharedPreferences.Editor editor, String name, ClockElementLayout layout) {
        String key = prefix + "layout_" + name + "_";
        editor.putBoolean(key + "positioned", layout.positioned)
                .putFloat(key + "x", layout.x)
                .putFloat(key + "y", layout.y)
                .putFloat(key + "scale", layout.scale);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
