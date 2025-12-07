package com.example.mydemo.feature.album;

import android.os.SystemClock;

import androidx.annotation.NonNull;

/**
 * 动态预取控制器：根据滚动速度实时调整触发预取的阈值。
 */
public class ScrollPrefetchController {

    private static final double EMA_ALPHA = 0.2;
    private static final double FAST_VELOCITY = 3500.0; // px/s
    private static final double MEDIUM_VELOCITY = 1800.0; // px/s
    private static final int FAST_THRESHOLD = 18;
    private static final int MEDIUM_THRESHOLD = 12;
    private static final int SLOW_THRESHOLD = 6;

    public interface TimeProvider {
        long now();
    }

    private final TimeProvider timeProvider;
    private long lastTimestampMs;
    private double emaVelocity;

    public ScrollPrefetchController() {
        this(SystemClock::elapsedRealtime);
    }

    public ScrollPrefetchController(@NonNull TimeProvider provider) {
        this.timeProvider = provider;
    }

    public void onScrolled(int dy) {
        long now = timeProvider.now();
        if (lastTimestampMs == 0) {
            lastTimestampMs = now;
            return;
        }
        long delta = now - lastTimestampMs;
        if (delta <= 0) {
            return;
        }
        double velocity = Math.abs((double) dy / delta) * 1000.0; // px per second
        emaVelocity = emaVelocity == 0
                ? velocity
                : emaVelocity * (1 - EMA_ALPHA) + velocity * EMA_ALPHA;
        lastTimestampMs = now;
    }

    public boolean shouldPrefetch(int totalCount, int lastVisibleIndex) {
        int remaining = Math.max(0, totalCount - lastVisibleIndex - 1);
        return remaining <= getThreshold();
    }

    private int getThreshold() {
        if (emaVelocity > FAST_VELOCITY) {
            return FAST_THRESHOLD;
        }
        if (emaVelocity > MEDIUM_VELOCITY) {
            return MEDIUM_THRESHOLD;
        }
        return SLOW_THRESHOLD;
    }

    @NonNull
    public String describeState() {
        return "velocity=" + String.format("%.2f", emaVelocity)
                + " threshold=" + getThreshold();
    }
}
