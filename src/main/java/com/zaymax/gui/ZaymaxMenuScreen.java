package com.zaymax.gui;

import com.zaymax.ZaymaxMod;
import com.zaymax.config.ZaymaxConfig;
import com.zaymax.pack.ZaymaxPackManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ZaymaxMenuScreen extends Screen {
    private final Screen parent;
    private Tab currentTab = Tab.ANIMATIONS;
    private final List<Button> dynamicButtons = new ArrayList<>();

    public enum Tab {
        ANIMATIONS("Animasi"),
        PARTICLES("Partikel"),
        HUD("HUD / Display"),
        PERFORMANCE("Optimasi"),
        RESOURCE_PACKS("Resource Pack");

        public final String label;
        Tab(String label) { this.label = label; }
    }

    public ZaymaxMenuScreen(Screen parent) {
        super(Component.literal("Zay Optimizer Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        rebuildUI();
    }

    private void rebuildUI() {
        this.clearWidgets();
        this.dynamicButtons.clear();

        int centerX = this.width / 2;

        // Top Category Buttons (Pure White)
        Tab[] tabs = Tab.values();
        int tabWidth = Math.min(84, (this.width - 20) / tabs.length);
        int tabStartX = centerX - (tabs.length * (tabWidth + 4)) / 2;

        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            boolean isSelected = (tab == currentTab);
            String title = isSelected ? "[" + tab.label + "]" : tab.label;
            this.addRenderableWidget(Button.builder(Component.literal(title), btn -> {
                this.currentTab = tab;
                rebuildUI();
            }).bounds(tabStartX + i * (tabWidth + 4), 26, tabWidth, 20).build());
        }

        // Content per Tab
        int startY = 56;
        int col1X = centerX - 160;
        int col2X = centerX + 10;
        int btnWidth = 150;
        int btnHeight = 20;

        ZaymaxConfig cfg = ZaymaxConfig.get();

        if (currentTab == Tab.ANIMATIONS) {
            addToggle(col1X, startY, btnWidth, btnHeight, "Water", cfg.animWater, val -> cfg.animWater = val);
            addToggle(col2X, startY, btnWidth, btnHeight, "Lava", cfg.animLava, val -> cfg.animLava = val);

            addToggle(col1X, startY + 24, btnWidth, btnHeight, "Fire", cfg.animFire, val -> cfg.animFire = val);
            addToggle(col2X, startY + 24, btnWidth, btnHeight, "Portal", cfg.animPortal, val -> cfg.animPortal = val);

            addToggle(col1X, startY + 48, btnWidth, btnHeight, "Redstone", cfg.animRedstone, val -> cfg.animRedstone = val);
            addToggle(col2X, startY + 48, btnWidth, btnHeight, "Explosion", cfg.animExplosion, val -> cfg.animExplosion = val);

            addToggle(col1X, startY + 72, btnWidth, btnHeight, "Flame", cfg.animFlame, val -> cfg.animFlame = val);
            addToggle(col2X, startY + 72, btnWidth, btnHeight, "Smoke", cfg.animSmoke, val -> cfg.animSmoke = val);

            addToggle(col1X, startY + 96, btnWidth, btnHeight, "Dripping", cfg.animDripping, val -> cfg.animDripping = val);
            addToggle(col2X, startY + 96, btnWidth, btnHeight, "Terrain", cfg.animTerrain, val -> cfg.animTerrain = val);

            addToggle(col1X, startY + 120, btnWidth, btnHeight, "Block Entities", cfg.animBlockEntities, val -> cfg.animBlockEntities = val);
            addToggle(col2X, startY + 120, btnWidth, btnHeight, "Weather (Rain/Snow)", cfg.renderWeather, val -> cfg.renderWeather = val);

            // Quick all toggles
            this.addRenderableWidget(Button.builder(Component.literal("Semua ON"), b -> {
                setAllAnim(true);
                rebuildUI();
            }).bounds(col1X, startY + 144, 72, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Semua OFF"), b -> {
                setAllAnim(false);
                rebuildUI();
            }).bounds(col1X + 78, startY + 144, 72, 20).build());
        } else if (currentTab == Tab.PARTICLES) {
            addToggle(col1X, startY, btnWidth, btnHeight, "Explosion", cfg.partExplosion, val -> cfg.partExplosion = val);
            addToggle(col2X, startY, btnWidth, btnHeight, "Water Splash", cfg.partWaterSplash, val -> cfg.partWaterSplash = val);

            addToggle(col1X, startY + 24, btnWidth, btnHeight, "Smoke", cfg.partSmoke, val -> cfg.partSmoke = val);
            addToggle(col2X, startY + 24, btnWidth, btnHeight, "Criticals", cfg.partCrit, val -> cfg.partCrit = val);

            addToggle(col1X, startY + 48, btnWidth, btnHeight, "Enchantment", cfg.partEnchant, val -> cfg.partEnchant = val);
            addToggle(col2X, startY + 48, btnWidth, btnHeight, "Potion", cfg.partPotion, val -> cfg.partPotion = val);

            addToggle(col1X, startY + 72, btnWidth, btnHeight, "Portal", cfg.partPortal, val -> cfg.partPortal = val);
            addToggle(col2X, startY + 72, btnWidth, btnHeight, "Redstone", cfg.partRedstone, val -> cfg.partRedstone = val);

            addToggle(col1X, startY + 96, btnWidth, btnHeight, "Dripping", cfg.partDrip, val -> cfg.partDrip = val);
            addToggle(col2X, startY + 96, btnWidth, btnHeight, "Block Break", cfg.partBlockBreak, val -> cfg.partBlockBreak = val);

            addToggle(col1X, startY + 120, btnWidth, btnHeight, "Fireworks", cfg.partFirework, val -> cfg.partFirework = val);

            // Quick all particles
            this.addRenderableWidget(Button.builder(Component.literal("Semua ON"), b -> {
                setAllParticles(true);
                rebuildUI();
            }).bounds(col2X, startY + 120, 72, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Semua OFF"), b -> {
                setAllParticles(false);
                rebuildUI();
            }).bounds(col2X + 78, startY + 120, 72, 20).build());
        } else if (currentTab == Tab.HUD) {
            addToggle(col1X, startY, btnWidth, btnHeight, "Show FPS", cfg.showFps, val -> cfg.showFps = val);
            addToggle(col2X, startY, btnWidth, btnHeight, "Show Ping (ms)", cfg.showPing, val -> cfg.showPing = val);

            addToggle(col1X, startY + 24, btnWidth, btnHeight, "Show CPU (%)", cfg.showCpu, val -> cfg.showCpu = val);
            addToggle(col2X, startY + 24, btnWidth, btnHeight, "Show RAM (%)", cfg.showRam, val -> cfg.showRam = val);

            addToggle(col1X, startY + 48, btnWidth, btnHeight, "Show Coordinates", cfg.showCoordinates, val -> cfg.showCoordinates = val);
            addToggle(col2X, startY + 48, btnWidth, btnHeight, "Background Box", cfg.hudBackground, val -> cfg.hudBackground = val);

            addToggle(col1X, startY + 72, btnWidth, btnHeight, "Smooth Chat Animasi", cfg.smoothChat, val -> cfg.smoothChat = val);

            String posLabel = "Posisi HUD: " + ("TOP_RIGHT".equalsIgnoreCase(cfg.hudPosition) ? "Kanan Atas" : "Kiri Atas");
            this.addRenderableWidget(Button.builder(Component.literal(posLabel), b -> {
                cfg.hudPosition = "TOP_RIGHT".equalsIgnoreCase(cfg.hudPosition) ? "TOP_LEFT" : "TOP_RIGHT";
                cfg.save();
                rebuildUI();
            }).bounds(col2X, startY + 72, btnWidth, btnHeight).build());
        } else if (currentTab == Tab.PERFORMANCE) {
            addToggle(col1X, startY, btnWidth, btnHeight, "Fast Math (CPU)", cfg.fastMath, val -> cfg.fastMath = val);
            addToggle(col2X, startY, btnWidth, btnHeight, "Smart Entity Tick", cfg.smartEntityTicking, val -> cfg.smartEntityTicking = val);

            addToggle(col1X, startY + 22, btnWidth, btnHeight, "Entity/Tile Culling", cfg.entityCulling, val -> cfg.entityCulling = val);
            addToggle(col2X, startY + 22, btnWidth, btnHeight, "Unfocused 3 FPS", cfg.unfocusedFpsLimiter, val -> cfg.unfocusedFpsLimiter = val);

            addToggle(col1X, startY + 44, btnWidth, btnHeight, "Fast Leaves (Cull)", cfg.fastLeaves, val -> cfg.fastLeaves = val);
            addToggle(col2X, startY + 44, btnWidth, btnHeight, "Cull Stand Tak Terlihat", cfg.cullInvisibleEntities, val -> cfg.cullInvisibleEntities = val);

            addToggle(col1X, startY + 66, btnWidth, btnHeight, "Fast Light Engine", cfg.fastLight, val -> cfg.fastLight = val);
            addToggle(col2X, startY + 66, btnWidth, btnHeight, "Item Stack Merge", cfg.itemStackMerge, val -> cfg.itemStackMerge = val);

            addToggle(col1X, startY + 88, btnWidth, btnHeight, "Chunk RAM Compress", cfg.chunkMemoryOptimizer, val -> cfg.chunkMemoryOptimizer = val);
            addToggle(col2X, startY + 88, btnWidth, btnHeight, "Mob AI Throttle", cfg.mobAiThrottling, val -> cfg.mobAiThrottling = val);

            // Fog Mode Button
            String fogLabel = "Fog Mode: " + cfg.fogMode;
            this.addRenderableWidget(Button.builder(Component.literal(fogLabel), b -> {
                if ("OFF".equalsIgnoreCase(cfg.fogMode)) cfg.fogMode = "FAST";
                else if ("FAST".equalsIgnoreCase(cfg.fogMode)) cfg.fogMode = "FANCY";
                else cfg.fogMode = "OFF";
                cfg.save();
                rebuildUI();
            }).bounds(col1X, startY + 110, btnWidth, btnHeight).build());

            addToggle(col2X, startY + 110, btnWidth, btnHeight, "Pojav/HP Extreme", cfg.extremePotatoMode, val -> cfg.extremePotatoMode = val);

            // One-click Ultra FPS Preset button
            this.addRenderableWidget(Button.builder(Component.literal("PRESET POJAV & LAPTOP KENTANG (BOOST MAX)"), b -> {
                ZaymaxMod.applyUltraPerformancePreset();
                rebuildUI();
            }).bounds(centerX - 160, startY + 134, 320, 22).build());
        } else if (currentTab == Tab.RESOURCE_PACKS) {
            addToggle(col1X, startY, btnWidth, btnHeight, "Bypass Versi Pack", cfg.bypassPackFormat, val -> cfg.bypassPackFormat = val);
            addToggle(col2X, startY, btnWidth, btnHeight, "Auto-Load Folder Pack", cfg.autoLoadResourcePacks, val -> cfg.autoLoadResourcePacks = val);

            this.addRenderableWidget(Button.builder(Component.literal("Aktifkan Semua Resource Pack"), b -> {
                ZaymaxPackManager.enableAllPacks();
                rebuildUI();
            }).bounds(col1X, startY + 28, btnWidth, btnHeight).build());

            this.addRenderableWidget(Button.builder(Component.literal("Muat Ulang Pack (Reload)"), b -> {
                ZaymaxPackManager.reloadPacks();
                rebuildUI();
            }).bounds(col2X, startY + 28, btnWidth, btnHeight).build());

            this.addRenderableWidget(Button.builder(Component.literal("Buka Folder Resource Packs"), b -> {
                ZaymaxPackManager.openResourcePackFolder();
            }).bounds(centerX - 160, startY + 54, 320, 22).build());
        }

        // Bottom Done / Back Button
        this.addRenderableWidget(Button.builder(Component.literal("Selesai & Simpan"), b -> {
            cfg.save();
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        }).bounds(centerX - 100, this.height - 28, 200, 20).build());
    }

    private void addToggle(int x, int y, int w, int h, String name, boolean state, StateConsumer consumer) {
        String label = name + ": " + (state ? "ON" : "OFF");
        Button button = Button.builder(Component.literal(label), b -> {
            boolean newState = !state;
            consumer.accept(newState);
            ZaymaxConfig.get().save();
            rebuildUI();
        }).bounds(x, y, w, h).build();
        this.dynamicButtons.add(button);
        this.addRenderableWidget(button);
    }

    private void setAllAnim(boolean state) {
        ZaymaxConfig c = ZaymaxConfig.get();
        c.animWater = state; c.animLava = state; c.animFire = state;
        c.animPortal = state; c.animRedstone = state; c.animExplosion = state;
        c.animFlame = state; c.animSmoke = state; c.animDripping = state;
        c.animTerrain = state; c.animBlockEntities = state; c.renderWeather = state;
        c.save();
    }

    private void setAllParticles(boolean state) {
        ZaymaxConfig c = ZaymaxConfig.get();
        c.partExplosion = state; c.partWaterSplash = state; c.partSmoke = state;
        c.partCrit = state; c.partEnchant = state; c.partPotion = state;
        c.partPortal = state; c.partRedstone = state; c.partDrip = state;
        c.partFirework = state; c.partBlockBreak = state;
        c.save();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, "Zay Optimizer Settings", this.width / 2, 8, 0xFFFFFF);
        if (currentTab == Tab.RESOURCE_PACKS) {
            int active = ZaymaxPackManager.getActivePacksCount();
            int total = ZaymaxPackManager.getAvailablePacksCount();
            graphics.drawCenteredString(this.font, "Status: " + active + " Pack Aktif dari " + total + " Tersedia", this.width / 2, 140, 0xAAAAAA);
        }
        graphics.drawString(this.font, "Author: dapa", 6, this.height - 14, 0x888888);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ZaymaxConfig.get().save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @FunctionalInterface
    private interface StateConsumer {
        void accept(boolean state);
    }
}
