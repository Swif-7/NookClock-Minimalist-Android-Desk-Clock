package com.nookclock;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

final class AdjustmentPanel extends FrameLayout {
    private final TextView label;
    private final SeekBar sizeBar;
    private final Button decrease;
    private final Button increase;
    private final Callback callback;
    private String selectedId;
    private float scale = 1f;

    AdjustmentPanel(Context context, Callback callback) {
        super(context);
        this.callback = callback;
        setBackground(PillStyle.capsule(context, PillStyle.SURFACE, 30f));
        setPadding(PillStyle.dp(context, 12), PillStyle.dp(context, 8),
                PillStyle.dp(context, 12), PillStyle.dp(context, 8));
        setVisibility(GONE);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        addView(content, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        label = new TextView(context);
        label.setText("选择元素");
        label.setTextColor(PillStyle.SECONDARY);
        label.setTextSize(15f);
        label.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        label.setSingleLine(true);
        int labelInset = PillStyle.dp(context, 8);
        label.setPadding(labelInset, 0, labelInset, 0);
        content.addView(label, new LinearLayout.LayoutParams(
                PillStyle.dp(context, 144), LayoutParams.WRAP_CONTENT));

        decrease = createStepButton("−");
        decrease.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                step(-0.1f);
            }
        });
        content.addView(decrease, stepParams(context));

        sizeBar = new SeekBar(context);
        PillStyle.styleSeekBar(sizeBar);
        sizeBar.setMax(200);
        sizeBar.setProgress(50);
        sizeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser || selectedId == null) {
                    return;
                }
                scale = (progress + 50) / 100f;
                updateLabel();
                AdjustmentPanel.this.callback.onSizeChanged(selectedId, scale, false);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (selectedId != null) {
                    AdjustmentPanel.this.callback.onSizeChangeFinished();
                }
            }
        });
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                PillStyle.dp(context, 160), LayoutParams.WRAP_CONTENT);
        barParams.setMargins(PillStyle.dp(context, 8), 0, PillStyle.dp(context, 8), 0);
        content.addView(sizeBar, barParams);

        increase = createStepButton("+");
        increase.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                step(0.1f);
            }
        });
        content.addView(increase, stepParams(context));
        clearSelection();
    }

    void setSelected(String id, float scale) {
        selectedId = id;
        this.scale = scale;
        label.setTextColor(PillStyle.TEXT);
        sizeBar.setEnabled(true);
        decrease.setEnabled(true);
        increase.setEnabled(true);
        sizeBar.setProgress(Math.round(scale * 100f) - 50);
        updateLabel();
    }

    void setScale(float scale) {
        this.scale = scale;
        sizeBar.setProgress(Math.round(scale * 100f) - 50);
        updateLabel();
    }

    void clearSelection() {
        selectedId = null;
        scale = 1f;
        label.setText("选择元素");
        label.setTextColor(PillStyle.SECONDARY);
        sizeBar.setEnabled(false);
        decrease.setEnabled(false);
        increase.setEnabled(false);
        sizeBar.setProgress(50);
    }

    private void step(float delta) {
        if (selectedId == null) {
            return;
        }
        scale = Math.max(0.5f, Math.min(2.5f, scale + delta));
        setScale(scale);
        callback.onSizeChanged(selectedId, scale, true);
    }

    private void updateLabel() {
        if (selectedId != null) {
            label.setText(ClockView.elementName(selectedId) + " · " + Math.round(scale * 100f) + "%");
        }
    }

    private Button createStepButton(String text) {
        Button button = new Button(getContext());
        button.setText(text);
        button.setTextSize(18f);
        PillStyle.styleButton(button, false);
        button.setMinHeight(PillStyle.dp(getContext(), 40));
        button.setMinimumHeight(PillStyle.dp(getContext(), 40));
        button.setPadding(0, 0, 0, 0);
        return button;
    }

    private static LinearLayout.LayoutParams stepParams(Context context) {
        return new LinearLayout.LayoutParams(PillStyle.dp(context, 40), PillStyle.dp(context, 40));
    }

    interface Callback {
        void onSizeChanged(String id, float scale, boolean save);

        void onSizeChangeFinished();
    }
}
