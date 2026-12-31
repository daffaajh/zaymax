package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteTicker;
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
    private void zaymax$disableAnimatedTextures(CallbackInfoReturnable<SpriteTicker> cir) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (cfg.animWater && cfg.animLava && cfg.animFire && cfg.animPortal && cfg.animTerrain) {
            return;
        }
        ResourceLocation id = this.name();
        if (id == null) {
            return;
        }
        String path = id.getPath();
        if (!cfg.animWater && path.startsWith("block/water_")) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.animLava && path.startsWith("block/lava_")) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.animFire && path.startsWith("block/fire_")) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.animPortal && path.equals("block/nether_portal")) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.animTerrain && path.startsWith("block/")
            && !path.startsWith("block/water_")
            && !path.startsWith("block/lava_")
            && !path.startsWith("block/fire_")
            && !path.equals("block/nether_portal")) {
            cir.setReturnValue(null);
        }
    }
}
