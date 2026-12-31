package com.zaymax;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import org.lwjgl.glfw.GLFW;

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

    public static void initKeyMapping() {
        zoomKey = new KeyMapping(
            "key.zaymax.zoom",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.zaymax"
        );
    }

    public static boolean isZooming() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.player != null && mc.level != null && mc.screen == null
            && zoomKey != null && zoomKey.isDown();
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            reset();
            return;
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
            event.setFOV(event.getFOV() * currentMultiplier);
        } else if (!zooming) {
            currentMultiplier = 1.0;
        }
    }

    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!isZooming()) {
            return;
        }
        double delta = event.getScrollDelta();
        if (delta != 0.0) {
            targetFactor = Mth.clamp(targetFactor - delta * 0.04, MIN_ZOOM_FACTOR, MAX_ZOOM_FACTOR);
            event.setCanceled(true);
        }
    }

    public static void reset() {
        targetFactor = DEFAULT_ZOOM_FACTOR;
        currentMultiplier = 1.0;
        lastFrameNanos = 0L;
        wasZooming = false;
    }
}
