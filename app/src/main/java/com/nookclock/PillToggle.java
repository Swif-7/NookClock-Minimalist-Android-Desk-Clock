package com.nookclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Checkable;
import android.widget.LinearLayout;
import android.widget.TextView;

final class PillToggle extends LinearLayout implements Checkable {
    private final TextView label;
    private final ToggleTrack track;
    private boolean checked;
    private OnCheckedChangeListener listener;

    PillToggle(Context context, String text, boolean initialState) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setClickable(true);
        setFocusable(true);
        setBackground(PillStyle.toggleBackground(context));
        int horizontal = PillStyle.dp(context, 18);
        setPadding(horizontal, 0, horizontal, 0);
        setMinimumHeight(PillStyle.dp(context, 56));

        label = new TextView(context);
        label.setText(text);
        label.setTextColor(PillStyle.TEXT);
        label.setTextSize(16f);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        addView(label, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        track = new ToggleTrack(context);
        track.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams trackParams = new LayoutParams(PillStyle.dp(context, 46), PillStyle.dp(context, 28));
        trackParams.setMargins(PillStyle.dp(context, 14), 0, 0, 0);
        addView(track, trackParams);

        checked = initialState;
        track.setChecked(initialState);
        super.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                toggle();
            }
        });
    }

    void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public void setChecked(boolean checked) {
        if (this.checked == checked) {
            return;
        }
        this.checked = checked;
        track.setChecked(checked);
        refreshDrawableState();
        if (listener != null) {
            listener.onCheckedChanged(this, checked);
        }
    }

    @Override
    public boolean isChecked() {
        return checked;
    }

    @Override
    public void toggle() {
        setChecked(!checked);
    }

    @Override
    protected int[] onCreateDrawableState(int extraSpace) {
        int[] state = super.onCreateDrawableState(extraSpace + 1);
        if (checked) {
            mergeDrawableStates(state, new int[]{android.R.attr.state_checked});
        }
        return state;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Switch");
        info.setCheckable(true);
        info.setChecked(checked);
        info.setClickable(true);
    }

    @Override
    public void onInitializeAccessibilityEvent(AccessibilityEvent event) {
        super.onInitializeAccessibilityEvent(event);
        event.setClassName("android.widget.Switch");
        event.setChecked(checked);
    }

    interface OnCheckedChangeListener {
        void onCheckedChanged(PillToggle toggle, boolean checked);
    }

    private static final class ToggleTrack extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean checked;

        ToggleTrack(Context context) {
            super(context);
        }

        void setChecked(boolean checked) {
            this.checked = checked;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            rect.set(0f, 0f, width, height);
            paint.setColor(checked ? PillStyle.ACCENT : PillStyle.GRAY_LIGHT);
            canvas.drawRoundRect(rect, height / 2f, height / 2f, paint);
            float knob = height - PillStyle.dp(getContext(), 8);
            float top = PillStyle.dp(getContext(), 4);
            float left = checked ? width - knob - top : top;
            rect.set(left, top, left + knob, top + knob);
            paint.setColor(checked ? PillStyle.ON_ACCENT : PillStyle.TEXT);
            canvas.drawOval(rect, paint);
        }
    }
}
