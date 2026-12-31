package com.zaymax;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class ZoomHandler {
    private static final double DEFAULT_ZOOM_FACTOR = 0.25;
    private static final double MIN_ZOOM_FACTOR = 0.10;
    private static final double MAX_ZOOM_FACTOR = 0.60;
    private static final double LERP_SPEED = 14.0;

    public static KeyMapping zoomKey;

    private static double targetFactor = DEFAULT_ZOOM_FACTOR;
    private static double currentMultiplier = 1.0;
    private static long lastFrameNanos = 0L;
    private static boolean wasZooming = false;

    private ZoomHandler() {}

    public static boolean isZooming() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.player != null && mc.level != null && mc.screen == null
            && zoomKey != null && zoomKey.isDown();
    }

    public static double modifyFov(double baseFov) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            reset();
            return baseFov;
        }

        long now = System.nanoTime();
        double dt = lastFrameNanos == 0L ? 0.016 : Math.min(0.1, (now - lastFrameNanos) / 1_000_000_000.0);
        lastFrameNanos = now;

        boolean zooming = mc.screen == null && zoomKey != null && zoomKey.isDown();
        if (!zooming && wasZooming) {
            targetFactor = DEFAULT_ZOOM_FACTOR;
        }
        wasZooming = zooming;

        double desired = zooming ? targetFactor : 1.0;
        double alpha = 1.0 - Math.exp(-LERP_SPEED * dt);
        currentMultiplier = Mth.lerp(alpha, currentMultiplier, desired);

        if (Math.abs(currentMultiplier - 1.0) > 0.001) {
            return baseFov * currentMultiplier;
        }
        if (!zooming) {
            currentMultiplier = 1.0;
        }
        return baseFov;
    }

    public static boolean onScroll(double verticalDelta) {
        if (!isZooming()) {
            return false;
        }
        if (verticalDelta != 0.0) {
            targetFactor = Mth.clamp(targetFactor - verticalDelta * 0.04, MIN_ZOOM_FACTOR, MAX_ZOOM_FACTOR);
        }
        return true;
    }

    public static void reset() {
        targetFactor = DEFAULT_ZOOM_FACTOR;
        currentMultiplier = 1.0;
        lastFrameNanos = 0L;
        wasZooming = false;
    }
}
