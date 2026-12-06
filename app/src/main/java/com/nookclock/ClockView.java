package com.nookclock;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ClockView extends View {
    public static final String CONTENT = "content";
    public static final String TIME = "time";
    public static final String SECONDS = "seconds";
    public static final String MERIDIEM = "meridiem";
    public static final String DATE = "date";
    public static final String WEEKDAY = "weekday";

    private final Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint detailPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint widePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint asciiPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint swissTimePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint swissDetailPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint presetLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect wideTextBounds = new Rect();
    private final WideRowState[] wideRows = {
            new WideRowState(1, 520), new WideRowState(-1, 460), new WideRowState(1, 360)
    };
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Date currentDate = new Date();
    private final RectF selectionBounds = new RectF();

    private final Element timeElement = new Element(TIME);
    private final Element secondsElement = new Element(SECONDS);
    private final Element meridiemElement = new Element(MERIDIEM);
    private final Element dateElement = new Element(DATE);
    private final Element weekdayElement = new Element(WEEKDAY);
    private final Element[] elements = {
            timeElement, secondsElement, meridiemElement, dateElement, weekdayElement
    };

    private final SimpleDateFormat hourMinute24;
    private final SimpleDateFormat hourMinute12;
    private final SimpleDateFormat hour24;
    private final SimpleDateFormat hour12;
    private final SimpleDateFormat minuteFormat;
    private final SimpleDateFormat secondFormat;
    private final SimpleDateFormat meridiemFormat;
    private final SimpleDateFormat dateFormat;
    private final SimpleDateFormat weekdayFormat;
    private final SimpleDateFormat swissDateFormat;

    private ClockSettings settings = new ClockSettings();
    private Typeface clockTypeface = Typeface.create("sans-serif-light", Typeface.NORMAL);
    private OnElementAdjustmentListener adjustmentListener;
    private boolean running;
    private boolean adjustmentMode;
    private boolean dragging;
    private String selectedElement;
    private float lastTouchX;
    private float lastTouchY;
    private float padding;
    private float sectionGap;
    private float selectionRadius;

    private String hourMinuteText = "";
    private String hourText = "";
    private String minuteText = "";

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) {
                return;
            }
            updateTimeText();
            invalidate();
            scheduleNextTick();
        }
    };

    public ClockView(Context context) {
        super(context);
        Locale locale = Locale.getDefault();
        hourMinute24 = new SimpleDateFormat("HH:mm", locale);
        hourMinute12 = new SimpleDateFormat("hh:mm", locale);
        hour24 = new SimpleDateFormat("HH", locale);
        hour12 = new SimpleDateFormat("hh", locale);
        minuteFormat = new SimpleDateFormat("mm", locale);
        secondFormat = new SimpleDateFormat("ss", locale);
        meridiemFormat = new SimpleDateFormat("a", locale);
        dateFormat = new SimpleDateFormat("M月d日", locale);
        weekdayFormat = new SimpleDateFormat("EEEE", locale);
        swissDateFormat = new SimpleDateFormat("yyyy.MM.dd", locale);

        float density = getResources().getDisplayMetrics().density;
        padding = 24f * density;
        sectionGap = 12f * density;
        selectionRadius = 12f * density;
        timePaint.setColor(PillStyle.WHITE);
        detailPaint.setColor(PillStyle.GRAY_LIGHT);
        timePaint.setTypeface(clockTypeface);
        detailPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        timePaint.setShadowLayer(4f * density, 0f, 2f * density, 0xAA000000);
        detailPaint.setShadowLayer(3f * density, 0f, 1f * density, 0xAA000000);
        selectionPaint.setStyle(Paint.Style.STROKE);
        selectionPaint.setStrokeWidth(1.5f * density);
        selectionPaint.setColor(PillStyle.WHITE);
        widePaint.setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/Oxanium-ExtraBold.ttf"));
        asciiPaint.setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/Monocraft-Black.ttf"));
        Typeface mapleMono = Typeface.createFromAsset(context.getAssets(), "fonts/MapleMono-Regular.ttf");
        swissTimePaint.setTypeface(mapleMono);
        swissTimePaint.setColor(Color.rgb(10, 10, 10));
        swissDetailPaint.setTypeface(mapleMono);
        swissDetailPaint.setColor(Color.rgb(85, 85, 85));
        presetLinePaint.setColor(PillStyle.WHITE);
        presetLinePaint.setStrokeWidth(3f * density);
        setClickable(true);
        setFocusable(true);
        updateTimeText();
    }

    public void configure(ClockSettings newSettings) {
        if (settings.presetId != newSettings.presetId) {
            resetWideRows();
        }
        settings = newSettings;
        updateTimeText();
        scheduleNextTick();
        invalidate();
    }

    public void setAdjustmentListener(OnElementAdjustmentListener listener) {
        adjustmentListener = listener;
    }

    public void setAdjustmentMode(boolean enabled) {
        adjustmentMode = enabled;
        dragging = false;
        if (!enabled) {
            selectedElement = null;
        }
        invalidate();
    }

    public float getElementScale(String id) {
        return layoutFor(id).scale;
    }

    public float getAsciiScale() {
        return settings.asciiScale;
    }

    public void setAsciiScale(float scale) {
        settings.asciiScale = Math.max(0.5f, Math.min(2.5f, scale));
        invalidate();
    }

    public void resetLayout() {
        dragging = false;
        selectedElement = null;
        if (settings.presetId == ClockSettings.PRESET_ASCII) {
            settings.asciiScale = 1f;
        }
        for (Element element : elements) {
            layoutFor(element.id).reset();
        }
        invalidate();
    }

    public void setElementScale(String id, float scale) {
        ClockElementLayout layout = layoutFor(id);
        layout.scale = Math.max(0.5f, Math.min(2.5f, scale));
        invalidate();
    }

    public void setClockTypeface(Typeface typeface) {
        clockTypeface = typeface == null
                ? Typeface.create("sans-serif-light", Typeface.NORMAL) : typeface;
        timePaint.setTypeface(clockTypeface);
        invalidate();
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        updateTimeText();
        invalidate();
        scheduleNextTick();
    }

    public void stop() {
        running = false;
        handler.removeCallbacks(tick);
        stopWideAnimations();
    }

    private void scheduleNextTick() {
        handler.removeCallbacks(tick);
        if (!running) {
            return;
        }
        long now = System.currentTimeMillis();
        long interval = settings.showSeconds ? 1000L : 60_000L;
        long delay = interval - now % interval + 30L;
        handler.postDelayed(tick, delay);
    }

    private void updateTimeText() {
        currentDate.setTime(System.currentTimeMillis());
        hourMinuteText = (settings.is24Hour ? hourMinute24 : hourMinute12).format(currentDate);
        hourText = (settings.is24Hour ? hour24 : hour12).format(currentDate);
        minuteText = minuteFormat.format(currentDate);
        timeElement.visible = true;
        secondsElement.text = secondFormat.format(currentDate);
        secondsElement.visible = settings.showSeconds;
        meridiemElement.text = meridiemFormat.format(currentDate);
        meridiemElement.visible = !settings.is24Hour;
        dateElement.text = dateFormat.format(currentDate);
        dateElement.visible = settings.showDate;
        weekdayElement.text = weekdayFormat.format(currentDate);
        weekdayElement.visible = settings.showWeekday;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (settings.presetId == ClockSettings.PRESET_WIDE) {
            drawWideStack(canvas);
            return;
        }
        if (settings.presetId == ClockSettings.PRESET_ASCII) {
            drawAsciiMatrix(canvas);
            return;
        }
        if (ClockSettings.isSwissPreset(settings.presetId)) {
            drawSwiss(canvas);
            return;
        }
        selectionPaint.setColor(PillStyle.WHITE);
        layoutElements();
        for (Element element : elements) {
            if (!element.visible) {
                continue;
            }
            drawElement(canvas, element);
            if (adjustmentMode && element.id.equals(selectedElement)) {
                float expand = PillStyle.dp(getContext(), 10);
                selectionBounds.set(element.bounds.left - expand, element.bounds.top - expand,
                        element.bounds.right + expand, element.bounds.bottom + expand);
                canvas.drawRoundRect(selectionBounds, selectionRadius, selectionRadius, selectionPaint);
            }
        }
    }

    private void layoutElements() {
        for (Element element : elements) {
            element.layout = layoutFor(element.id);
        }
        float left = padding;
        float right = Math.max(left + 1f, getWidth() - padding);
        float contentWidth = right - left;
        float contentHeight = Math.max(1f, getHeight() - 2f * padding);
        boolean hasDetail = dateElement.visible || weekdayElement.visible;
        float detailHeight = 0f;
        float detailWidthLimit = contentWidth * (dateElement.visible && weekdayElement.visible ? 0.45f : 1f);
        if (dateElement.visible) {
            measure(dateElement, fitTextSize(detailPaint, dateElement.text,
                    detailWidthLimit, contentHeight * 0.10f));
            detailHeight = Math.max(detailHeight, dateElement.height);
        }
        if (weekdayElement.visible) {
            measure(weekdayElement, fitTextSize(detailPaint, weekdayElement.text,
                    detailWidthLimit, contentHeight * 0.10f));
            detailHeight = Math.max(detailHeight, weekdayElement.height);
        }
        float detailGap = hasDetail ? sectionGap : 0f;
        float availableTimeHeight = Math.max(1f, contentHeight - detailHeight - detailGap);
        if (settings.verticalTime) {
            layoutVertical(left, right, contentWidth, contentHeight,
                    availableTimeHeight, detailHeight, detailGap);
        } else {
            layoutHorizontal(left, right, contentWidth, contentHeight,
                    availableTimeHeight, detailHeight, detailGap);
        }
        for (Element element : elements) {
            if (element.visible && element.layout.positioned) {
                element.centerX = element.layout.x * getWidth();
                element.centerY = element.layout.y * getHeight();
            }
        }
    }

    private void layoutHorizontal(float left, float right, float contentWidth, float contentHeight,
                                  float availableTimeHeight, float detailHeight, float detailGap) {
        boolean hasSuffix = secondsElement.visible || meridiemElement.visible;
        measure(timeElement, fitTextSize(timePaint, hourMinuteText,
                contentWidth * (hasSuffix ? 0.72f : 1f), availableTimeHeight));
        float suffixSize = timeElement.baseSize * 0.26f;
        measureSuffix(secondsElement, suffixSize);
        measureSuffix(meridiemElement, suffixSize);
        float rowWidth = rowWidth(timeElement, secondsElement, meridiemElement, sectionGap);
        if (rowWidth > contentWidth) {
            float factor = contentWidth / rowWidth;
            measure(timeElement, timeElement.baseSize * factor);
            measureSuffix(secondsElement, secondsElement.baseSize * factor);
            measureSuffix(meridiemElement, meridiemElement.baseSize * factor);
            rowWidth = rowWidth(timeElement, secondsElement, meridiemElement, sectionGap);
        }
        float rowHeight = Math.max(timeElement.height,
                Math.max(visibleHeight(secondsElement), visibleHeight(meridiemElement)));
        float detailWidth = rowWidth(dateElement, weekdayElement, null, sectionGap * 2f);
        float totalHeight = rowHeight + detailHeight + detailGap;
        float startY = padding + Math.max(0f, (contentHeight - totalHeight) / 2f);
        float detailTop = settings.dateOnTop && detailHeight > 0f ? startY : startY + rowHeight + detailGap;
        float rowTop = settings.dateOnTop && detailHeight > 0f ? startY + detailHeight + detailGap : startY;
        placeRow(new Element[]{timeElement, secondsElement, meridiemElement},
                alignedBlockLeft(left, right, rowWidth), rowTop + rowHeight / 2f, sectionGap);
        placeRow(new Element[]{dateElement, weekdayElement},
                alignedBlockLeft(left, right, detailWidth), detailTop + detailHeight / 2f, sectionGap * 2f);
    }

    private void layoutVertical(float left, float right, float contentWidth, float contentHeight,
                                float availableTimeHeight, float detailHeight, float detailGap) {
        measure(timeElement, fitTextSize(timePaint, "00", contentWidth, availableTimeHeight * 0.34f));
        float suffixSize = timeElement.baseSize * 0.26f;
        measureSuffix(secondsElement, suffixSize);
        measureSuffix(meridiemElement, suffixSize);
        float suffixGap = secondsElement.visible || meridiemElement.visible ? sectionGap * 0.5f : 0f;
        float suffixWidth = rowWidth(secondsElement, meridiemElement, null, sectionGap);
        float suffixHeight = Math.max(visibleHeight(secondsElement), visibleHeight(meridiemElement));
        float detailWidth = rowWidth(dateElement, weekdayElement, null, sectionGap * 2f);
        float totalHeight = timeElement.height + suffixGap + suffixHeight + detailHeight + detailGap;
        float startY = padding + Math.max(0f, (contentHeight - totalHeight) / 2f);
        float detailTop = settings.dateOnTop && detailHeight > 0f ? startY
                : startY + timeElement.height + suffixGap + suffixHeight + detailGap;
        float timeTop = settings.dateOnTop && detailHeight > 0f ? startY + detailHeight + detailGap : startY;
        timeElement.centerX = alignedCenter(left, right, timeElement.width);
        timeElement.centerY = timeTop + timeElement.height / 2f;
        float suffixTop = timeTop + timeElement.height + suffixGap;
        placeRow(new Element[]{secondsElement, meridiemElement},
                alignedBlockLeft(left, right, suffixWidth), suffixTop + suffixHeight / 2f, sectionGap);
        placeRow(new Element[]{dateElement, weekdayElement},
                alignedBlockLeft(left, right, detailWidth), detailTop + detailHeight / 2f, sectionGap * 2f);
    }

    private void measureSuffix(Element element, float size) {
        if (element.visible) {
            measure(element, size);
        }
    }

    private static float rowWidth(Element first, Element second, Element third, float gap) {
        Element[] row = third == null ? new Element[]{first, second} : new Element[]{first, second, third};
        float width = 0f;
        int count = 0;
        for (Element element : row) {
            if (element.visible) {
                width += element.width + (count > 0 ? gap : 0f);
                count++;
            }
        }
        return width;
    }

    private void placeRow(Element[] row, float left, float centerY, float gap) {
        float cursor = left;
        boolean placed = false;
        for (Element element : row) {
            if (!element.visible) {
                continue;
            }
            if (placed) {
                cursor += gap;
            }
            element.centerX = cursor + element.width / 2f;
            element.centerY = centerY;
            cursor += element.width;
            placed = true;
        }
    }

    private void measure(Element element, float size) {
        Paint paint = element.id.equals(TIME) ? timePaint : detailPaint;
        paint.setTextSize(size);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float textHeight = metrics.descent - metrics.ascent;
        element.baseSize = size;
        if (element.id.equals(TIME) && settings.verticalTime) {
            element.width = Math.max(paint.measureText(hourText), paint.measureText(minuteText));
            element.height = textHeight * 0.92f + textHeight;
        } else {
            element.width = paint.measureText(element.id.equals(TIME) ? hourMinuteText : element.text);
            element.height = textHeight;
        }
    }

    private void drawElement(Canvas canvas, Element element) {
        Paint paint = ClockSettings.isSwissPreset(settings.presetId)
                ? (element.id.equals(TIME) ? swissTimePaint : swissDetailPaint)
                : (element.id.equals(TIME) ? timePaint : detailPaint);
        float size = element.baseSize * element.layout.scale;
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.LEFT);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float textHeight = metrics.descent - metrics.ascent;
        float width;
        float height;
        if (element.id.equals(TIME) && settings.verticalTime) {
            width = Math.max(paint.measureText(hourText), paint.measureText(minuteText));
            float lineStep = textHeight * 0.92f;
            height = lineStep + textHeight;
            float firstCenter = element.centerY - height / 2f + textHeight / 2f;
            drawCenteredText(canvas, hourText, paint, element.centerX, firstCenter);
            drawCenteredText(canvas, minuteText, paint, element.centerX, firstCenter + lineStep);
        } else {
            String text = element.id.equals(TIME) ? hourMinuteText : element.text;
            width = paint.measureText(text);
            height = textHeight;
            drawCenteredText(canvas, text, paint, element.centerX, element.centerY);
        }
        element.bounds.set(element.centerX - width / 2f, element.centerY - height / 2f,
                element.centerX + width / 2f, element.centerY + height / 2f);
    }

    private static void drawCenteredText(Canvas canvas, String text, Paint paint,
                                         float centerX, float centerY) {
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = centerY - (metrics.ascent + metrics.descent) / 2f;
        canvas.drawText(text, centerX - paint.measureText(text) / 2f, baseline, paint);
    }

    private float alignedBlockLeft(float left, float right, float width) {
        if (settings.alignment == 0) {
            return left;
        }
        if (settings.alignment == 2) {
            return right - width;
        }
        return left + (right - left - width) / 2f;
    }

    private float alignedCenter(float left, float right, float width) {
        return alignedBlockLeft(left, right, width) + width / 2f;
    }

    private static float visibleHeight(Element element) {
        return element.visible ? element.height : 0f;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!adjustmentMode || settings.presetId == ClockSettings.PRESET_ASCII) {
            return super.onTouchEvent(event);
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                Element element = findElementAt(event.getX(), event.getY());
                if (element != null) {
                    selectedElement = element.id;
                    dragging = true;
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                    if (adjustmentListener != null) {
                        adjustmentListener.onElementSelected(element.id);
                    }
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging && selectedElement != null) {
                    Element selected = elementFor(selectedElement);
                    float dx = event.getX() - lastTouchX;
                    float dy = event.getY() - lastTouchY;
                    moveElement(selected, dx, dy);
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (dragging && adjustmentListener != null) {
                    adjustmentListener.onElementAdjusted(selectedElement);
                }
                dragging = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                return true;
            default:
                return true;
        }
    }

    private Element findElementAt(float x, float y) {
        float slop = PillStyle.dp(getContext(), 12);
        for (int i = elements.length - 1; i >= 0; i--) {
            Element element = elements[i];
            if (element.visible && x >= element.bounds.left - slop && x <= element.bounds.right + slop
                    && y >= element.bounds.top - slop && y <= element.bounds.bottom + slop) {
                return element;
            }
        }
        return null;
    }

    private void moveElement(Element element, float dx, float dy) {
        float halfWidth = element.bounds.width() / 2f;
        float halfHeight = element.bounds.height() / 2f;
        float margin = PillStyle.dp(getContext(), 8);
        float minX = halfWidth + margin;
        float maxX = getWidth() - halfWidth - margin;
        float minY = halfHeight + margin;
        float maxY = getHeight() - halfHeight - margin;
        float newX = element.centerX + dx;
        float newY = element.centerY + dy;
        element.centerX = minX <= maxX ? Math.max(minX, Math.min(maxX, newX)) : getWidth() / 2f;
        element.centerY = minY <= maxY ? Math.max(minY, Math.min(maxY, newY)) : getHeight() / 2f;
        element.layout.positioned = true;
        element.layout.x = getWidth() == 0 ? 0.5f : element.centerX / getWidth();
        element.layout.y = getHeight() == 0 ? 0.5f : element.centerY / getHeight();
        invalidate();
    }

    private Element elementFor(String id) {
        for (Element element : elements) {
            if (element.id.equals(id)) {
                return element;
            }
        }
        throw new IllegalArgumentException("Unknown clock element: " + id);
    }

    private ClockElementLayout layoutFor(String id) {
        if (TIME.equals(id)) {
            return settings.timeLayout;
        }
        if (SECONDS.equals(id)) {
            return settings.secondsLayout;
        }
        if (MERIDIEM.equals(id)) {
            return settings.meridiemLayout;
        }
        if (DATE.equals(id)) {
            return settings.dateLayout;
        }
        if (WEEKDAY.equals(id)) {
            return settings.weekdayLayout;
        }
        throw new IllegalArgumentException("Unknown clock element: " + id);
    }

    public static String elementName(String id) {
        if (CONTENT.equals(id)) {
            return "整体";
        }
        if (TIME.equals(id)) {
            return "时间";
        }
        if (SECONDS.equals(id)) {
            return "秒";
        }
        if (MERIDIEM.equals(id)) {
            return "上午 / 下午";
        }
        if (DATE.equals(id)) {
            return "日期";
        }
        if (WEEKDAY.equals(id)) {
            return "星期";
        }
        return "选择元素";
    }

    private static final String[][] MATRIX_DIGITS = {
            {"111", "101", "101", "101", "111"},
            {"010", "110", "010", "010", "111"},
            {"111", "001", "111", "100", "111"},
            {"111", "001", "111", "001", "111"},
            {"101", "101", "111", "001", "001"},
            {"111", "100", "111", "001", "111"},
            {"111", "100", "111", "101", "111"},
            {"111", "001", "001", "001", "001"},
            {"111", "101", "111", "101", "111"},
            {"111", "101", "111", "001", "111"}
    };

    private void drawWideStack(Canvas canvas) {
        canvas.drawColor(settings.backgroundMode == ClockSettings.BACKGROUND_PRESET_DEFAULT
                ? Color.rgb(232, 232, 228) : 0xDDE8E8E4);
        float sx = getWidth() / 1280f;
        float sy = getHeight() / 720f;
        canvas.save();
        canvas.scale(sx, sy);
        syncWideValues();
        String[] labels = {"h", "min", "sec"};
        int[] colors = {Color.rgb(185, 185, 180), Color.rgb(133, 133, 129), Color.rgb(5, 5, 5)};
        String[] values = {hourText, minuteText, secondsElement.text};
        for (int i = 0; i < wideRows.length; i++) {
            WideRowState row = wideRows[i];
            if (row.progress < 1f) {
                drawWideNumber(canvas, row.previous, i, colors[i], row.direction * row.progress * 240f);
                drawWideNumber(canvas, row.current, i, colors[i], -row.direction * (1f - row.progress) * 240f);
            } else {
                drawWideNumber(canvas, values[i], i, colors[i], 0f);
            }
        }
        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                presetLinePaint.setColor(Color.rgb(247, 247, 244));
                presetLinePaint.setStrokeWidth(2f);
                canvas.drawLine(0f, i * 240f, 1280f, i * 240f, presetLinePaint);
            }
            drawPresetText(canvas, labels[i], 1190f, i * 240f + 38f,
                    swissDetailPaint, colors[i], 26f, Paint.Align.RIGHT);
        }
        canvas.restore();
    }

    private void drawWideNumber(Canvas canvas, String value, int rowIndex, int color, float offset) {
        float rowHeight = 240f;
        float top = rowIndex * rowHeight;
        canvas.save();
        canvas.clipRect(0f, top, 1280f, top + rowHeight);
        widePaint.setTextSize(320f);
        widePaint.setTextAlign(Paint.Align.CENTER);
        widePaint.setColor(color);
        widePaint.getTextBounds(value, 0, value.length(), wideTextBounds);
        float width = Math.max(1f, widePaint.measureText(value));
        float height = Math.max(1f, wideTextBounds.height());
        float targetHeight = rowHeight / 0.71f;
        canvas.translate(640f, top + offset);
        canvas.scale(720f / width, targetHeight / height);
        canvas.drawText(value, 0f, -wideTextBounds.top, widePaint);
        canvas.restore();
    }

    private void syncWideValues() {
        String[] values = {hourText, minuteText, secondsElement.text};
        for (int i = 0; i < wideRows.length; i++) {
            WideRowState row = wideRows[i];
            if (row.current == null) {
                row.current = values[i];
                row.previous = values[i];
                row.progress = 1f;
            } else if (!row.current.equals(values[i])) {
                row.previous = row.current;
                row.current = values[i];
                animateWideRow(row);
            }
        }
    }

    private void animateWideRow(final WideRowState row) {
        if (row.animator != null) {
            row.animator.cancel();
        }
        row.progress = 0f;
        if (!running) {
            row.progress = 1f;
            return;
        }
        row.animator = ValueAnimator.ofFloat(0f, 1f);
        row.animator.setDuration(row.duration);
        row.animator.setInterpolator(new DecelerateInterpolator());
        row.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                row.progress = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        row.animator.start();
    }

    private void resetWideRows() {
        for (WideRowState row : wideRows) {
            if (row.animator != null) {
                row.animator.cancel();
                row.animator = null;
            }
            row.current = null;
            row.previous = null;
            row.progress = 1f;
        }
    }

    private void stopWideAnimations() {
        for (WideRowState row : wideRows) {
            if (row.animator != null) {
                row.animator.cancel();
                row.animator = null;
            }
            row.progress = 1f;
        }
    }

    private void drawAsciiMatrix(Canvas canvas) {
        canvas.drawColor(settings.backgroundMode == ClockSettings.BACKGROUND_PRESET_DEFAULT
                ? Color.rgb(16, 16, 16) : 0xDD101010);
        canvas.save();
        canvas.scale(getWidth() / 1280f, getHeight() / 720f);
        canvas.scale(settings.asciiScale, settings.asciiScale, 640f, 360f);
        String digits = hourText + minuteText;
        int second = Integer.parseInt(secondsElement.text);
        for (int col = 0; col < 12; col++) {
            for (int row = 0; row < 5; row++) {
                int value = col * 5 + row;
                int digit = digits.charAt(col / 3) - '0';
                boolean lit = MATRIX_DIGITS[digit][row].charAt(col % 3) == '1';
                int groupGap = (col / 3) * 8 + (col >= 6 ? 20 : 0);
                float x = 277f + col * 62f + groupGap;
                float y = 248f + row * 56f;
                int color = value == second ? Color.rgb(255, 138, 24)
                        : lit ? Color.rgb(239, 239, 236) : Color.rgb(48, 48, 48);
                String label = value < 10 ? "0" + value : String.valueOf(value);
                drawPresetText(canvas, label, x, y, asciiPaint, color, 34f, Paint.Align.CENTER);
            }
        }
        drawPresetText(canvas, ":", 640f, 360f, asciiPaint,
                Color.rgb(133, 133, 129), 44f, Paint.Align.CENTER);
        canvas.restore();
    }

    private void drawSwiss(Canvas canvas) {
        boolean light = settings.presetId == ClockSettings.PRESET_SWISS_LIGHT;
        if (settings.backgroundMode == ClockSettings.BACKGROUND_PRESET_DEFAULT) {
            canvas.drawColor(light ? Color.rgb(16, 16, 16) : Color.rgb(244, 244, 241));
        }
        int primaryColor = light ? Color.rgb(244, 244, 241) : Color.rgb(17, 17, 17);
        int detailColor = light ? Color.rgb(138, 138, 138) : Color.rgb(85, 85, 85);
        swissTimePaint.setColor(light ? primaryColor : Color.rgb(10, 10, 10));
        swissDetailPaint.setColor(detailColor);
        float sx = getWidth() / 1280f;
        float sy = getHeight() / 720f;
        float unit = Math.min(sx, sy);
        dateElement.text = swissDateFormat.format(currentDate);
        drawPresetText(canvas, "NOOK / LOCAL TIME", 58f * sx, 52f * sy,
                swissDetailPaint, primaryColor, 18f * unit, Paint.Align.LEFT);
        drawPresetText(canvas, "SEC", 1080f * sx, 656f * sy,
                swissDetailPaint, light ? detailColor : Color.rgb(119, 119, 119), 16f * unit, Paint.Align.RIGHT);
        layoutSwiss(sx, sy, unit);
        selectionPaint.setColor(light ? PillStyle.WHITE : PillStyle.BLACK);
        for (Element element : elements) {
            if (!element.visible) {
                continue;
            }
            drawElement(canvas, element);
            if (adjustmentMode && element.id.equals(selectedElement)) {
                float expand = PillStyle.dp(getContext(), 10);
                selectionBounds.set(element.bounds.left - expand, element.bounds.top - expand,
                        element.bounds.right + expand, element.bounds.bottom + expand);
                canvas.drawRoundRect(selectionBounds, selectionRadius, selectionRadius, selectionPaint);
            }
        }
    }

    private void layoutSwiss(float sx, float sy, float unit) {
        for (Element element : elements) {
            element.layout = layoutFor(element.id);
        }
        secondsElement.visible = settings.showSeconds;
        dateElement.visible = settings.showDate;
        weekdayElement.visible = settings.showWeekday;
        measureSwiss(timeElement, fitTextSize(swissTimePaint, hourMinuteText,
                1120f * sx, 270f * sy));
        timeElement.centerX = 640f * sx;
        timeElement.centerY = 340f * sy;
        if (secondsElement.visible) {
            measureSwiss(secondsElement, 54f * unit);
            secondsElement.centerX = 1215f * sx - secondsElement.width / 2f;
            secondsElement.centerY = 656f * sy;
        }
        meridiemElement.visible = !settings.is24Hour;
        if (meridiemElement.visible) {
            measureSwiss(meridiemElement, 28f * unit);
            meridiemElement.centerX = 1215f * sx - meridiemElement.width / 2f;
            meridiemElement.centerY = (settings.showSeconds ? 600f : 656f) * sy;
        }
        float detailWidth = 0f;
        int detailCount = 0;
        if (dateElement.visible) {
            measureSwiss(dateElement, 18f * unit);
            detailWidth += dateElement.width;
            detailCount++;
        }
        if (weekdayElement.visible) {
            measureSwiss(weekdayElement, 18f * unit);
            detailWidth += weekdayElement.width;
            detailCount++;
        }
        if (detailCount > 1) {
            detailWidth += 20f * sx;
        }
        float cursor = 1220f * sx - detailWidth;
        if (dateElement.visible) {
            dateElement.centerX = cursor + dateElement.width / 2f;
            dateElement.centerY = 52f * sy;
            cursor += dateElement.width + 20f * sx;
        }
        if (weekdayElement.visible) {
            weekdayElement.centerX = cursor + weekdayElement.width / 2f;
            weekdayElement.centerY = 52f * sy;
        }
        for (Element element : elements) {
            if (element.visible && element.layout.positioned) {
                element.centerX = element.layout.x * getWidth();
                element.centerY = element.layout.y * getHeight();
            }
        }
    }

    private void measureSwiss(Element element, float size) {
        Paint paint = element.id.equals(TIME) ? swissTimePaint : swissDetailPaint;
        paint.setTextSize(size);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        element.baseSize = size;
        element.width = paint.measureText(element.id.equals(TIME) ? hourMinuteText : element.text);
        element.height = metrics.descent - metrics.ascent;
    }

    private static void drawPresetText(Canvas canvas, String value, float x, float y, Paint paint,
                                       int color, float size, Paint.Align align) {
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(align);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float baseline = y - (metrics.ascent + metrics.descent) / 2f;
        canvas.drawText(value, x, baseline, paint);
    }

    private static float fitTextSize(Paint paint, String text, float maximumWidth, float maximumHeight) {
        paint.setTextSize(100f);
        float measuredWidth = Math.max(0.01f, paint.measureText(text));
        Paint.FontMetrics metrics = paint.getFontMetrics();
        float measuredHeight = Math.max(0.01f, metrics.descent - metrics.ascent);
        float scale = Math.min(maximumWidth / measuredWidth, maximumHeight / measuredHeight);
        return Math.max(1f, 100f * scale);
    }

    public interface OnElementAdjustmentListener {
        void onElementSelected(String id);

        void onElementAdjusted(String id);
    }

    private static final class WideRowState {
        final int direction;
        final long duration;
        String current;
        String previous;
        float progress = 1f;
        ValueAnimator animator;

        WideRowState(int direction, long duration) {
            this.direction = direction;
            this.duration = duration;
        }
    }

    private static final class Element {
        final String id;
        final RectF bounds = new RectF();
        String text = "";
        boolean visible;
        float baseSize;
        float centerX;
        float centerY;
        float width;
        float height;
        ClockElementLayout layout;

        Element(String id) {
            this.id = id;
        }
    }
}
