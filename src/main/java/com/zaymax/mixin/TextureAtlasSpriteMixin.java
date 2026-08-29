package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class TextureAtlasSpriteMixin {
    @Shadow
    public abstract ResourceLocation name();

    @Inject(method = "createTicker", at = @At("HEAD"), cancellable = true)
    private void zaymax$onCreateTicker(CallbackInfoReturnable<?> cir) {
        ResourceLocation loc = this.name();
        if (loc == null) return;
        String path = loc.getPath().toLowerCase();
        ZaymaxConfig cfg = ZaymaxConfig.get();

        if (!cfg.animWater && (path.contains("water") || path.contains("water_flow") || path.contains("water_still"))) {
            cir.setReturnValue(null);
        } else if (!cfg.animLava && (path.contains("lava") || path.contains("lava_flow") || path.contains("lava_still"))) {
            cir.setReturnValue(null);
        } else if (!cfg.animFire && (path.contains("fire") || path.contains("soul_fire"))) {
            cir.setReturnValue(null);
        } else if (!cfg.animPortal && (path.contains("portal") || path.contains("nether_portal"))) {
            cir.setReturnValue(null);
        } else if (!cfg.animRedstone && path.contains("redstone")) {
            cir.setReturnValue(null);
        } else if (!cfg.animExplosion && path.contains("explosion")) {
            cir.setReturnValue(null);
        } else if (!cfg.animFlame && path.contains("flame")) {
            cir.setReturnValue(null);
        } else if (!cfg.animSmoke && (path.contains("smoke") || path.contains("campfire"))) {
            cir.setReturnValue(null);
        } else if (!cfg.animTerrain && (path.contains("block/") || path.contains("terrain"))) {
            cir.setReturnValue(null);
        }
    }
}
