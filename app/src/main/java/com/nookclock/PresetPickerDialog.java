package com.nookclock;

import android.app.Dialog;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;

final class PresetPickerDialog extends Dialog {
    private final int currentPreset;
    private final Callback callback;

    PresetPickerDialog(Context context, int currentPreset, Callback callback) {
        super(context);
        this.currentPreset = currentPreset;
        this.callback = callback;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(18), dp(22), dp(22));
        root.setBackground(PillStyle.capsule(getContext(), PillStyle.SURFACE, 30f));

        TextView title = new TextView(getContext());
        title.setText("选择预设");
        title.setTextColor(PillStyle.TEXT);
        title.setTextSize(24f);
        title.setPadding(dp(4), 0, dp(4), dp(16));
        root.addView(title);

        HorizontalScrollView scrollView = new HorizontalScrollView(getContext());
        scrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        scrollView.addView(row, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int id = 0; id <= ClockSettings.PRESET_SWISS_LIGHT; id++) {
            row.addView(createCard(id));
        }
        setContentView(root);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (getWindow() != null) {
            int width = Math.min(dp(940), Math.round(getContext().getResources().getDisplayMetrics().widthPixels * 0.92f));
            int height = Math.min(dp(390), Math.round(getContext().getResources().getDisplayMetrics().heightPixels * 0.86f));
            getWindow().setLayout(width, height);
            PillStyle.hideSystemUi(getWindow());
        }
    }

    private View createCard(final int id) {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(10));
        card.setBackground(PillStyle.interactive(getContext(), PillStyle.BLACK, PillStyle.BLACK, 26f));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callback.onPresetSelected(id);
                dismiss();
            }
        });

        ImageView image = new ImageView(getContext());
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setBackgroundColor(Color.BLACK);
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(6));
            }
        });
        image.setClipToOutline(true);
        image.setImageBitmap(id == 0 ? createClassicPreview() : loadPreview(id));
        card.addView(image, new LinearLayout.LayoutParams(dp(200), dp(112)));

        TextView name = new TextView(getContext());
        name.setText(presetName(id) + (id == currentPreset ? " · 当前" : ""));
        name.setTextColor(PillStyle.TEXT);
        name.setTextSize(16f);
        name.setPadding(dp(2), dp(10), dp(2), dp(4));
        card.addView(name);

        TextView detail = new TextView(getContext());
        detail.setText(presetDetail(id));
        detail.setTextColor(PillStyle.SECONDARY);
        detail.setTextSize(12f);
        detail.setPadding(dp(2), 0, dp(2), dp(4));
        card.addView(detail);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(220), ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(4), 0, dp(4), 0);
        card.setLayoutParams(params);
        return card;
    }

    private Bitmap loadPreview(int id) {
        AssetManager assets = getContext().getAssets();
        try {
            InputStream input = assets.open("previews/preset_" + id + ".png", AssetManager.ACCESS_STREAMING);
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 4;
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                return BitmapFactory.decodeStream(input, null, options);
            } finally {
                input.close();
            }
        } catch (IOException error) {
            return createClassicPreview();
        }
    }

    private Bitmap createClassicPreview() {
        Bitmap bitmap = Bitmap.createBitmap(320, 180, Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.BLACK);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        paint.setTextSize(72f);
        canvas.drawText("03:04", 160f, 110f, paint);
        return bitmap;
    }

    static String presetName(int id) {
        if (id == ClockSettings.PRESET_WIDE) {
            return "宽体堆叠";
        }
        if (id == ClockSettings.PRESET_ASCII) {
            return "ASCII 秒矩阵";
        }
        if (id == ClockSettings.PRESET_SWISS_LIGHT) {
            return "瑞士极简 · 白字";
        }
        if (ClockSettings.isSwissPreset(id)) {
            return "瑞士极简";
        }
        return "经典时钟";
    }

    private static String presetDetail(int id) {
        if (id == ClockSettings.PRESET_WIDE) {
            return "Oxanium · 固定布局";
        }
        if (id == ClockSettings.PRESET_ASCII) {
            return "Monocraft · 固定布局";
        }
        if (ClockSettings.isSwissPreset(id)) {
            return "Maple Mono · 可调整";
        }
        return "系统字体 · 可调整";
    }

    private int dp(int value) {
        return Math.round(value * getContext().getResources().getDisplayMetrics().density);
    }

    interface Callback {
        void onPresetSelected(int id);
    }
}
