package com.zaymax;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.CpuMonitor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class ZaymaxHUD {
    private static final int MAX_LINES = 5;
    private static final StringBuilder SB = new StringBuilder(64);
    private static final String[] LINES = new String[MAX_LINES];
    private static final int[] LINE_WIDTHS = new int[MAX_LINES];

    private static int lastFps = Integer.MIN_VALUE;
    private static String cachedFpsText = "FPS: 0";
    private static int cachedFpsWidth = -1;

    private static int lastX = Integer.MIN_VALUE;
    private static int lastY = Integer.MIN_VALUE;
    private static int lastZ = Integer.MIN_VALUE;
    private static String cachedCoordsText = "XYZ: 0 / 0 / 0";
    private static int cachedCoordsWidth = -1;

    private static int lastCpu = Integer.MIN_VALUE;
    private static String cachedCpuText = "CPU: --%";
    private static int cachedCpuWidth = -1;

    private static long lastUsedRam = Long.MIN_VALUE;
    private static long lastMaxRam = Long.MIN_VALUE;
    private static String cachedRamText = "RAM: 0/0 MB";
    private static int cachedRamWidth = -1;

    private static int lastPing = Integer.MIN_VALUE;
    private static String cachedPingText = "PING: 0 ms";
    private static int cachedPingWidth = -1;

    private ZaymaxHUD() {}

    public static void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.options.hideGui || mc.options.renderDebug) {
            return;
        }

        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.showFps && !cfg.showCoordinates && !cfg.showCpu && !cfg.showRam && !cfg.showPing) {
            return;
        }

        Font font = mc.font;
        int lineCount = 0;

        if (cfg.showFps) {
            int fps = mc.getFps();
            if (fps != lastFps || cachedFpsWidth < 0) {
                lastFps = fps;
                SB.setLength(0);
                SB.append("FPS: ").append(fps);
                cachedFpsText = SB.toString();
                cachedFpsWidth = font.width(cachedFpsText);
            }
            LINES[lineCount] = cachedFpsText;
            LINE_WIDTHS[lineCount] = cachedFpsWidth;
            lineCount++;
        }

        if (cfg.showCoordinates) {
            BlockPos pos = mc.player.blockPosition();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            if (x != lastX || y != lastY || z != lastZ || cachedCoordsWidth < 0) {
                lastX = x;
                lastY = y;
                lastZ = z;
                SB.setLength(0);
                SB.append("XYZ: ").append(x).append(" / ").append(y).append(" / ").append(z);
                cachedCoordsText = SB.toString();
                cachedCoordsWidth = font.width(cachedCoordsText);
            }
            LINES[lineCount] = cachedCoordsText;
            LINE_WIDTHS[lineCount] = cachedCoordsWidth;
            lineCount++;
        }

        if (cfg.showCpu) {
            int cpu = CpuMonitor.getCpuPercent();
            if (cpu != lastCpu || cachedCpuWidth < 0) {
                lastCpu = cpu;
                SB.setLength(0);
                SB.append("CPU: ");
                if (cpu < 0) {
                    SB.append("--%");
                } else {
                    SB.append(cpu).append('%');
                }
                cachedCpuText = SB.toString();
                cachedCpuWidth = font.width(cachedCpuText);
            }
            LINES[lineCount] = cachedCpuText;
            LINE_WIDTHS[lineCount] = cachedCpuWidth;
            lineCount++;
        }

        if (cfg.showRam) {
            long used = CpuMonitor.getUsedRamMb();
            long max = CpuMonitor.getMaxRamMb();
            if (used != lastUsedRam || max != lastMaxRam || cachedRamWidth < 0) {
                lastUsedRam = used;
                lastMaxRam = max;
                SB.setLength(0);
                SB.append("RAM: ").append(used).append('/').append(max).append(" MB");
                cachedRamText = SB.toString();
                cachedRamWidth = font.width(cachedRamText);
            }
            LINES[lineCount] = cachedRamText;
            LINE_WIDTHS[lineCount] = cachedRamWidth;
            lineCount++;
        }

        if (cfg.showPing) {
            int ping = 0;
            ClientPacketListener conn = mc.getConnection();
            if (conn != null) {
                PlayerInfo info = conn.getPlayerInfo(mc.player.getUUID());
                if (info != null) {
                    ping = info.getLatency();
                }
            }
            if (ping != lastPing || cachedPingWidth < 0) {
                lastPing = ping;
                SB.setLength(0);
                SB.append("PING: ").append(ping).append(" ms");
                cachedPingText = SB.toString();
                cachedPingWidth = font.width(cachedPingText);
            }
            LINES[lineCount] = cachedPingText;
            LINE_WIDTHS[lineCount] = cachedPingWidth;
            lineCount++;
        }

        if (lineCount == 0) {
            return;
        }

        boolean topRight = "TOP_RIGHT".equals(cfg.hudPosition);
        int maxWidth = 0;
        for (int i = 0; i < lineCount; i++) {
            if (LINE_WIDTHS[i] > maxWidth) {
                maxWidth = LINE_WIDTHS[i];
            }
        }

        int padX = 4;
        int padY = 3;
        int lineHeight = 10;
        int boxWidth = maxWidth + padX * 2;
        int boxHeight = lineCount * lineHeight + padY * 2 - 2;
        int startX = topRight ? (screenWidth - boxWidth - 6) : 6;
        int startY = 6;

        if (cfg.hudBackground) {
            guiGraphics.fill(startX, startY, startX + boxWidth, startY + boxHeight, 0x90000000);
        }

        int textY = startY + padY;
        for (int i = 0; i < lineCount; i++) {
            int textX = topRight ? (startX + boxWidth - padX - LINE_WIDTHS[i]) : (startX + padX);
            guiGraphics.drawString(font, LINES[i], textX, textY, 0xFFFFFF, true);
            textY += lineHeight;
        }
    }
}
