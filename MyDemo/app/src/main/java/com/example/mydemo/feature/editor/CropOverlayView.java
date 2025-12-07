package com.example.mydemo.feature.editor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Draws a semi-transparent overlay highlighting the current裁剪比例。
 */
public class CropOverlayView extends View {

    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cropRect = new RectF();
    private final Path shadePath = new Path();
    private float aspectRatio = 0f;

    public CropOverlayView(@NonNull Context context) {
        this(context, null);
    }

    public CropOverlayView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        borderPaint.setColor(0x99FFFFFF);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(3f);
        shadePaint.setColor(0x66000000);
        setWillNotDraw(false);
    }

    public void setAspectRatio(float ratio) {
        aspectRatio = ratio;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (aspectRatio <= 0f) {
            return;
        }
        computeCropRect();
        shadePath.reset();
        shadePath.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        shadePath.addRect(cropRect, Path.Direction.CCW);
        canvas.drawPath(shadePath, shadePaint);
        canvas.drawRect(cropRect, borderPaint);
    }

    private void computeCropRect() {
        float viewWidth = getWidth();
        float viewHeight = getHeight();
        if (viewWidth <= 0 || viewHeight <= 0) {
            cropRect.setEmpty();
            return;
        }
        float targetWidth = viewWidth;
        float targetHeight = targetWidth / aspectRatio;
        if (targetHeight > viewHeight) {
            targetHeight = viewHeight;
            targetWidth = targetHeight * aspectRatio;
        }
        float left = (viewWidth - targetWidth) / 2f;
        float top = (viewHeight - targetHeight) / 2f;
        cropRect.set(left, top, left + targetWidth, top + targetHeight);
    }
}
