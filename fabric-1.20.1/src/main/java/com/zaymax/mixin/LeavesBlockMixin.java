package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin extends Block {
    protected LeavesBlockMixin(Properties properties) {
        super(properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        if (ZaymaxConfig.get().fastLeaves && adjacentState.getBlock() instanceof LeavesBlock) {
            return true;
        }
        return super.skipRendering(state, adjacentState, direction);
    }
}
