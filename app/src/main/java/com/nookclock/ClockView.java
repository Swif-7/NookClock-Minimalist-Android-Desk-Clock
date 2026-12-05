package com.nookclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ClockView extends View {
    public static final String TIME = "time";
    public static final String SECONDS = "seconds";
    public static final String MERIDIEM = "meridiem";
    public static final String DATE = "date";
    public static final String WEEKDAY = "weekday";

    private final Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint detailPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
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
        setClickable(true);
        setFocusable(true);
        updateTimeText();
    }

    public void configure(ClockSettings newSettings) {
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
        Paint paint = element.id.equals(TIME) ? timePaint : detailPaint;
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
        if (!adjustmentMode) {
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
