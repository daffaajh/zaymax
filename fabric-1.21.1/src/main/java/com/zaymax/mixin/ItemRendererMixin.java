package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @ModifyVariable(method = "getFoilBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static boolean zaymax$toggleGlint(boolean hasGlint) {
        return hasGlint && ZaymaxConfig.get().enchantmentGlint;
    }

    @ModifyVariable(method = "getFoilBufferDirect", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static boolean zaymax$toggleGlintDirect(boolean hasGlint) {
        return hasGlint && ZaymaxConfig.get().enchantmentGlint;
    }
}
