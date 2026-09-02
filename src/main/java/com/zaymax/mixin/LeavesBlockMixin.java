package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public class LeavesBlockMixin {

    @Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
    private void zaymax$skipLeavesRendering(BlockState state, BlockState adjacentBlockState, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (ZaymaxConfig.get().fastLeaves && state.getBlock() instanceof LeavesBlock && adjacentBlockState.getBlock() instanceof LeavesBlock) {
            cir.setReturnValue(true);
        }
    }
}
