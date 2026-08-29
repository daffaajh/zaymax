package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class BlockEntityAnimMixin {

    @Mixin(ChestBlockEntity.class)
    public static class ChestBlockMixin {
        @Inject(method = "lidAnimateTick", at = @At("HEAD"), cancellable = true)
        private static void zaymax$onChestLidTick(Level level, BlockPos pos, BlockState state, ChestBlockEntity blockEntity, CallbackInfo ci) {
            if (!ZaymaxConfig.get().animBlockEntities) {
                ci.cancel();
            }
        }
    }

    @Mixin(EnchantmentTableBlockEntity.class)
    public static class EnchantTableMixin {
        @Inject(method = "bookAnimationTick", at = @At("HEAD"), cancellable = true)
        private static void zaymax$onBookAnimTick(Level level, BlockPos pos, BlockState state, EnchantmentTableBlockEntity blockEntity, CallbackInfo ci) {
            if (level.isClientSide && !ZaymaxConfig.get().animBlockEntities) {
                ci.cancel();
            }
        }
    }
}
