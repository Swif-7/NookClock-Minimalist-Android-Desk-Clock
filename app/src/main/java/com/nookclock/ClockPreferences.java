package com.nookclock;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

public final class ClockPreferences {
    private static final int CONFIG_VERSION = 2;
    private static final String FILE_NAME = "nook_clock";

    private final SharedPreferences preferences;

    public ClockPreferences(Context context) {
        preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    public ClockSettings load() {
        ClockSettings settings = new ClockSettings();
        settings.is24Hour = preferences.getBoolean("is_24_hour", settings.is24Hour);
        settings.showSeconds = preferences.getBoolean("show_seconds", settings.showSeconds);
        settings.showDate = preferences.getBoolean("show_date", settings.showDate);
        settings.showWeekday = preferences.getBoolean("show_weekday", settings.showWeekday);
        settings.verticalTime = preferences.getBoolean("vertical_time", settings.verticalTime);
        settings.dateOnTop = preferences.getBoolean("date_on_top", settings.dateOnTop);
        settings.alignment = clamp(preferences.getInt("alignment", settings.alignment), 0, 2);
        settings.keepScreenOn = preferences.getBoolean("keep_screen_on", settings.keepScreenOn);
        settings.brightness = clamp(preferences.getFloat("brightness", settings.brightness), 0.05f, 1f);

        loadLayout(settings.timeLayout, "time");
        loadLayout(settings.secondsLayout, "seconds");
        loadLayout(settings.meridiemLayout, "meridiem");
        loadLayout(settings.dateLayout, "date");
        loadLayout(settings.weekdayLayout, "weekday");

        settings.backgroundMode = clamp(preferences.getInt("background_mode", settings.backgroundMode), 0, 2);
        settings.staticBackgroundId = preferences.getString("static_background", "");
        settings.slideshowIntervalSeconds = clamp(preferences.getInt("slideshow_interval", 60), 10, 3600);
        settings.dayBackgroundId = preferences.getString("day_background", "");
        settings.nightBackgroundId = preferences.getString("night_background", "");
        settings.dayStartMinutes = clamp(preferences.getInt("day_start", settings.dayStartMinutes), 0, 1439);
        settings.nightStartMinutes = clamp(preferences.getInt("night_start", settings.nightStartMinutes), 0, 1439);

        settings.slideshowIds.clear();
        String serializedIds = preferences.getString("slideshow_ids", "[]");
        try {
            JSONArray ids = new JSONArray(serializedIds);
            for (int i = 0; i < ids.length(); i++) {
                String id = ids.optString(i, "");
                if (!id.isEmpty() && !settings.slideshowIds.contains(id)) {
                    settings.slideshowIds.add(id);
                }
            }
        } catch (JSONException ignored) {
        }
        return settings;
    }

    public void save(ClockSettings settings) {
        JSONArray ids = new JSONArray();
        for (String id : settings.slideshowIds) {
            ids.put(id);
        }
        SharedPreferences.Editor editor = preferences.edit()
                .putInt("config_version", CONFIG_VERSION)
                .putBoolean("is_24_hour", settings.is24Hour)
                .putBoolean("show_seconds", settings.showSeconds)
                .putBoolean("show_date", settings.showDate)
                .putBoolean("show_weekday", settings.showWeekday)
                .putBoolean("vertical_time", settings.verticalTime)
                .putBoolean("date_on_top", settings.dateOnTop)
                .putInt("alignment", settings.alignment)
                .putBoolean("keep_screen_on", settings.keepScreenOn)
                .putFloat("brightness", settings.brightness)
                .putInt("background_mode", settings.backgroundMode)
                .putString("static_background", settings.staticBackgroundId)
                .putString("slideshow_ids", ids.toString())
                .putInt("slideshow_interval", settings.slideshowIntervalSeconds)
                .putString("day_background", settings.dayBackgroundId)
                .putString("night_background", settings.nightBackgroundId)
                .putInt("day_start", settings.dayStartMinutes)
                .putInt("night_start", settings.nightStartMinutes);
        saveLayout(editor, "time", settings.timeLayout);
        saveLayout(editor, "seconds", settings.secondsLayout);
        saveLayout(editor, "meridiem", settings.meridiemLayout);
        saveLayout(editor, "date", settings.dateLayout);
        saveLayout(editor, "weekday", settings.weekdayLayout);
        editor.apply();
    }

    private void loadLayout(ClockElementLayout layout, String name) {
        String prefix = "layout_" + name + "_";
        layout.positioned = preferences.getBoolean(prefix + "positioned", false);
        layout.x = clamp(preferences.getFloat(prefix + "x", 0.5f), 0f, 1f);
        layout.y = clamp(preferences.getFloat(prefix + "y", 0.5f), 0f, 1f);
        layout.scale = clamp(preferences.getFloat(prefix + "scale", 1f), 0.5f, 2.5f);
    }

    private static void saveLayout(SharedPreferences.Editor editor, String name,
                                   ClockElementLayout layout) {
        String prefix = "layout_" + name + "_";
        editor.putBoolean(prefix + "positioned", layout.positioned)
                .putFloat(prefix + "x", layout.x)
                .putFloat(prefix + "y", layout.y)
                .putFloat(prefix + "scale", layout.scale);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
