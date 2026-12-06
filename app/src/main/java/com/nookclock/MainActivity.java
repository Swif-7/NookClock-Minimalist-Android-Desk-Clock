package com.nookclock;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public final class MainActivity extends Activity {
    private static final int REQUEST_IMAGES = 1001;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService importExecutor = Executors.newSingleThreadExecutor();

    private ClockSettings settings;
    private ClockPreferences preferences;
    private BackgroundStore backgroundStore;
    private FrameLayout root;
    private BackgroundView backgroundView;
    private ClockView clockView;
    private LinearLayout controls;
    private SettingsPanel settingsPanel;
    private Button adjustButton;
    private LinearLayout adjustmentActions;
    private AdjustmentPanel adjustmentPanel;
    private boolean adjustmentMode;
    private boolean importing;
    private boolean destroyed;

    private final Runnable hideControls = new Runnable() {
        @Override
        public void run() {
            if (settingsPanel == null || settingsPanel.getVisibility() != View.VISIBLE) {
                controls.setVisibility(View.GONE);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureWindow();
        backgroundStore = new BackgroundStore(this);
        preferences = new ClockPreferences(this, backgroundStore);
        settings = preferences.load();

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        FrameLayout backgroundContainer = new FrameLayout(this);
        backgroundView = new BackgroundView(this, backgroundStore);
        backgroundContainer.addView(backgroundView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(backgroundContainer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        clockView = new ClockView(this);
        clockView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (adjustmentMode) {
                    return;
                }
                if (controls.getVisibility() == View.VISIBLE) {
                    hideChrome();
                } else {
                    showChrome();
                }
            }
        });
        clockView.setAdjustmentListener(new ClockView.OnElementAdjustmentListener() {
            @Override
            public void onElementSelected(String id) {
                adjustmentPanel.setSelected(id, clockView.getElementScale(id));
            }

            @Override
            public void onElementAdjusted(String id) {
                preferences.save(settings);
            }
        });
        root.addView(clockView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        adjustButton = createChromeButton("调整");
        PillStyle.styleButton(adjustButton, true);
        adjustButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                enterAdjustmentMode();
            }
        });
        controls.addView(adjustButton);
        Button settingsButton = createChromeButton("设置");
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openSettings();
            }
        });
        Button exitButton = createChromeButton("退出");
        exitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        controls.addView(settingsButton);
        controls.addView(exitButton);
        controls.setVisibility(View.GONE);
        FrameLayout.LayoutParams controlsParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        int margin = dp(16);
        controlsParams.setMargins(margin, margin, margin, margin);
        root.addView(controls, controlsParams);

        adjustmentActions = new LinearLayout(this);
        adjustmentActions.setOrientation(LinearLayout.HORIZONTAL);
        Button resetAdjustment = createChromeButton("复位");
        resetAdjustment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmResetLayout();
            }
        });
        adjustmentActions.addView(resetAdjustment);
        Button finishAdjustment = createChromeButton("完成");
        PillStyle.styleButton(finishAdjustment, true);
        finishAdjustment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                exitAdjustmentMode();
            }
        });
        adjustmentActions.addView(finishAdjustment);
        adjustmentActions.setVisibility(View.GONE);
        FrameLayout.LayoutParams adjustmentActionParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        adjustmentActionParams.setMargins(margin, margin, margin, margin);
        root.addView(adjustmentActions, adjustmentActionParams);

        adjustmentPanel = new AdjustmentPanel(this, new AdjustmentPanel.Callback() {
            @Override
            public void onSizeChanged(String id, float scale, boolean save) {
                if (ClockView.CONTENT.equals(id)) {
                    clockView.setAsciiScale(scale);
                } else {
                    clockView.setElementScale(id, scale);
                }
                if (save) {
                    preferences.save(settings);
                }
            }

            @Override
            public void onSizeChangeFinished() {
                preferences.save(settings);
            }
        });
        FrameLayout.LayoutParams adjustmentPanelParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        adjustmentPanelParams.setMargins(margin, margin, margin, margin);
        root.addView(adjustmentPanel, adjustmentPanelParams);

        settingsPanel = createSettingsPanel();
        root.addView(settingsPanel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        setContentView(root);
        applySettings();
    }

    private SettingsPanel createSettingsPanel() {
        return new SettingsPanel(this, settings, backgroundStore,
                new SettingsPanel.Callback() {
                    @Override
                    public void onSettingsChanged() {
                        preferences.save(settings);
                        applySettings();
                    }

                    @Override
                    public void onBrightnessChanged() {
                        preferences.save(settings);
                        applyWindowSettings();
                    }

                    @Override
                    public void onImportImages() {
                        openImagePicker();
                    }

                    @Override
                    public void onChoosePreset() {
                        showPresetPicker();
                    }

                    @Override
                    public void onClose() {
                        closeSettings();
                    }
                });
    }

    private void showPresetPicker() {
        new PresetPickerDialog(this, settings.presetId, new PresetPickerDialog.Callback() {
            @Override
            public void onPresetSelected(int id) {
                switchPreset(id);
            }
        }).show();
    }

    private void switchPreset(int id) {
        if (id == settings.presetId) {
            return;
        }
        preferences.save(settings);
        settings = preferences.loadPreset(id);
        preferences.save(settings);
        adjustmentMode = false;
        clockView.setAdjustmentMode(false);
        adjustmentActions.setVisibility(View.GONE);
        adjustmentPanel.setVisibility(View.GONE);
        adjustmentPanel.clearSelection();
        root.removeView(settingsPanel);
        settingsPanel = createSettingsPanel();
        root.addView(settingsPanel, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        applySettings();
        showChrome();
    }

    private void configureWindow() {
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(attributes);
        }
        hideSystemUi();
    }

    private Button createChromeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        PillStyle.styleButton(button, false);
        button.setTextSize(14f);
        button.setAlpha(0.94f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(4), 0, dp(4), 0);
        button.setLayoutParams(params);
        return button;
    }

    private void applySettings() {
        if (settings.backgroundMode != ClockSettings.BACKGROUND_PRESET_DEFAULT
                && settings.resolveMissingBackgrounds(backgroundStore.getAvailableIds())) {
            preferences.save(settings);
        }
        clockView.configure(settings);
        backgroundView.configure(settings);
        applyWindowSettings();
        if (adjustButton != null) {
            boolean adjustable = settings.presetId == ClockSettings.PRESET_CLASSIC
                    || settings.presetId == ClockSettings.PRESET_ASCII
                    || ClockSettings.isSwissPreset(settings.presetId);
            adjustButton.setEnabled(adjustable);
            adjustButton.setAlpha(adjustable ? 0.94f : 0.4f);
        }
    }

    private void applyWindowSettings() {
        if (settings.keepScreenOn) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.screenBrightness = settings.brightness;
        getWindow().setAttributes(attributes);
    }

    private void showChrome() {
        if (adjustmentMode || settingsPanel.getVisibility() == View.VISIBLE) {
            return;
        }
        controls.setVisibility(View.VISIBLE);
        handler.removeCallbacks(hideControls);
        handler.postDelayed(hideControls, 4000L);
    }

    private void hideChrome() {
        handler.removeCallbacks(hideControls);
        controls.setVisibility(View.GONE);
    }

    private void openSettings() {
        hideChrome();
        settingsPanel.refreshBackgroundOptions();
        settingsPanel.setVisibility(View.VISIBLE);
        settingsPanel.requestFocus();
    }

    private void closeSettings() {
        settingsPanel.setVisibility(View.GONE);
        showChrome();
    }

    private void confirmResetLayout() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("复位当前布局？")
                .setMessage(settings.presetId == ClockSettings.PRESET_ASCII
                        ? "将矩阵整体大小恢复为 100%，背景和显示开关保持不变。"
                        : "将当前预设所有元素的位置和缩放恢复默认，背景和显示开关保持不变。")
                .setNegativeButton("取消", null)
                .setPositiveButton("复位", (confirm, which) -> {
                    clockView.resetLayout();
                    if (settings.presetId == ClockSettings.PRESET_ASCII) {
                        adjustmentPanel.setSelected(ClockView.CONTENT, clockView.getAsciiScale());
                    } else {
                        adjustmentPanel.clearSelection();
                    }
                    preferences.save(settings);
                    PillStyle.showToast(this, "已复位当前预设布局", Toast.LENGTH_SHORT);
                })
                .create();
        dialog.show();
        PillStyle.styleDialog(dialog);
    }

    private void enterAdjustmentMode() {
        adjustmentMode = true;
        hideChrome();
        clockView.setAdjustmentMode(true);
        FrameLayout.LayoutParams actionPlacement = (FrameLayout.LayoutParams) adjustmentActions.getLayoutParams();
        actionPlacement.gravity = ClockSettings.isSwissPreset(settings.presetId)
                ? Gravity.TOP | Gravity.START : Gravity.TOP | Gravity.END;
        adjustmentActions.setLayoutParams(actionPlacement);
        adjustmentActions.setVisibility(View.VISIBLE);
        FrameLayout.LayoutParams panelPlacement = (FrameLayout.LayoutParams) adjustmentPanel.getLayoutParams();
        panelPlacement.gravity = ClockSettings.isSwissPreset(settings.presetId)
                || settings.presetId == ClockSettings.PRESET_ASCII
                ? Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL : Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        adjustmentPanel.setLayoutParams(panelPlacement);
        if (settings.presetId == ClockSettings.PRESET_ASCII) {
            adjustmentPanel.setSelected(ClockView.CONTENT, clockView.getAsciiScale());
        } else {
            adjustmentPanel.clearSelection();
        }
        adjustmentPanel.setVisibility(View.VISIBLE);
    }

    private void exitAdjustmentMode() {
        preferences.save(settings);
        adjustmentMode = false;
        clockView.setAdjustmentMode(false);
        adjustmentActions.setVisibility(View.GONE);
        adjustmentPanel.setVisibility(View.GONE);
        adjustmentPanel.clearSelection();
        showChrome();
    }

    private void openImagePicker() {
        if (importing) {
            PillStyle.showToast(this, "请等待当前图片导入完成", Toast.LENGTH_SHORT);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_IMAGES);
        } catch (ActivityNotFoundException error) {
            PillStyle.showToast(this, "设备没有可用的系统文件选择器", Toast.LENGTH_LONG);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_IMAGES || resultCode != RESULT_OK || data == null) {
            return;
        }
        List<Uri> uris = new ArrayList<>();
        ClipData clipData = data.getClipData();
        if (clipData != null) {
            for (int i = 0; i < clipData.getItemCount(); i++) {
                uris.add(clipData.getItemAt(i).getUri());
            }
        } else if (data.getData() != null) {
            uris.add(data.getData());
        }
        if (uris.isEmpty()) {
            return;
        }

        importing = true;
        settingsPanel.setImporting(true);
        try {
            importExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    final BackgroundStore.ImportResult result =
                            backgroundStore.importImages(getContentResolver(), uris);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            onImportFinished(result);
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ignored) {
        }
    }

    private void onImportFinished(BackgroundStore.ImportResult result) {
        if (destroyed) {
            return;
        }
        importing = false;
        settingsPanel.setImporting(false);
        List<BackgroundStore.BackgroundItem> items = backgroundStore.getItems();
        if (settings.backgroundMode == ClockSettings.BACKGROUND_STATIC
                && settings.staticBackgroundId.isEmpty() && !items.isEmpty()) {
            settings.staticBackgroundId = items.get(items.size() - 1).id;
            preferences.save(settings);
        }
        settingsPanel.refreshBackgroundOptions();
        applySettings();

        String message;
        if (result.imported > 0 && result.failed == 0) {
            message = "已导入 " + result.imported + " 张图片";
        } else if (result.imported > 0) {
            message = "已导入 " + result.imported + " 张，" + result.failed + " 张失败："
                    + result.lastError;
        } else {
            message = "导入失败：" + result.lastError;
        }
        PillStyle.showToast(this, message, Toast.LENGTH_LONG);
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        applySettings();
        backgroundView.start();
        clockView.start();
        hideSystemUi();
    }

    @Override
    protected void onPause() {
        clockView.stop();
        backgroundView.stop();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        handler.removeCallbacks(hideControls);
        clockView.stop();
        backgroundView.release();
        importExecutor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (adjustmentMode) {
            exitAdjustmentMode();
        } else if (settingsPanel.getVisibility() == View.VISIBLE) {
            closeSettings();
        } else {
            super.onBackPressed();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
