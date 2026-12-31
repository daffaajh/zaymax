package com.zaymax;

import com.mojang.blaze3d.platform.InputConstants;
import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.CpuMonitor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

@Mod(ZaymaxMod.MODID)
public class ZaymaxMod {
    public static final String MODID = "zaymax";

    public static KeyMapping openMenuKey;
    private static boolean autoPacksChecked = false;

    public ZaymaxMod() {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }
        ClientInit.init();
    }

    private static final class ClientInit {
        private static void init() {
            ZaymaxConfig.init(FMLPaths.CONFIGDIR.get());
            CpuMonitor.start();

            openMenuKey = new KeyMapping(
                "key.zaymax.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.zaymax"
            );
            ZoomHandler.initKeyMapping();

            IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
            modBus.addListener(ClientInit::onRegisterKeyMappings);
            modBus.addListener(ClientInit::onRegisterGuiOverlays);

            MinecraftForge.EVENT_BUS.addListener(ClientInit::onClientTick);
            MinecraftForge.EVENT_BUS.addListener(ZoomHandler::onComputeFov);
            MinecraftForge.EVENT_BUS.addListener(ZoomHandler::onMouseScroll);
        }

        private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(openMenuKey);
            if (ZoomHandler.zoomKey != null) {
                event.register(ZoomHandler.zoomKey);
            }
        }

        private static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("zaymax_hud", ZaymaxHUD::render);
        }

        private static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) {
                return;
            }

            if (openMenuKey != null) {
                while (openMenuKey.consumeClick()) {
                    if (mc.screen == null) {
                        mc.setScreen(new ZaymaxMenuScreen(null));
                    } else if (mc.screen instanceof ZaymaxMenuScreen) {
                        mc.setScreen(null);
                    }
                }
            }

            if (!autoPacksChecked && mc.level != null) {
                autoPacksChecked = true;
                if (ZaymaxConfig.get().autoLoadResourcePacks) {
                    ZaymaxPackManager.enableAllAvailablePacks();
                }
            }
        }
    }
}
