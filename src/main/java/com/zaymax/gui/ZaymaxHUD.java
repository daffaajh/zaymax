package com.zaymax.gui;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public class ZaymaxHUD {
    private static double lastCpuUsage = 0.0;
    private static long lastCpuCheckTime = 0;
    private static long lastProcessCpuTime = 0;
    private static long lastUpTime = 0;

    public static void render(GuiGraphics graphics, Font font) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;

        ZaymaxConfig config = ZaymaxConfig.get();
        List<String> lines = new ArrayList<>();

        if (config.showFps) {
            lines.add("FPS: " + Minecraft.getInstance().fpsString.split(" ")[0]);
        }

        if (config.showCpu) {
            long now = System.currentTimeMillis();
            if (now - lastCpuCheckTime >= 500) {
                lastCpuCheckTime = now;
                updateCpuUsage();
            }
            lines.add(String.format("CPU: %.0f%%", lastCpuUsage));
        }

        if (config.showRam) {
            long total = Runtime.getRuntime().totalMemory() / 1048576L;
            long free = Runtime.getRuntime().freeMemory() / 1048576L;
            long max = Runtime.getRuntime().maxMemory() / 1048576L;
            long used = total - free;
            int percent = max > 0 ? (int) ((used * 100L) / max) : 0;
            lines.add(String.format("RAM: %d%% (%dMB/%dMB)", percent, used, max));
        }

        if (config.showPing && mc.getConnection() != null && mc.player != null) {
            net.minecraft.client.multiplayer.PlayerInfo playerInfo = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (playerInfo != null) {
                lines.add(String.format("Ping: %dms", Math.max(0, playerInfo.getLatency())));
            }
        }

        if (config.showCoordinates) {
            Entity cameraEntity = mc.getCameraEntity();
            if (cameraEntity != null) {
                lines.add(String.format("XYZ: %.1f / %.1f / %.1f",
                        cameraEntity.getX(), cameraEntity.getY(), cameraEntity.getZ()));
            }
        }

        if (lines.isEmpty()) return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int maxWidth = 0;
        for (String line : lines) {
            maxWidth = Math.max(maxWidth, font.width(line));
        }

        boolean isTopRight = "TOP_RIGHT".equalsIgnoreCase(config.hudPosition);
        int startX = isTopRight ? (screenWidth - maxWidth - 6) : 4;
        int startY = 4;

        if (config.hudBackground) {
            graphics.fill(startX - 2, startY - 2, startX + maxWidth + 3, startY + (lines.size() * 10) + 1, 0x80000000);
        }

        int currentY = startY;
        for (String line : lines) {
            int drawX = isTopRight ? (screenWidth - font.width(line) - 4) : startX;
            graphics.drawString(font, line, drawX, currentY, 0xFFFFFF, true);
            currentY += 10;
        }
    }

    private static void updateCpuUsage() {
        try {
            java.lang.management.OperatingSystemMXBean osBean = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof com.sun.management.OperatingSystemMXBean sunOsBean) {
                double load = sunOsBean.getCpuLoad();
                if (load < 0) {
                    load = sunOsBean.getProcessCpuLoad();
                }
                if (load >= 0) {
                    lastCpuUsage = Math.min(100.0, Math.max(0.0, load * 100.0));
                    return;
                }
            }

            // Fallback: runtime CPU calculation via process uptime & thread times
            java.lang.management.RuntimeMXBean runtimeBean = java.lang.management.ManagementFactory.getRuntimeMXBean();
            java.lang.management.ThreadMXBean threadBean = java.lang.management.ManagementFactory.getThreadMXBean();
            int processors = Runtime.getRuntime().availableProcessors();
            long upTime = runtimeBean.getUptime();
            long processCpuTime = 0;

            if (threadBean.isThreadCpuTimeSupported()) {
                for (long id : threadBean.getAllThreadIds()) {
                    long t = threadBean.getThreadCpuTime(id);
                    if (t > 0) processCpuTime += t;
                }
            }

            if (lastUpTime > 0 && upTime > lastUpTime) {
                long elapsedTime = (upTime - lastUpTime) * 1000000L; // ns
                long elapsedCpu = processCpuTime - lastProcessCpuTime;
                if (elapsedTime > 0 && elapsedCpu >= 0) {
                    double cpuCalc = (double) elapsedCpu / (elapsedTime * processors) * 100.0;
                    lastCpuUsage = Math.min(100.0, Math.max(0.0, cpuCalc));
                }
            }
            lastUpTime = upTime;
            lastProcessCpuTime = processCpuTime;
        } catch (Throwable ignored) {}
    }
}
