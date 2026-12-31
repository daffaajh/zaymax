package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextureAtlasSprite.class)
public abstract class TextureAtlasSpriteMixin {
    @Unique
    private static final int CAT_NONE = 0;
    @Unique
    private static final int CAT_WATER = 1;
    @Unique
    private static final int CAT_LAVA = 2;
    @Unique
    private static final int CAT_FIRE = 3;
    @Unique
    private static final int CAT_PORTAL = 4;
    @Unique
    private static final int CAT_TERRAIN = 5;

    @Shadow
    @Final
    private SpriteContents contents;

    @Inject(method = "createTicker", at = @At("RETURN"), cancellable = true)
    private void zaymax$wrapAnimationTicker(CallbackInfoReturnable<TextureAtlasSprite.Ticker> cir) {
        TextureAtlasSprite.Ticker original = cir.getReturnValue();
        if (original == null) {
            return;
        }
        String path = this.contents.name().getPath();
        int category = zaymax$classifySprite(path);
        if (category == CAT_NONE) {
            return;
        }

        cir.setReturnValue(new TextureAtlasSprite.Ticker() {
            @Override
            public void tickAndUpload() {
                if (zaymax$isCategoryEnabled(category)) {
                    original.tickAndUpload();
                }
            }

            @Override
            public void close() {
                original.close();
            }
        });
    }

    @Unique
    private static int zaymax$classifySprite(String path) {
        if ("block/water_still".equals(path) || "block/water_flow".equals(path)) {
            return CAT_WATER;
        }
        if ("block/lava_still".equals(path) || "block/lava_flow".equals(path)) {
            return CAT_LAVA;
        }
        if ("block/fire_0".equals(path) || "block/fire_1".equals(path)
                || "block/soul_fire_0".equals(path) || "block/soul_fire_1".equals(path)) {
            return CAT_FIRE;
        }
        if ("block/nether_portal".equals(path)) {
            return CAT_PORTAL;
        }
        if (path.startsWith("block/")) {
            return CAT_TERRAIN;
        }
        return CAT_NONE;
    }

    @Unique
    private static boolean zaymax$isCategoryEnabled(int category) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        return switch (category) {
            case CAT_WATER -> cfg.animWater;
            case CAT_LAVA -> cfg.animLava;
            case CAT_FIRE -> cfg.animFire;
            case CAT_PORTAL -> cfg.animPortal;
            case CAT_TERRAIN -> cfg.animTerrain;
            default -> true;
        };
    }
}
