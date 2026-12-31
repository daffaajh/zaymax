package com.zaymax.util;

/**
 * Frame-rate-independent smooth zoom handler using exponential delta-time interpolation.
 */
public final class ZoomHandler {
    private static final double DEFAULT_ZOOM = 4.0;
    private static final double MIN_ZOOM = 1.5;
    private static final double MAX_ZOOM = 16.0;
    private static final double SMOOTHING_SPEED = 14.0;

    private static boolean zooming = false;
    private static double targetZoom = DEFAULT_ZOOM;
    private static double currentZoom = 1.0;
    private static long lastFrameNanos = 0L;

    private ZoomHandler() {}

    public static void tick(boolean isKeyDown) {
        if (isKeyDown && !zooming) {
            targetZoom = DEFAULT_ZOOM;
        }
        zooming = isKeyDown;
    }

    public static boolean isZooming() {
        return zooming;
    }

    public static boolean handleScroll(double verticalDelta) {
        if (!zooming || verticalDelta == 0.0) {
            return false;
        }
        targetZoom += verticalDelta * 0.5;
        if (targetZoom < MIN_ZOOM) {
            targetZoom = MIN_ZOOM;
        } else if (targetZoom > MAX_ZOOM) {
            targetZoom = MAX_ZOOM;
        }
        return true;
    }

    public static double applyZoom(double baseFov) {
        long now = System.nanoTime();
        double dt = lastFrameNanos == 0L ? 0.016 : (now - lastFrameNanos) * 1.0e-9;
        lastFrameNanos = now;
        if (dt < 0.0) {
            dt = 0.0;
        } else if (dt > 0.1) {
            dt = 0.1;
        }

        double goal = zooming ? targetZoom : 1.0;
        double alpha = 1.0 - Math.exp(-SMOOTHING_SPEED * dt);
        currentZoom += (goal - currentZoom) * alpha;

        if (!zooming && Math.abs(currentZoom - 1.0) < 0.002) {
            currentZoom = 1.0;
            return baseFov;
        }
        return baseFov / currentZoom;
    }

    public static float applyZoomFloat(float baseFov) {
        return (float) applyZoom(baseFov);
    }
}
