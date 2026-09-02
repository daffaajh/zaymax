package com.zaymax.pack;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ZaymaxPackManager {

    public static File getResourcePackDirectory() {
        Minecraft mc = Minecraft.getInstance();
        File folder = new File(mc.gameDirectory, "resourcepacks");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return folder;
    }

    public static void openResourcePackFolder() {
        try {
            File folder = getResourcePackDirectory();
            Util.getPlatform().openFile(folder);
        } catch (Throwable ignored) {}
    }

    public static void enableAllPacks() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        try {
            PackRepository repo = mc.getResourcePackRepository();
            repo.reload();

            List<String> selected = new ArrayList<>(repo.getSelectedIds());
            for (Pack pack : repo.getAvailablePacks()) {
                if (!selected.contains(pack.getId())) {
                    selected.add(pack.getId());
                }
            }

            repo.setSelected(selected);
            mc.options.resourcePacks.clear();
            mc.options.resourcePacks.addAll(selected);
            mc.options.save();
            mc.reloadResourcePacks();
        } catch (Throwable ignored) {}
    }

    public static void reloadPacks() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            try {
                mc.getResourcePackRepository().reload();
                mc.reloadResourcePacks();
            } catch (Throwable ignored) {}
        }
    }

    public static void autoLoadIfEnabled() {
        if (!ZaymaxConfig.get().autoLoadResourcePacks) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        try {
            PackRepository repo = mc.getResourcePackRepository();
            repo.reload();

            List<String> selected = new ArrayList<>(repo.getSelectedIds());
            boolean changed = false;
            for (Pack pack : repo.getAvailablePacks()) {
                if (!selected.contains(pack.getId())) {
                    selected.add(pack.getId());
                    changed = true;
                }
            }

            if (changed) {
                repo.setSelected(selected);
                mc.options.resourcePacks.clear();
                mc.options.resourcePacks.addAll(selected);
                mc.options.save();
            }
        } catch (Throwable ignored) {}
    }

    public static int getActivePacksCount() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getResourcePackRepository() != null) {
                return mc.getResourcePackRepository().getSelectedPacks().size();
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    public static int getAvailablePacksCount() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getResourcePackRepository() != null) {
                return mc.getResourcePackRepository().getAvailablePacks().size();
            }
        } catch (Throwable ignored) {}
        return 0;
    }
}
