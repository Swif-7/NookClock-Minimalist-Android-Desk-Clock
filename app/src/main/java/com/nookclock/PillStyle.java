package com.nookclock;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

final class PillStyle {
    static final int BLACK = Color.BLACK;
    static final int WHITE = Color.WHITE;
    static final int GRAY_DARK = Color.rgb(32, 32, 32);
    static final int GRAY_LIGHT = Color.rgb(138, 138, 138);

    static final int TEXT = WHITE;
    static final int SECONDARY = GRAY_LIGHT;
    static final int ACCENT = WHITE;
    static final int ON_ACCENT = BLACK;
    static final int SURFACE = GRAY_DARK;
    static final int RAISED = BLACK;
    static final int PRESSED = BLACK;
    static final int DANGER = WHITE;

    private PillStyle() {
    }

    static GradientDrawable capsule(Context context, int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    static Drawable interactive(Context context, int normal, int pressed, float radiusDp) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},
                capsule(context, SURFACE, radiusDp));
        states.addState(new int[]{android.R.attr.state_pressed},
                capsule(context, pressed, radiusDp));
        states.addState(new int[]{}, capsule(context, normal, radiusDp));
        int ripple = normal == WHITE ? 0x26000000 : 0x2EFFFFFF;
        return new RippleDrawable(ColorStateList.valueOf(ripple), states,
                capsule(context, normal == WHITE ? BLACK : WHITE, radiusDp));
    }

    static StateListDrawable toggleBackground(Context context) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                capsule(context, BLACK, 28f));
        states.addState(new int[]{android.R.attr.state_checked},
                capsule(context, BLACK, 28f));
        states.addState(new int[]{}, capsule(context, BLACK, 28f));
        return states;
    }

    static void styleButton(Button button, boolean primary) {
        Context context = button.getContext();
        int normal = primary ? WHITE : BLACK;
        button.setBackground(interactive(context, normal, normal, 28f));
        button.setTextColor(primary ? ON_ACCENT : TEXT);
        button.setTextSize(15f);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(context, 48));
        button.setMinimumHeight(dp(context, 48));
        button.setMinWidth(dp(context, 64));
        button.setPadding(dp(context, 20), 0, dp(context, 20), 0);
        button.setStateListAnimator(null);
        button.setClipToOutline(true);
    }

    static void styleDangerButton(Button button) {
        styleButton(button, false);
        button.setBackground(interactive(button.getContext(), BLACK, BLACK, 24f));
        button.setTextColor(DANGER);
        button.setMinHeight(dp(button.getContext(), 40));
        button.setMinimumHeight(dp(button.getContext(), 40));
    }

    static void styleRow(View view) {
        Context context = view.getContext();
        view.setBackground(interactive(context, RAISED, PRESSED, 28f));
        view.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        view.setMinimumHeight(dp(context, 56));
    }

    static void styleSection(LinearLayout section) {
        Context context = section.getContext();
        section.setBackground(capsule(context, SURFACE, 30f));
        section.setPadding(dp(context, 14), dp(context, 14), dp(context, 14), dp(context, 14));
        section.setClipToOutline(true);
    }

    static void styleScroll(ScrollView scrollView) {
        Context context = scrollView.getContext();
        scrollView.setBackground(capsule(context, BLACK, 32f));
        scrollView.setClipToOutline(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
    }

    static void styleSpinner(PillSpinner spinner, boolean embedded) {
        Context context = spinner.getContext();
        if (!embedded) {
            spinner.setBackground(interactive(context, RAISED, PRESSED, 28f));
        } else {
            spinner.setBackgroundColor(Color.TRANSPARENT);
        }
        spinner.setPadding(dp(context, embedded ? 8 : 18), 0, dp(context, 36), 0);
        spinner.setMinimumHeight(dp(context, 52));
        spinner.setPopupBackgroundDrawable(capsule(context, SURFACE, 26f));
        spinner.setDropDownVerticalOffset(dp(context, 6));
    }

    static ArrayAdapter<String> createAdapter(final Context context, String[] entries) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(context, 0, entries) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = textView(convertView, false);
                view.setText(getItem(position));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = textView(convertView, true);
                view.setText(getItem(position));
                return view;
            }

            private TextView textView(View convertView, boolean dropdown) {
                TextView view = convertView instanceof TextView
                        ? (TextView) convertView : new TextView(context);
                view.setTextSize(16f);
                view.setTextColor(TEXT);
                view.setSingleLine(true);
                view.setEllipsize(TextUtils.TruncateAt.END);
                view.setGravity(dropdown
                        ? Gravity.CENTER_VERTICAL | Gravity.START
                        : Gravity.CENTER_VERTICAL | Gravity.END);
                view.setPadding(dp(context, dropdown ? 20 : 0), 0,
                        dp(context, dropdown ? 20 : 0), 0);
                view.setMinHeight(dp(context, dropdown ? 52 : 48));
                if (dropdown) {
                    view.setBackground(interactive(context, Color.TRANSPARENT, PRESSED, 24f));
                } else {
                    view.setBackgroundColor(Color.TRANSPARENT);
                }
                return view;
            }
        };
        return adapter;
    }

    static void styleSeekBar(SeekBar seekBar) {
        Context context = seekBar.getContext();
        GradientDrawable track = capsule(context, GRAY_LIGHT, 5f);
        track.setSize(-1, dp(context, 10));
        GradientDrawable progress = capsule(context, ACCENT, 5f);
        progress.setSize(-1, dp(context, 10));
        ClipDrawable clip = new ClipDrawable(progress, Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{track, clip});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        seekBar.setProgressDrawable(layers);
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(TEXT);
        thumb.setSize(dp(context, 10), dp(context, 10));
        seekBar.setThumb(thumb);
        seekBar.setSplitTrack(false);
        seekBar.setThumbOffset(0);
        seekBar.setPadding(0, 0, 0, 0);
        seekBar.setMinimumHeight(dp(context, 24));
    }

    static void hideSystemUi(Window window) {
        if (window != null) {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    static void styleDialog(AlertDialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) {
            hideSystemUi(window);
            window.setBackgroundDrawable(capsule(dialog.getContext(), SURFACE, 30f));
        }
        TextView title = dialog.findViewById(android.R.id.title);
        TextView message = dialog.findViewById(android.R.id.message);
        if (title != null) {
            title.setTextColor(TEXT);
        }
        if (message != null) {
            message.setTextColor(SECONDARY);
        }
        Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        Button neutral = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        if (positive != null) {
            styleButton(positive, true);
        }
        if (negative != null) {
            styleButton(negative, false);
        }
        if (neutral != null) {
            styleButton(neutral, false);
        }
    }

    static void showToast(Context context, String message, int duration) {
        TextView view = new TextView(context);
        view.setText(message);
        view.setTextColor(ON_ACCENT);
        view.setTextSize(15f);
        view.setGravity(Gravity.CENTER);
        view.setMaxLines(3);
        view.setPadding(dp(context, 22), dp(context, 12), dp(context, 22), dp(context, 12));
        view.setBackground(capsule(context, WHITE, 28f));
        Toast toast = new Toast(context);
        toast.setView(view);
        toast.setDuration(duration);
        toast.show();
    }

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
