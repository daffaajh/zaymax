package com.zaymax.zoom;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

public class ZoomHandler {
    public static KeyMapping zoomKey;
    private static final double DEFAULT_ZOOM = 4.0;
    private static final double MIN_ZOOM = 1.2;
    private static final double MAX_ZOOM = 30.0;

    private static double targetZoom = 1.0;
    private static double currentZoom = 1.0;
    private static double customZoomLevel = DEFAULT_ZOOM;
    private static boolean isZooming = false;

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        zoomKey = new KeyMapping(
                "key.zaymax.zoom",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "key.categories.zaymax"
        );
        event.register(zoomKey);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            isZooming = zoomKey != null && zoomKey.isDown();
            if (isZooming) {
                targetZoom = customZoomLevel;
            } else {
                targetZoom = 1.0;
                customZoomLevel = DEFAULT_ZOOM; // reset scroll zoom level when released
            }

            // Smooth linear interpolation (lerp)
            currentZoom += (targetZoom - currentZoom) * 0.35;
            if (Math.abs(targetZoom - currentZoom) < 0.001) {
                currentZoom = targetZoom;
            }
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (currentZoom > 1.001) {
            event.setFOV(event.getFOV() / currentZoom);
        }
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (isZooming) {
            double delta = event.getScrollDelta();
            if (delta != 0) {
                if (delta > 0) {
                    customZoomLevel = Math.min(MAX_ZOOM, customZoomLevel + 1.5);
                } else {
                    customZoomLevel = Math.max(MIN_ZOOM, customZoomLevel - 1.5);
                }
                event.setCanceled(true); // Prevent hotbar slot switching while zooming
            }
        }
    }

    public static boolean isZoomActive() {
        return currentZoom > 1.05;
    }

    public static double getCurrentZoomMultiplier() {
        return currentZoom;
    }
}
