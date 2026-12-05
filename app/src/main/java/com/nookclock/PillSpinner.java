package com.nookclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.widget.Spinner;

final class PillSpinner extends Spinner {
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrowPath = new Path();

    PillSpinner(Context context) {
        super(context);
        arrowPaint.setColor(PillStyle.SECONDARY);
        arrowPaint.setStyle(Paint.Style.STROKE);
        arrowPaint.setStrokeWidth(PillStyle.dp(context, 2));
        arrowPaint.setStrokeCap(Paint.Cap.ROUND);
        arrowPaint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float x = getWidth() - PillStyle.dp(getContext(), 18);
        float y = getHeight() / 2f;
        float size = PillStyle.dp(getContext(), 4);
        arrowPath.rewind();
        arrowPath.moveTo(x - size, y - size / 2f);
        arrowPath.lineTo(x, y + size / 2f);
        arrowPath.lineTo(x + size, y - size / 2f);
        canvas.drawPath(arrowPath, arrowPaint);
    }
}
