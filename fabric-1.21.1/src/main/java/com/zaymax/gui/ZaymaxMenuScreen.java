package com.zaymax.gui;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.ZaymaxPackManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Tabbed Zaymax Optimizer configuration screen.
 * Safe for Minecraft 1.21+: does NOT call renderBackground() inside render() to avoid double-blur crashes.
 */
public class ZaymaxMenuScreen extends Screen {
    private static final int TAB_PERFORMANCE = 0;
    private static final int TAB_PARTICLES = 1;
    private static final int TAB_HUD = 2;
    private static final int TAB_PACKS = 3;

    private final Screen parent;
    private int activeTab = TAB_PERFORMANCE;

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
        this.panelWidth = Math.min(440, this.width - 24);
        this.panelHeight = Math.min(270, this.height - 24);
        this.panelLeft = (this.width - this.panelWidth) / 2;
        this.panelTop = (this.height - this.panelHeight) / 2;

        int tabY = this.panelTop + 26;
        int tabGap = 4;
        int tabWidth = (this.panelWidth - 20 - tabGap * 3) / 4;
        int tabX = this.panelLeft + 10;

        addTabButton(tabX, tabY, tabWidth, "Performance", TAB_PERFORMANCE);
        addTabButton(tabX + (tabWidth + tabGap), tabY, tabWidth, "Particles", TAB_PARTICLES);
        addTabButton(tabX + (tabWidth + tabGap) * 2, tabY, tabWidth, "HUD & QoL", TAB_HUD);
        addTabButton(tabX + (tabWidth + tabGap) * 3, tabY, tabWidth, "Packs", TAB_PACKS);

        int contentTop = tabY + 28;
        int colGap = 8;
        int colWidth = (this.panelWidth - 20 - colGap) / 2;
        int leftX = this.panelLeft + 10;
        int rightX = leftX + colWidth + colGap;

        ZaymaxConfig cfg = ZaymaxConfig.get();

        switch (this.activeTab) {
            case TAB_PERFORMANCE -> buildPerformanceTab(cfg, leftX, rightX, contentTop, colWidth);
            case TAB_PARTICLES -> buildParticlesTab(cfg, leftX, rightX, contentTop, colWidth);
            case TAB_HUD -> buildHudTab(cfg, leftX, rightX, contentTop, colWidth);
            case TAB_PACKS -> buildPacksTab(cfg, leftX, rightX, contentTop, colWidth);
            default -> {}
        }

