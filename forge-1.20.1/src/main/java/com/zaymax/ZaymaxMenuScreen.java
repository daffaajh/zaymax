package com.zaymax;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ZaymaxMenuScreen extends Screen {
    private static final String[] TAB_NAMES = {
        "Chunks/Engine",
        "Render/Cull",
        "Particles",
        "HUD",
        "Packs & Presets"
    };

    private static final int[] BUDGET_MS_STEPS = {1, 2, 4, 8};
    private static final int[] UNFOCUSED_FPS_STEPS = {10, 15, 20, 30, 60};
    private static final int[] ENTITY_DIST_STEPS = {24, 32, 48, 64, 96};
    private static final int[] ITEM_DIST_STEPS = {16, 20, 32, 48};
    private static final int[] BE_DIST_STEPS = {24, 32, 48, 64, 96};
    private static final int[] PARTICLE_DIST_STEPS = {16, 20, 32, 48};
    private static final String[] FOG_MODES = {"VANILLA", "FAST", "TERRAIN_OFF"};

    private final Screen parent;
    private int activeTab = 0;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public ZaymaxMenuScreen(Screen parent) {
        super(Component.literal("Zaymax Optimizer v2.0.0"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        this.panelWidth = Math.min(460, this.width - 20);
        this.panelHeight = Math.min(310, this.height - 16);
        this.panelLeft = (this.width - this.panelWidth) / 2;
        this.panelTop = (this.height - this.panelHeight) / 2;

        // Top tab bar
        int tabGap = 4;
        int tabWidth = (this.panelWidth - 16 - (TAB_NAMES.length - 1) * tabGap) / TAB_NAMES.length;
        int tabY = this.panelTop + 24;
        for (int i = 0; i < TAB_NAMES.length; i++) {
            final int idx = i;
            String label = (idx == this.activeTab ? "> " : "") + TAB_NAMES[idx];
            this.addRenderableWidget(
                Button.builder(Component.literal(label), btn -> {
                    if (this.activeTab != idx) {
                        this.activeTab = idx;
                        this.init();
                    }
                }).bounds(this.panelLeft + 8 + i * (tabWidth + tabGap), tabY, tabWidth, 18).build()
            );
        }

        // Content grid (2 columns)
        int contentTop = tabY + 24;
        int colGap = 8;
        int colWidth = (this.panelWidth - 16 - colGap) / 2;
        int leftX = this.panelLeft + 8;
        int rightX = leftX + colWidth + colGap;

        ZaymaxConfig cfg = ZaymaxConfig.get();
        int rowStep = this.activeTab == 2 ? 20 : 22;
        GridPlacer grid = new GridPlacer(leftX, rightX, colWidth, contentTop, rowStep);

        switch (this.activeTab) {
            case 0 -> buildChunksEngineTab(cfg, grid);
            case 1 -> buildRenderCullTab(cfg, grid);
            case 2 -> buildParticlesTab(cfg, grid);
            case 3 -> buildHudTab(cfg, grid);
            case 4 -> buildPacksPresetsTab(cfg, grid);
        }

        // Footer Done button
        int doneW = 100;
        this.addRenderableWidget(
            Button.builder(Component.literal("Done"), btn -> this.onClose())
                .bounds(this.panelLeft + (this.panelWidth - doneW) / 2, this.panelTop + this.panelHeight - 26, doneW, 20)
                .build()
        );
    }

    private void buildChunksEngineTab(ZaymaxConfig cfg, GridPlacer grid) {
        addToggle(grid, "Chunk Thread Limit", () -> cfg.chunkThreadLimiter, v -> cfg.chunkThreadLimiter = v);
        addToggle(grid, "Chunk Upload Budget", () -> cfg.chunkUploadBudget, v -> cfg.chunkUploadBudget = v);
        addCycle(grid, "Upload Budget", () -> cfg.chunkUploadBudgetMs + " ms", () -> {
            cfg.chunkUploadBudgetMs = nextInt(BUDGET_MS_STEPS, cfg.chunkUploadBudgetMs);
        });
        addToggle(grid, "Underground Culling", () -> cfg.undergroundCulling, v -> cfg.undergroundCulling = v);
        addToggle(grid, "Unfocused FPS Limit", () -> cfg.unfocusedFpsLimiter, v -> cfg.unfocusedFpsLimiter = v);
        addCycle(grid, "Unfocused FPS", () -> cfg.unfocusedFps + " FPS", () -> {
            cfg.unfocusedFps = nextInt(UNFOCUSED_FPS_STEPS, cfg.unfocusedFps);
        });
        addToggle(grid, "Smooth Chat", () -> cfg.smoothChat, v -> cfg.smoothChat = v);
        addToggle(grid, "No Hurt Cam", () -> cfg.noHurtCam, v -> cfg.noHurtCam = v);
    }

    private void buildRenderCullTab(ZaymaxConfig cfg, GridPlacer grid) {
        addToggle(grid, "Entity Culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v);
        addCycle(grid, "Entity Dist", () -> cfg.entityCullDistance + "m", () -> {
            cfg.entityCullDistance = nextInt(ENTITY_DIST_STEPS, cfg.entityCullDistance);
        });
        addCycle(grid, "Item/XP Dist", () -> cfg.itemCullDistance + "m", () -> {
            cfg.itemCullDistance = nextInt(ITEM_DIST_STEPS, cfg.itemCullDistance);
        });
        addToggle(grid, "Block Entity Cull", () -> cfg.blockEntityCulling, v -> cfg.blockEntityCulling = v);
        addCycle(grid, "BE Cull Dist", () -> cfg.blockEntityCullDistance + "m", () -> {
            cfg.blockEntityCullDistance = nextInt(BE_DIST_STEPS, cfg.blockEntityCullDistance);
        });
        addToggle(grid, "Cull Invis Stands", () -> cfg.cullInvisibleArmorStands, v -> cfg.cullInvisibleArmorStands = v);
        addToggle(grid, "Fast Leaves", () -> cfg.fastLeaves, v -> cfg.fastLeaves = v);
        addToggle(grid, "Enchant Glint", () -> cfg.enchantmentGlint, v -> cfg.enchantmentGlint = v);
        addToggle(grid, "Entity Shadows", () -> cfg.entityShadows, v -> cfg.entityShadows = v);
        addToggle(grid, "Render Clouds", () -> cfg.renderClouds, v -> cfg.renderClouds = v);
        addToggle(grid, "Render Weather", () -> cfg.renderWeather, v -> cfg.renderWeather = v);
        addCycle(grid, "Terrain Fog", () -> cfg.fogMode, () -> {
            cfg.fogMode = nextString(FOG_MODES, cfg.fogMode);
        });
    }

    private void buildParticlesTab(ZaymaxConfig cfg, GridPlacer grid) {
        addToggle(grid, "Particle Dist Limit", () -> cfg.particleLimitEnabled, v -> cfg.particleLimitEnabled = v);
        addCycle(grid, "Max Particle Dist", () -> cfg.maxParticleDistance + "m", () -> {
            cfg.maxParticleDistance = nextInt(PARTICLE_DIST_STEPS, cfg.maxParticleDistance);
        });
        addToggle(grid, "Explosions", () -> cfg.partExplosion, v -> cfg.partExplosion = v);
        addToggle(grid, "Water Splash", () -> cfg.partWaterSplash, v -> cfg.partWaterSplash = v);
        addToggle(grid, "Smoke", () -> cfg.partSmoke, v -> cfg.partSmoke = v);
        addToggle(grid, "Crits", () -> cfg.partCrit, v -> cfg.partCrit = v);
        addToggle(grid, "Enchant", () -> cfg.partEnchant, v -> cfg.partEnchant = v);
        addToggle(grid, "Potions", () -> cfg.partPotion, v -> cfg.partPotion = v);
        addToggle(grid, "Portal Part.", () -> cfg.partPortal, v -> cfg.partPortal = v);
        addToggle(grid, "Redstone", () -> cfg.partRedstone, v -> cfg.partRedstone = v);
        addToggle(grid, "Drips", () -> cfg.partDrip, v -> cfg.partDrip = v);
        addToggle(grid, "Fireworks", () -> cfg.partFirework, v -> cfg.partFirework = v);
        addToggle(grid, "Block Break", () -> cfg.partBlockBreak, v -> cfg.partBlockBreak = v);
        addToggle(grid, "Anim: Water", () -> cfg.animWater, v -> cfg.animWater = v);
        addToggle(grid, "Anim: Lava", () -> cfg.animLava, v -> cfg.animLava = v);
        addToggle(grid, "Anim: Fire", () -> cfg.animFire, v -> cfg.animFire = v);
        addToggle(grid, "Anim: Portal", () -> cfg.animPortal, v -> cfg.animPortal = v);
        addToggle(grid, "Anim: Terrain", () -> cfg.animTerrain, v -> cfg.animTerrain = v);
    }

    private void buildHudTab(ZaymaxConfig cfg, GridPlacer grid) {
        addToggle(grid, "Show FPS", () -> cfg.showFps, v -> cfg.showFps = v);
        addToggle(grid, "Show Coordinates", () -> cfg.showCoordinates, v -> cfg.showCoordinates = v);
        addToggle(grid, "Show CPU %", () -> cfg.showCpu, v -> cfg.showCpu = v);
        addToggle(grid, "Show RAM MB", () -> cfg.showRam, v -> cfg.showRam = v);
        addToggle(grid, "Show Ping", () -> cfg.showPing, v -> cfg.showPing = v);
        addCycle(grid, "HUD Position", () -> cfg.hudPosition, () -> {
            cfg.hudPosition = "TOP_LEFT".equals(cfg.hudPosition) ? "TOP_RIGHT" : "TOP_LEFT";
        });
        addToggle(grid, "HUD Background", () -> cfg.hudBackground, v -> cfg.hudBackground = v);
    }

    private void buildPacksPresetsTab(ZaymaxConfig cfg, GridPlacer grid) {
        grid.place(this, Component.literal("Apply Potato Preset" + (cfg.potatoPresetActive ? " [ACTIVE]" : "")), btn -> {
            cfg.applyPotatoPreset();
            this.init();
        });
        grid.place(this, Component.literal("Apply Balanced Preset" + (!cfg.potatoPresetActive ? " [ACTIVE]" : "")), btn -> {
            cfg.applyBalancedPreset();
            this.init();
        });
        addToggle(grid, "Bypass Pack Format", () -> cfg.bypassPackFormat, v -> cfg.bypassPackFormat = v);
        addToggle(grid, "Auto-Load Packs", () -> cfg.autoLoadResourcePacks, v -> cfg.autoLoadResourcePacks = v);
        grid.place(this, Component.literal("Enable All Available Packs"), btn -> {
            ZaymaxPackManager.enableAllAvailablePacks();
            btn.setMessage(Component.literal("Packs Reloaded"));
        });
    }

    private void addToggle(GridPlacer grid, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        grid.place(this, toggleLabel(label, getter.getAsBoolean()), btn -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            btn.setMessage(toggleLabel(label, next));
            ZaymaxConfig.save();
        });
    }

    private void addCycle(GridPlacer grid, String label, Supplier<String> valueSupplier, Runnable onCycle) {
        grid.place(this, Component.literal(label + ": " + valueSupplier.get()), btn -> {
            onCycle.run();
            btn.setMessage(Component.literal(label + ": " + valueSupplier.get()));
            ZaymaxConfig.save();
        });
    }

    private static Component toggleLabel(String label, boolean enabled) {
        return Component.literal(label + ": " + (enabled ? "ON" : "OFF"));
    }

    private static int nextInt(int[] values, int current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    private static String nextString(String[] values, String current) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(current)) {
                return values[(i + 1) % values.length];
            }
        }
        return values[0];
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.fill(this.panelLeft, this.panelTop, this.panelLeft + this.panelWidth, this.panelTop + this.panelHeight, 0xCC121418);
        guiGraphics.renderOutline(this.panelLeft, this.panelTop, this.panelWidth, this.panelHeight, 0xFF3A414E);
        guiGraphics.drawCenteredString(this.font, this.title, this.panelLeft + this.panelWidth / 2, this.panelTop + 9, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ZaymaxConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    private static final class GridPlacer {
        private final int leftX;
        private final int rightX;
        private final int colWidth;
        private final int startY;
        private final int rowStep;
        private int index = 0;

        GridPlacer(int leftX, int rightX, int colWidth, int startY, int rowStep) {
            this.leftX = leftX;
            this.rightX = rightX;
            this.colWidth = colWidth;
            this.startY = startY;
            this.rowStep = rowStep;
        }

        void place(ZaymaxMenuScreen screen, Component text, Button.OnPress onPress) {
            int col = index & 1;
            int row = index >> 1;
            int x = col == 0 ? leftX : rightX;
            int y = startY + row * rowStep;
            int maxY = screen.panelTop + screen.panelHeight - 32;
            if (y + 18 <= maxY) {
                screen.addRenderableWidget(Button.builder(text, onPress).bounds(x, y, colWidth, 18).build());
            }
            index++;
        }
    }
}
