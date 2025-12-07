package com.example.mydemo.feature.album;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

/**
 * 简单验证动态阈值随速度变化。
 */
public class ScrollPrefetchControllerTest {

    private ScrollPrefetchController controller;
    private FakeTimeProvider timeProvider;

    @Before
    public void setUp() {
        timeProvider = new FakeTimeProvider();
        controller = new ScrollPrefetchController(timeProvider);
    }

    @Test
    public void slowScroll_usesSmallThreshold() {
        controller.onScrolled(5);
        timeProvider.advance(20);
        controller.onScrolled(5);
        assertFalse(controller.shouldPrefetch(100, 80)); // remaining 19 > threshold
    }

    @Test
    public void fastScroll_triggersPrefetchEarlier() {
        for (int i = 0; i < 5; i++) {
            controller.onScrolled(500);
            timeProvider.advance(5);
        }
        // remaining 15 should now be <= dynamic threshold for fast scroll
        assertTrue(controller.shouldPrefetch(100, 84));
    }

    private static class FakeTimeProvider implements ScrollPrefetchController.TimeProvider {
        private long nowMs = 0;

        @Override
        public long now() {
            return nowMs;
        }

        void advance(long delta) {
            nowMs += delta;
        }
    }
}