        int footerY = this.panelTop + this.panelHeight - 26;
        this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> onClose())
                .bounds(this.width / 2 - 50, footerY, 100, 20)
                .build());
    }

    private void addTabButton(int x, int y, int width, String label, int tabIndex) {
        String text = (this.activeTab == tabIndex) ? "> " + label + " <" : label;
        Button btn = Button.builder(Component.literal(text), b -> {
            if (this.activeTab != tabIndex) {
                this.activeTab = tabIndex;
                this.rebuildWidgets();
            }
        }).bounds(x, y, width, 20).build();
        this.addRenderableWidget(btn);
    }

    private void buildPerformanceTab(ZaymaxConfig cfg, int leftX, int rightX, int y, int w) {
        int step = 22;
        // Presets row
        this.addRenderableWidget(Button.builder(
                Component.literal(cfg.potatoPresetActive ? "Preset: Potato [ACTIVE]" : "Apply Potato Preset"),
                b -> {
                    cfg.applyPotatoPreset();
                    this.rebuildWidgets();
                }).bounds(leftX, y, w, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(!cfg.potatoPresetActive ? "Preset: Balanced [ACTIVE]" : "Apply Balanced Preset"),
                b -> {
                    cfg.applyBalancedPreset();
                    this.rebuildWidgets();
                }).bounds(rightX, y, w, 20).build());

        y += step;
        addToggle(leftX, y, w, "Chunk Upload Budget", () -> cfg.chunkUploadBudget, v -> cfg.chunkUploadBudget = v);
        addCycle(rightX, y, w, "Upload Budget: " + cfg.chunkUploadBudgetMs + "ms", () -> {
            cfg.chunkUploadBudgetMs = switch (cfg.chunkUploadBudgetMs) {
                case 1 -> 2;
                case 2 -> 4;
                case 4 -> 8;
                default -> 1;
            };
        });

        y += step;
        addToggle(leftX, y, w, "Entity Culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v);
        addCycle(rightX, y, w, "Entity Dist: " + cfg.entityCullDistance + "m", () -> {
            cfg.entityCullDistance = cfg.entityCullDistance >= 80 ? 24 : cfg.entityCullDistance + 8;
        });

        y += step;
        addToggle(leftX, y, w, "Block Entity Culling", () -> cfg.blockEntityCulling, v -> cfg.blockEntityCulling = v);
        addCycle(rightX, y, w, "Item Dist: " + cfg.itemCullDistance + "m", () -> {
            cfg.itemCullDistance = cfg.itemCullDistance >= 48 ? 16 : cfg.itemCullDistance + 8;
        });

        y += step;
        addToggle(leftX, y, w, "Fast Leaves", () -> cfg.fastLeaves, v -> cfg.fastLeaves = v);
        addToggle(rightX, y, w, "Enchantment Glint", () -> cfg.enchantmentGlint, v -> cfg.enchantmentGlint = v);

        y += step;
        addToggle(leftX, y, w, "Entity Shadows", () -> cfg.entityShadows, v -> cfg.entityShadows = v);
        addToggle(rightX, y, w, "Cull Invis Stands", () -> cfg.cullInvisibleArmorStands, v -> cfg.cullInvisibleArmorStands = v);

        y += step;
        addToggle(leftX, y, w, "Clouds", () -> cfg.renderClouds, v -> cfg.renderClouds = v);
        addToggle(rightX, y, w, "Weather", () -> cfg.renderWeather, v -> cfg.renderWeather = v);

        y += step;
        addCycle(leftX, y, w, "Fog: " + cfg.fogMode, () -> {
            cfg.fogMode = switch (cfg.fogMode) {
                case "VANILLA" -> "FAST";
                case "FAST" -> "TERRAIN_OFF";
                default -> "VANILLA";
            };
        });
        addToggle(rightX, y, w, "Chunk Thread Limit", () -> cfg.chunkThreadLimiter, v -> cfg.chunkThreadLimiter = v);
    }

    private void buildParticlesTab(ZaymaxConfig cfg, int leftX, int rightX, int y, int w) {
        int step = 22;
        addToggle(leftX, y, w, "Particle Distance Limit", () -> cfg.particleLimitEnabled, v -> cfg.particleLimitEnabled = v);
        addCycle(rightX, y, w, "Max Particle Dist: " + cfg.maxParticleDistance + "m", () -> {
            cfg.maxParticleDistance = cfg.maxParticleDistance >= 48 ? 16 : cfg.maxParticleDistance + 8;
        });

        y += step;
        addToggle(leftX, y, w, "Explosions", () -> cfg.partExplosion, v -> cfg.partExplosion = v);
        addToggle(rightX, y, w, "Smoke", () -> cfg.partSmoke, v -> cfg.partSmoke = v);

        y += step;
        addToggle(leftX, y, w, "Crits", () -> cfg.partCrit, v -> cfg.partCrit = v);
        addToggle(rightX, y, w, "Water Splash", () -> cfg.partWaterSplash, v -> cfg.partWaterSplash = v);

        y += step;
        addToggle(leftX, y, w, "Potions", () -> cfg.partPotion, v -> cfg.partPotion = v);
        addToggle(rightX, y, w, "Portals", () -> cfg.partPortal, v -> cfg.partPortal = v);

        y += step;
        addToggle(leftX, y, w, "Block Break", () -> cfg.partBlockBreak, v -> cfg.partBlockBreak = v);
        addToggle(rightX, y, w, "Fireworks", () -> cfg.partFirework, v -> cfg.partFirework = v);

        y += step;
        addToggle(leftX, y, w, "Anim: Water", () -> cfg.animWater, v -> cfg.animWater = v);
        addToggle(rightX, y, w, "Anim: Lava", () -> cfg.animLava, v -> cfg.animLava = v);

        y += step;
        addToggle(leftX, y, w, "Anim: Fire", () -> cfg.animFire, v -> cfg.animFire = v);
        addToggle(rightX, y, w, "Anim: Portal", () -> cfg.animPortal, v -> cfg.animPortal = v);

        y += step;
        addToggle(leftX, y, w, "Anim: Terrain", () -> cfg.animTerrain, v -> cfg.animTerrain = v);
        addToggle(rightX, y, w, "Enchant & Drip", () -> cfg.partEnchant, v -> {
            cfg.partEnchant = v;
            cfg.partDrip = v;
            cfg.partRedstone = v;
        });
    }

    private void buildHudTab(ZaymaxConfig cfg, int leftX, int rightX, int y, int w) {
        int step = 22;
        addToggle(leftX, y, w, "Show FPS", () -> cfg.showFps, v -> cfg.showFps = v);
        addToggle(rightX, y, w, "Show Coordinates", () -> cfg.showCoordinates, v -> cfg.showCoordinates = v);

        y += step;
        addToggle(leftX, y, w, "Show CPU %", () -> cfg.showCpu, v -> cfg.showCpu = v);
        addToggle(rightX, y, w, "Show RAM MB", () -> cfg.showRam, v -> cfg.showRam = v);

        y += step;
        addToggle(leftX, y, w, "Show Ping", () -> cfg.showPing, v -> cfg.showPing = v);
        addToggle(rightX, y, w, "HUD Background", () -> cfg.hudBackground, v -> cfg.hudBackground = v);

        y += step;
        addCycle(leftX, y, w, "HUD Position: " + cfg.hudPosition, () -> {
            cfg.hudPosition = "TOP_LEFT".equals(cfg.hudPosition) ? "TOP_RIGHT" : "TOP_LEFT";
        });
        addToggle(rightX, y, w, "Smooth Chat", () -> cfg.smoothChat, v -> cfg.smoothChat = v);

        y += step;
        addToggle(leftX, y, w, "No Hurt Cam", () -> cfg.noHurtCam, v -> cfg.noHurtCam = v);
        addToggle(rightX, y, w, "Unfocused FPS Limit", () -> cfg.unfocusedFpsLimiter, v -> cfg.unfocusedFpsLimiter = v);

        y += step;
        addCycle(leftX, y, w, "Unfocused FPS: " + cfg.unfocusedFps, () -> {
            cfg.unfocusedFps = switch (cfg.unfocusedFps) {
                case 10 -> 15;
                case 15 -> 20;
                case 20 -> 30;
                default -> 10;
            };
        });
    }

    private void buildPacksTab(ZaymaxConfig cfg, int leftX, int rightX, int y, int w) {
        int step = 24;
        addToggle(leftX, y, w, "Bypass Pack Format", () -> cfg.bypassPackFormat, v -> cfg.bypassPackFormat = v);

        this.addRenderableWidget(Button.builder(Component.literal("Open Packs Folder"), btn -> {
            ZaymaxPackManager.openResourcePacksFolder();
        }).bounds(rightX, y, w, 20).build());

        y += step;
        this.addRenderableWidget(Button.builder(Component.literal("Reload Resource Packs"), btn -> {
            ZaymaxPackManager.reloadResourcePacks();
            this.rebuildWidgets();
        }).bounds(leftX, y, w, 20).build());
    }

    private void addToggle(int x, int y, int width, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        String text = label + ": " + (getter.getAsBoolean() ? "ON" : "OFF");
        this.addRenderableWidget(Button.builder(Component.literal(text), btn -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            ZaymaxConfig.save();
            btn.setMessage(Component.literal(label + ": " + (next ? "ON" : "OFF")));
        }).bounds(x, y, width, 20).build());
    }

    private void addCycle(int x, int y, int width, String text, Runnable action) {
        this.addRenderableWidget(Button.builder(Component.literal(text), btn -> {
            action.run();
            ZaymaxConfig.save();
            this.rebuildWidgets();
        }).bounds(x, y, width, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(this.panelLeft, this.panelTop, this.panelLeft + this.panelWidth, this.panelTop + this.panelHeight, 0xCC11141C);
        drawBorder(graphics, this.panelLeft, this.panelTop, this.panelWidth, this.panelHeight, 0xFF283044);
        graphics.fill(this.panelLeft, this.panelTop, this.panelLeft + this.panelWidth, this.panelTop + 2, 0xFF00E5FF);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // NOTE: Do NOT call this.renderBackground(...) here; super.render() already invokes it in 1.21+!
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.panelTop + 10, 0xFF00E5FF);

        if (this.activeTab == TAB_PACKS) {
            String info = "Resource Packs: " + ZaymaxPackManager.getSelectedPackCount()
                    + " active / " + ZaymaxPackManager.getAvailablePackCount() + " available";
            graphics.drawCenteredString(this.font, info, this.width / 2, this.panelTop + 112, 0xFFB8C2D6);
        }
    }

    private static void drawBorder(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public void onClose() {
        ZaymaxConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
