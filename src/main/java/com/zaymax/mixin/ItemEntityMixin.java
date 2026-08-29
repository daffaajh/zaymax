package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends net.minecraft.world.entity.Entity {

    @Shadow public abstract ItemStack getItem();
    @Shadow public abstract void setItem(ItemStack stack);

    public ItemEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void zaymax$onItemTick(CallbackInfo ci) {
        if (!this.level().isClientSide && ZaymaxConfig.get().itemStackMerge && (this.tickCount % 20 == 0)) {
            // Merge nearby dropped items within 2.5 blocks to drastically reduce entity counts
            List<ItemEntity> nearby = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(2.5D), item -> item.getId() != this.getId() && item.isAlive());
            for (ItemEntity other : nearby) {
                ItemStack myStack = this.getItem();
                ItemStack otherStack = other.getItem();

                if (ItemStack.isSameItemSameTags(myStack, otherStack)) {
                    int canAdd = myStack.getMaxStackSize() - myStack.getCount();
                    if (canAdd > 0) {
                        int toMove = Math.min(canAdd, otherStack.getCount());
                        myStack.grow(toMove);
                        otherStack.shrink(toMove);
                        this.setItem(myStack);

                        if (otherStack.isEmpty()) {
                            other.discard();
                        } else {
                            other.setItem(otherStack);
                        }
                    }
                }
            }
        }
    }
}
