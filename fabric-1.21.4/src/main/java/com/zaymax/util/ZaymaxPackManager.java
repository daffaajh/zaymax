package com.zaymax.util;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

/**
 * Safe resource pack utilities using modern Path APIs.
 */
public final class ZaymaxPackManager {
    private ZaymaxPackManager() {}

    public static void openResourcePacksFolder() {
        Minecraft mc = Minecraft.getInstance();
        Util.getPlatform().openPath(mc.getResourcePackDirectory());
    }

    public static void reloadResourcePacks() {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        mc.options.updateResourcePacks(repo);
        mc.reloadResourcePacks();
    }

    public static int getAvailablePackCount() {
        return Minecraft.getInstance().getResourcePackRepository().getAvailableIds().size();
    }

    public static int getSelectedPackCount() {
        return Minecraft.getInstance().getResourcePackRepository().getSelectedIds().size();
    }
}
