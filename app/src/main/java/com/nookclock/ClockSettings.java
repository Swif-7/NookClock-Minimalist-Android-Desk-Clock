package com.nookclock;

import java.util.ArrayList;
import java.util.List;

public final class ClockSettings {
    public static final int BACKGROUND_STATIC = 0;
    public static final int BACKGROUND_SLIDESHOW = 1;
    public static final int BACKGROUND_DAY_NIGHT = 2;
    public static final int BACKGROUND_PRESET_DEFAULT = 3;

    public static final int PRESET_CLASSIC = 0;
    public static final int PRESET_WIDE = 1;
    public static final int PRESET_ASCII = 2;
    public static final int PRESET_SWISS = 3;

    public int presetId = PRESET_CLASSIC;
    public static final int PRESET_SWISS_LIGHT = 4;

    public static boolean isSwissPreset(int id) {
        return id == PRESET_SWISS || id == PRESET_SWISS_LIGHT;
    }

    public boolean is24Hour = true;
    public boolean showSeconds = false;
    public boolean showDate = true;
    public boolean showWeekday = true;
    public boolean verticalTime = false;
    public boolean dateOnTop = false;
    public int alignment = 1;
    public boolean keepScreenOn = true;
    public float brightness = 0.65f;

    public final ClockElementLayout timeLayout = new ClockElementLayout();
    public final ClockElementLayout secondsLayout = new ClockElementLayout();
    public final ClockElementLayout meridiemLayout = new ClockElementLayout();
    public final ClockElementLayout dateLayout = new ClockElementLayout();
    public final ClockElementLayout weekdayLayout = new ClockElementLayout();

    public int backgroundMode = BACKGROUND_STATIC;
    public String staticBackgroundId = "";
    public final List<String> slideshowIds = new ArrayList<>();
    public int slideshowIntervalSeconds = 60;
    public String dayBackgroundId = "";
    public String nightBackgroundId = "";
    public int dayStartMinutes = 7 * 60;
    public int nightStartMinutes = 19 * 60;
}
