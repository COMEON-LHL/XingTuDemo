package com.example.mydemo.ui.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

/**
 * A lightweight shimmer foreground used on the Home banner to demonstrate a custom View requirement.
 */
public class ShimmerImageView extends AppCompatImageView {

    private static final int DEFAULT_DURATION = 2200;

    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix shaderMatrix = new Matrix();
    private ValueAnimator animator;
    private LinearGradient gradient;
    private float animatedValue;

    public ShimmerImageView(@NonNull Context context) {
        this(context, null);
    }

    public ShimmerImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ShimmerImageView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        shimmerPaint.setStyle(Paint.Style.FILL);
        shimmerPaint.setAlpha(70);
        setWillNotDraw(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w == 0) {
            return;
        }
        gradient = new LinearGradient(
                -w, 0, 0, 0,
                new int[]{0x00FFFFFF, 0x55FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        );
        shimmerPaint.setShader(gradient);
        startAnim();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (gradient == null) {
            return;
        }
        shaderMatrix.reset();
        shaderMatrix.setTranslate(animatedValue, 0);
        gradient.setLocalMatrix(shaderMatrix);
        canvas.drawRect(0, 0, getWidth(), getHeight(), shimmerPaint);
    }

    private void startAnim() {
        stopAnim();
        if (gradient == null) {
            return;
        }
        animator = ValueAnimator.ofFloat(0f, getWidth() * 2f);
        animator.setDuration(DEFAULT_DURATION);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(animation -> {
            animatedValue = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    private void stopAnim() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnim();
    }
}
