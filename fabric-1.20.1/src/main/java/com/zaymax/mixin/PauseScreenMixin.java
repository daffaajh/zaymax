package com.zaymax.mixin;

import com.zaymax.ZaymaxMenuScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void zaymax$addMenuButton(CallbackInfo ci) {
        this.addRenderableWidget(
            Button.builder(Component.literal("Zaymax"), btn -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new ZaymaxMenuScreen(this));
                }
            }).bounds(8, 8, 72, 20).build()
        );
    }
}
