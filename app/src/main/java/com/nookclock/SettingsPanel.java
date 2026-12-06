package com.nookclock;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.TimePicker;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class SettingsPanel extends FrameLayout {
    private static final int[] INTERVAL_VALUES = {10, 30, 60, 300, 600, 1800, 3600};
    private static final String[] INTERVAL_LABELS = {
            "10 秒", "30 秒", "1 分钟", "5 分钟", "10 分钟", "30 分钟", "1 小时"
    };

    private final ClockSettings settings;
    private final BackgroundStore store;
    private final Callback callback;
    private final Map<String, Boolean> slideshowStates = new HashMap<>();

    private LinearLayout backgroundOptions;
    private PillSpinner backgroundModeSpinner;
    private Button importButton;
    private boolean building;
    private boolean importing;

    public SettingsPanel(Context context, ClockSettings settings, BackgroundStore store,
                         Callback callback) {
        super(context);
        this.settings = settings;
        this.store = store;
        this.callback = callback;
        setBackgroundColor(0xD9000000);
        setClickable(true);
        setFocusable(true);
        setVisibility(GONE);

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        PillStyle.styleScroll(scrollView);
        LayoutParams scrollParams = new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        int margin = dp(16);
        scrollParams.setMargins(margin, margin, margin, margin);
        addView(scrollView, scrollParams);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(12), dp(16), dp(20));
        scrollView.addView(content, new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = createText("设置", 26f, PillStyle.TEXT);
        header.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button closeButton = createButton("完成", true);
        closeButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                callback.onClose();
            }
        });
        header.addView(closeButton);
        content.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(68)));

        LinearLayout presetSection = createSection(content, "样式");
        Button choosePreset = createButton(PresetPickerDialog.presetName(settings.presetId) + "  ·  选择", false);
        choosePreset.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                callback.onChoosePreset();
            }
        });
        addControl(presetSection, choosePreset);

        LinearLayout clockSection = createSection(content, "时钟");
        PillToggle hourFormatControl = addToggle(clockSection, "24 小时制", settings.is24Hour, new BooleanCallback() {
            @Override
            public void onChanged(boolean value) {
                SettingsPanel.this.settings.is24Hour = value;
                notifyChanged();
            }
        });
        PillToggle secondsControl = addToggle(clockSection, "显示秒", settings.showSeconds, new BooleanCallback() {
            @Override
            public void onChanged(boolean value) {
                SettingsPanel.this.settings.showSeconds = value;
                notifyChanged();
            }
        });
        PillToggle dateControl = addToggle(clockSection, "日期", settings.showDate, new BooleanCallback() {
            @Override
            public void onChanged(boolean value) {
                SettingsPanel.this.settings.showDate = value;
                notifyChanged();
            }
        });
        PillToggle weekdayControl = addToggle(clockSection, "星期", settings.showWeekday, new BooleanCallback() {
            @Override
            public void onChanged(boolean value) {
                SettingsPanel.this.settings.showWeekday = value;
                notifyChanged();
            }
        });
        LinearLayout arrangementControl = addSpinner(clockSection, "排列", new String[]{"横向", "竖向"},
                settings.verticalTime ? 1 : 0, new SelectionCallback() {
                    @Override
                    public void onSelected(int index) {
                        SettingsPanel.this.settings.verticalTime = index == 1;
                        notifyChanged();
                    }
                });
        LinearLayout datePositionControl = addSpinner(clockSection, "日期位置", new String[]{"下方", "上方"},
                settings.dateOnTop ? 1 : 0, new SelectionCallback() {
                    @Override
                    public void onSelected(int index) {
                        SettingsPanel.this.settings.dateOnTop = index == 1;
                        notifyChanged();
                    }
                });
        LinearLayout alignmentControl = addSpinner(clockSection, "对齐", new String[]{"左", "中", "右"},
                settings.alignment, new SelectionCallback() {
                    @Override
                    public void onSelected(int index) {
                        SettingsPanel.this.settings.alignment = index;
                        notifyChanged();
                    }
                });
        boolean fixedLayout = settings.presetId == ClockSettings.PRESET_WIDE
                || settings.presetId == ClockSettings.PRESET_ASCII;
        boolean classicLayout = settings.presetId == ClockSettings.PRESET_CLASSIC;
        setControlAvailable(hourFormatControl, !fixedLayout);
        setControlAvailable(secondsControl, !fixedLayout);
        setControlAvailable(dateControl, !fixedLayout);
        setControlAvailable(weekdayControl, !fixedLayout);
        setControlAvailable(arrangementControl, classicLayout);
        setControlAvailable(datePositionControl, classicLayout);
        setControlAvailable(alignmentControl, classicLayout);

        LinearLayout displaySection = createSection(content, "显示");
        addToggle(displaySection, "保持常亮", settings.keepScreenOn, new BooleanCallback() {
            @Override
            public void onChanged(boolean value) {
                SettingsPanel.this.settings.keepScreenOn = value;
                notifyChanged();
            }
        });
        addBrightnessControl(displaySection);

        LinearLayout backgroundSection = createSection(content, "背景");
        final boolean hasPresetBackground = settings.presetId != ClockSettings.PRESET_CLASSIC;
        String[] backgroundModes = hasPresetBackground
                ? new String[]{"默认", "静态", "轮播", "昼夜"}
                : new String[]{"静态", "轮播", "昼夜"};
        int selectedBackground = hasPresetBackground
                ? (settings.backgroundMode == ClockSettings.BACKGROUND_PRESET_DEFAULT ? 0 : settings.backgroundMode + 1)
                : settings.backgroundMode;
        LinearLayout backgroundModeRow = addSpinner(backgroundSection, "模式", backgroundModes, selectedBackground, new SelectionCallback() {
                    @Override
                    public void onSelected(int index) {
                        SettingsPanel.this.settings.backgroundMode = hasPresetBackground
                                ? (index == 0 ? ClockSettings.BACKGROUND_PRESET_DEFAULT : index - 1) : index;
                        rebuildBackgroundOptions();
                        notifyChanged();
                    }
                });
        backgroundModeSpinner = (PillSpinner) backgroundModeRow.getChildAt(1);
        backgroundOptions = new LinearLayout(context);
        backgroundOptions.setOrientation(LinearLayout.VERTICAL);
        backgroundSection.addView(backgroundOptions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rebuildBackgroundOptions();
    }

    private void addBrightnessControl(LinearLayout parent) {
        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(LinearLayout.VERTICAL);
        PillStyle.styleRow(container);
        container.setPadding(dp(18), dp(8), dp(18), dp(8));
        final TextView label = createText(brightnessLabel(settings.brightness), 15f, PillStyle.SECONDARY);
        container.addView(label);
        SeekBar seekBar = new SeekBar(getContext());
        PillStyle.styleSeekBar(seekBar);
        seekBar.setMax(95);
        seekBar.setProgress(Math.round(settings.brightness * 100f) - 5);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                settings.brightness = (progress + 5) / 100f;
                label.setText(brightnessLabel(settings.brightness));
                callback.onBrightnessChanged();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sliderParams.setMargins(0, dp(10), 0, 0);
        container.addView(seekBar, sliderParams);
        addControl(parent, container);
    }

    public void setImporting(boolean importing) {
        this.importing = importing;
        updateImportButton();
    }

    public void refreshBackgroundOptions() {
        rebuildBackgroundOptions();
    }

    private void rebuildBackgroundOptions() {
        if (backgroundOptions == null) {
            return;
        }
        boolean wasBuilding = building;
        building = true;
        if (backgroundModeSpinner != null) {
            int selected = settings.presetId == ClockSettings.PRESET_CLASSIC
                    ? settings.backgroundMode
                    : (settings.backgroundMode == ClockSettings.BACKGROUND_PRESET_DEFAULT
                            ? 0 : settings.backgroundMode + 1);
            backgroundModeSpinner.setSelection(selected);
        }
        backgroundOptions.removeAllViews();
        final List<BackgroundStore.BackgroundItem> items = store.getItems();

        importButton = createButton("导入图片", true);
        importButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                callback.onImportImages();
            }
        });
        addControl(backgroundOptions, importButton);
        updateImportButton();

        if (items.isEmpty()) {
            addCaption(backgroundOptions, "还没有背景");
        }

        if (settings.backgroundMode == ClockSettings.BACKGROUND_PRESET_DEFAULT) {
            addCaption(backgroundOptions, "配套背景");
        } else if (settings.backgroundMode == ClockSettings.BACKGROUND_STATIC) {
            addBackgroundSpinner("图片", items, settings.staticBackgroundId,
                    new BackgroundSelection() {
                        @Override
                        public void onSelected(String id) {
                            settings.staticBackgroundId = id;
                            notifyChanged();
                        }
                    });
        } else if (settings.backgroundMode == ClockSettings.BACKGROUND_SLIDESHOW) {
            addSpinner(backgroundOptions, "间隔", INTERVAL_LABELS,
                    selectedIntervalIndex(), new SelectionCallback() {
                        @Override
                        public void onSelected(int index) {
                            settings.slideshowIntervalSeconds = INTERVAL_VALUES[index];
                            notifyChanged();
                        }
                    });
            addSlideshowChoices(items);
        } else if (settings.backgroundMode == ClockSettings.BACKGROUND_DAY_NIGHT) {
            addBackgroundSpinner("日间", items, settings.dayBackgroundId,
                    new BackgroundSelection() {
                        @Override
                        public void onSelected(String id) {
                            settings.dayBackgroundId = id;
                            notifyChanged();
                        }
                    });
            addBackgroundSpinner("夜间", items, settings.nightBackgroundId,
                    new BackgroundSelection() {
                        @Override
                        public void onSelected(String id) {
                            settings.nightBackgroundId = id;
                            notifyChanged();
                        }
                    });
            addTimeButton("日间", true);
            addTimeButton("夜间", false);
        }

        if (!items.isEmpty()) {
            addCaption(backgroundOptions, "图库");
            for (final BackgroundStore.BackgroundItem item : items) {
                addDeleteRow(item);
            }
        }
        building = wasBuilding;
    }

    private void addBackgroundSpinner(String label, final List<BackgroundStore.BackgroundItem> items,
                                      String selectedId, final BackgroundSelection selection) {
        String[] labels = new String[items.size() + 1];
        labels[0] = "无";
        int selectedIndex = 0;
        for (int i = 0; i < items.size(); i++) {
            labels[i + 1] = items.get(i).name;
            if (items.get(i).id.equals(selectedId)) {
                selectedIndex = i + 1;
            }
        }
        addSpinner(backgroundOptions, label, labels, selectedIndex, new SelectionCallback() {
            @Override
            public void onSelected(int index) {
                if (!building) {
                    selection.onSelected(index == 0 ? "" : items.get(index - 1).id);
                }
            }
        });
    }

    private void addSlideshowChoices(final List<BackgroundStore.BackgroundItem> items) {
        slideshowStates.clear();
        for (BackgroundStore.BackgroundItem item : items) {
            slideshowStates.put(item.id, settings.slideshowIds.contains(item.id));
        }
        addCaption(backgroundOptions, "选择图片");
        for (final BackgroundStore.BackgroundItem item : items) {
            PillToggle toggle = new PillToggle(getContext(), item.name, slideshowStates.get(item.id));
            toggle.setOnCheckedChangeListener(new PillToggle.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(PillToggle toggle, boolean checked) {
                    if (building) {
                        return;
                    }
                    slideshowStates.put(item.id, checked);
                    settings.slideshowIds.clear();
                    for (BackgroundStore.BackgroundItem candidate : items) {
                        if (Boolean.TRUE.equals(slideshowStates.get(candidate.id))) {
                            settings.slideshowIds.add(candidate.id);
                        }
                    }
                    notifyChanged();
                }
            });
            addControl(backgroundOptions, toggle);
        }
    }

    private int selectedIntervalIndex() {
        for (int i = 0; i < INTERVAL_VALUES.length; i++) {
            if (INTERVAL_VALUES[i] == settings.slideshowIntervalSeconds) {
                return i;
            }
        }
        return 2;
    }

    private void addTimeButton(String label, final boolean daytime) {
        final String prefix = label + "  ";
        int minutes = daytime ? settings.dayStartMinutes : settings.nightStartMinutes;
        final Button button = createButton(prefix + formatMinutes(minutes), false);
        button.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                int current = daytime ? settings.dayStartMinutes : settings.nightStartMinutes;
                TimePickerDialog dialog = new TimePickerDialog(getContext(),
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker timePicker, int hour, int minute) {
                                int selected = hour * 60 + minute;
                                if (daytime) {
                                    settings.dayStartMinutes = selected;
                                } else {
                                    settings.nightStartMinutes = selected;
                                }
                                button.setText(prefix + formatMinutes(selected));
                                notifyChanged();
                            }
                        }, current / 60, current % 60, true);
                dialog.show();
                PillStyle.styleDialog(dialog);
            }
        });
        addControl(backgroundOptions, button);
    }

    private void addDeleteRow(final BackgroundStore.BackgroundItem item) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        PillStyle.styleRow(row);
        TextView name = createText(item.name, 15f, PillStyle.TEXT);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button delete = createButton("删除", false);
        PillStyle.styleDangerButton(delete);
        delete.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog dialog = new AlertDialog.Builder(getContext())
                        .setTitle("删除背景")
                        .setMessage(item.name)
                        .setNegativeButton("取消", null)
                        .setPositiveButton("删除", (confirm, which) -> {
                            store.deleteItem(item.id);
                            removeSelection(item.id);
                            notifyChanged();
                            rebuildBackgroundOptions();
                        })
                        .create();
                dialog.show();
                PillStyle.styleDialog(dialog);
                PillStyle.styleDangerButton(dialog.getButton(AlertDialog.BUTTON_POSITIVE));
            }
        });
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        deleteParams.setMargins(dp(12), 0, 0, 0);
        row.addView(delete, deleteParams);
        addControl(backgroundOptions, row);
    }

    private void removeSelection(String id) {
        boolean staticRemoved = id.equals(settings.staticBackgroundId);
        boolean dayNightRemoved = id.equals(settings.dayBackgroundId)
                || id.equals(settings.nightBackgroundId);
        if (staticRemoved) {
            settings.staticBackgroundId = "";
        }
        if (id.equals(settings.dayBackgroundId)) {
            settings.dayBackgroundId = "";
        }
        if (id.equals(settings.nightBackgroundId)) {
            settings.nightBackgroundId = "";
        }
        boolean slideshowRemoved = settings.slideshowIds.remove(id);
        if (settings.presetId != ClockSettings.PRESET_CLASSIC
                && ((settings.backgroundMode == ClockSettings.BACKGROUND_STATIC && staticRemoved)
                || (settings.backgroundMode == ClockSettings.BACKGROUND_SLIDESHOW
                        && slideshowRemoved && settings.slideshowIds.isEmpty())
                || (settings.backgroundMode == ClockSettings.BACKGROUND_DAY_NIGHT && dayNightRemoved))) {
            settings.backgroundMode = ClockSettings.BACKGROUND_PRESET_DEFAULT;
        }
    }

    private LinearLayout createSection(LinearLayout parent, String text) {
        LinearLayout section = new LinearLayout(getContext());
        section.setOrientation(LinearLayout.VERTICAL);
        PillStyle.styleSection(section);
        TextView heading = createText(text, 18f, PillStyle.TEXT);
        heading.setPadding(dp(4), 0, dp(4), dp(10));
        section.addView(heading);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, dp(12));
        parent.addView(section, params);
        return section;
    }

    private void addCaption(LinearLayout parent, String text) {
        TextView caption = createText(text, 13f, PillStyle.SECONDARY);
        caption.setPadding(dp(8), dp(8), dp(8), dp(8));
        parent.addView(caption);
    }

    private PillToggle addToggle(LinearLayout parent, String text, boolean checked,
                                 final BooleanCallback callback) {
        PillToggle toggle = new PillToggle(getContext(), text, checked);
        toggle.setOnCheckedChangeListener(new PillToggle.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(PillToggle toggle, boolean checked) {
                if (!building) {
                    callback.onChanged(checked);
                }
            }
        });
        addControl(parent, toggle);
        return toggle;
    }

    private LinearLayout addSpinner(LinearLayout parent, String label, String[] entries, int selected,
                            final SelectionCallback callback) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        PillStyle.styleRow(row);
        TextView labelView = createText(label, 15f, PillStyle.SECONDARY);
        row.addView(labelView, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0.75f));

        final PillSpinner spinner = new PillSpinner(getContext());
        PillStyle.styleSpinner(spinner, true);
        spinner.setAdapter(PillStyle.createAdapter(getContext(), entries));
        spinner.setSelection(Math.max(0, Math.min(selected, entries.length - 1)));
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                       int position, long id) {
                if (!building) {
                    callback.onSelected(position);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        row.addView(spinner, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f));
        row.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                spinner.performClick();
            }
        });
        addControl(parent, row);
        return row;
    }

    private void setControlAvailable(View view, boolean available) {
        view.setEnabled(available);
        view.setAlpha(available ? 1f : 0.42f);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setControlAvailable(group.getChildAt(i), available);
            }
        }
    }

    private void addControl(LinearLayout parent, View view) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        parent.addView(view, params);
    }

    private TextView createText(String text, float size, int color) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private Button createButton(String text, boolean primary) {
        Button button = new Button(getContext());
        button.setText(text);
        PillStyle.styleButton(button, primary);
        return button;
    }

    private void updateImportButton() {
        if (importButton != null) {
            importButton.setEnabled(!importing);
            importButton.setText(importing ? "导入中…" : "导入图片");
            importButton.setTextColor(importing ? PillStyle.SECONDARY : PillStyle.ON_ACCENT);
        }
    }

    private void notifyChanged() {
        if (!building) {
            callback.onSettingsChanged();
        }
    }

    private static String brightnessLabel(float brightness) {
        return "亮度  ·  " + Math.round(brightness * 100f) + "%";
    }

    private static String formatMinutes(int minutes) {
        return String.format(Locale.getDefault(), "%02d:%02d", minutes / 60, minutes % 60);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    public interface Callback {
        void onSettingsChanged();

        void onBrightnessChanged();

        void onImportImages();

        void onChoosePreset();

        void onClose();
    }

    private interface BooleanCallback {
        void onChanged(boolean value);
    }

    private interface SelectionCallback {
        void onSelected(int index);
    }

    private interface BackgroundSelection {
        void onSelected(String id);
    }
}
