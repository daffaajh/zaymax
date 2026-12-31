package com.zaymax;

import com.mojang.blaze3d.platform.InputConstants;
import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.CpuMonitor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ZaymaxClientMod implements ClientModInitializer {
    public static final String MODID = "zaymax";

    public static KeyMapping openMenuKey;
    private static boolean autoPacksChecked = false;

    @Override
    public void onInitializeClient() {
        ZaymaxConfig.init(FabricLoader.getInstance().getConfigDir());
        CpuMonitor.start();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.zaymax.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "key.categories.zaymax"
        ));

        ZoomHandler.zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.zaymax.zoom",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.zaymax"
        ));

        HudRenderCallback.EVENT.register(ZaymaxHUD::render);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc == null) {
                return;
            }
            while (openMenuKey.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new ZaymaxMenuScreen(null));
                } else if (mc.screen instanceof ZaymaxMenuScreen) {
                    mc.setScreen(null);
                }
            }

            if (!autoPacksChecked && mc.level != null) {
                autoPacksChecked = true;
                if (ZaymaxConfig.get().autoLoadResourcePacks) {
                    ZaymaxPackManager.enableAllAvailablePacks();
                }
            }
        });
    }
}
