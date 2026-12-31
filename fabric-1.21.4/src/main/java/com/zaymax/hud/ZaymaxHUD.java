package com.zaymax.hud;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.CpuMonitor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;

/**
 * Lightweight, low-allocation telemetry HUD rendered on the client overlay.
 */
public final class ZaymaxHUD {
    private static final StringBuilder SB = new StringBuilder(64);
    private static final String[] LINES = new String[5];
    private static final int[] WIDTHS = new int[5];

    private ZaymaxHUD() {}

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        ZaymaxConfig cfg = ZaymaxConfig.get();
        Font font = mc.font;
        int lineCount = 0;
        int maxWidth = 0;

        if (cfg.showFps) {
            SB.setLength(0);
            SB.append("FPS: ").append(mc.getFps());
            String line = SB.toString();
            int w = font.width(line);
            LINES[lineCount] = line;
            WIDTHS[lineCount] = w;
            if (w > maxWidth) maxWidth = w;
            lineCount++;
        }

        if (cfg.showCoordinates) {
            SB.setLength(0);
            SB.append("XYZ: ")
              .append((int) Math.floor(player.getX())).append(' ')
              .append((int) Math.floor(player.getY())).append(' ')
              .append((int) Math.floor(player.getZ()));
            String line = SB.toString();
            int w = font.width(line);
            LINES[lineCount] = line;
            WIDTHS[lineCount] = w;
            if (w > maxWidth) maxWidth = w;
            lineCount++;
        }

        if (cfg.showCpu) {
            int cpu = CpuMonitor.getCpuPercent();
            SB.setLength(0);
            SB.append("CPU: ");
            if (cpu >= 0) {
                SB.append(cpu).append('%');
            } else {
                SB.append("N/A");
            }
            String line = SB.toString();
            int w = font.width(line);
            LINES[lineCount] = line;
            WIDTHS[lineCount] = w;
            if (w > maxWidth) maxWidth = w;
            lineCount++;
        }

        if (cfg.showRam) {
            SB.setLength(0);
            SB.append("RAM: ")
              .append(CpuMonitor.getUsedRamMb())
              .append('/')
              .append(CpuMonitor.getMaxRamMb())
              .append(" MB");
            String line = SB.toString();
            int w = font.width(line);
            LINES[lineCount] = line;
            WIDTHS[lineCount] = w;
            if (w > maxWidth) maxWidth = w;
            lineCount++;
        }

        if (cfg.showPing) {
            int ping = getPing(mc, player);
            SB.setLength(0);
            SB.append("Ping: ").append(ping).append(" ms");
            String line = SB.toString();
            int w = font.width(line);
            LINES[lineCount] = line;
            WIDTHS[lineCount] = w;
            if (w > maxWidth) maxWidth = w;
            lineCount++;
        }

        if (lineCount == 0) {
            return;
        }

        int padX = 5;
        int padY = 4;
        int lineHeight = font.lineHeight + 2;
        int boxWidth = maxWidth + padX * 2;
        int boxHeight = lineCount * lineHeight + padY * 2 - 2;

        boolean topRight = "TOP_RIGHT".equals(cfg.hudPosition);
        int x = topRight ? (mc.getWindow().getGuiScaledWidth() - boxWidth - 6) : 6;
        int y = 6;

        if (cfg.hudBackground) {
            graphics.fill(x, y, x + boxWidth, y + boxHeight, 0x9910131A);
            graphics.fill(x, y, x + boxWidth, y + 1, 0xAA00E5FF);
        }

        int drawY = y + padY;
        for (int i = 0; i < lineCount; i++) {
            int drawX = topRight ? (x + boxWidth - padX - WIDTHS[i]) : (x + padX);
            int color = (i == 0 && cfg.showFps) ? 0xFF00E5FF : 0xFFE6EAF2;
            graphics.drawString(font, LINES[i], drawX, drawY, color, true);
            drawY += lineHeight;
        }
    }

    private static int getPing(Minecraft mc, LocalPlayer player) {
        ClientPacketListener conn = mc.getConnection();
        if (conn == null) {
            return 0;
        }
        PlayerInfo info = conn.getPlayerInfo(player.getUUID());
        return info != null ? info.getLatency() : 0;
    }
}
