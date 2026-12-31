package com.zaymax;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.util.ArrayList;
import java.util.List;

public final class ZaymaxPackManager {
    private ZaymaxPackManager() {}

    public static void enableAllAvailablePacks() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return;
        }
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();

        List<String> selected = new ArrayList<>(repo.getSelectedIds());
        boolean changed = false;
        for (Pack pack : repo.getAvailablePacks()) {
            String id = pack.getId();
            if (!selected.contains(id) && pack.getCompatibility().isCompatible()) {
                selected.add(id);
                changed = true;
            }
        }

        if (changed) {
            repo.setSelected(selected);
            mc.options.updateResourcePacks(repo);
            mc.reloadResourcePacks();
        }
    }
}
