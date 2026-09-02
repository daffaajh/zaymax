package com.zaymax;

import com.mojang.blaze3d.platform.InputConstants;
import com.zaymax.config.ZaymaxConfig;
import com.zaymax.gui.ZaymaxHUD;
import com.zaymax.gui.ZaymaxMenuScreen;
import com.zaymax.pack.ZaymaxPackManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.CompletableFuture;

@Mod("zaymax")
public class ZaymaxMod {
    public static final String MOD_ID = "zaymax";
    public static KeyMapping openMenuKey;
    private static int memoryTrimTimer = 0;
    private static boolean packInitialized = false;

    public ZaymaxMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::registerKeys);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(com.zaymax.zoom.ZoomHandler.class);
        ZaymaxConfig.get(); // load config
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        // Optimize background thread priority to prevent CPU 90-100% saturation
        try {
            Thread.currentThread().setPriority(Thread.MAX_PRIORITY);
        } catch (Throwable ignored) {}
    }

    private void registerKeys(final RegisterKeyMappingsEvent event) {
        openMenuKey = new KeyMapping(
                "key.zaymax.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                "key.categories.zaymax"
        );
        event.register(openMenuKey);
        com.zaymax.zoom.ZoomHandler.registerKeys(event);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.Key event) {
        if (openMenuKey != null && openMenuKey.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen == null) {
                mc.setScreen(new ZaymaxMenuScreen(null));
            }
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay().id().equals(VanillaGuiOverlay.CHAT_PANEL.id())) {
            Minecraft mc = Minecraft.getInstance();
            ZaymaxHUD.render(event.getGuiGraphics(), mc.font);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            // Auto-load resource packs once client is fully booted and in-game/screen
            if (!packInitialized) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.getResourcePackRepository() != null) {
                    packInitialized = true;
                    ZaymaxPackManager.autoLoadIfEnabled();
                }
            }

            ZaymaxConfig config = ZaymaxConfig.get();
            if (config.memoryTrimmer) {
                memoryTrimTimer++;
                // Trim memory every ~90 seconds (1800 ticks) asynchronously to prevent CPU stutters
                if (memoryTrimTimer >= 1800) {
                    memoryTrimTimer = 0;
                    CompletableFuture.runAsync(() -> {
                        try {
                            Runtime runtime = Runtime.getRuntime();
                            long maxMemory = runtime.maxMemory();
                            long allocatedMemory = runtime.totalMemory();
                            long freeMemory = runtime.freeMemory();
                            long usedMemory = allocatedMemory - freeMemory;

                            if ((double) usedMemory / maxMemory > 0.80) {
                                System.gc();
                            }
                        } catch (Throwable ignored) {}
                    });
                }
            }
        }
    }

    public static void applyUltraPerformancePreset() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;

        try {
            // Apply lowest latency & highest FPS video settings
            mc.options.renderDistance().set(6);
            mc.options.simulationDistance().set(4);
            mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
            mc.options.ambientOcclusion().set(false);
            mc.options.particles().set(net.minecraft.client.ParticleStatus.MINIMAL);
            mc.options.entityDistanceScaling().set(0.5);
            mc.options.biomeBlendRadius().set(0);
            mc.options.enableVsync().set(false); // Unlock 60 FPS cap
            mc.options.framerateLimit().set(260); // 120-260 FPS unlocked
            mc.options.save();

            // Apply Zaymax max optimizations
            ZaymaxConfig cfg = ZaymaxConfig.get();
            cfg.fogMode = "OFF";
            cfg.entityShadows = false;
            cfg.animBlockEntities = false;
            cfg.fastMath = true;
            cfg.entityCulling = true;
            cfg.smartEntityTicking = true;
            cfg.fastCloud = false;
            cfg.renderWeather = false;
            cfg.enchantmentGlint = false;
            cfg.chunkMemoryOptimizer = true;
            cfg.undergroundCulling = true;
            cfg.fastLight = true;
            cfg.itemStackMerge = true;
            cfg.mobAiThrottling = true;
            cfg.unfocusedFpsLimiter = true;
            cfg.unfocusedFps = 3;
            cfg.fastLeaves = true;
            cfg.cullInvisibleEntities = true;
            cfg.bypassPackFormat = true;
            cfg.save();
        } catch (Throwable ignored) {}
    }
}
