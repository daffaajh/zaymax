package com.zaymax.mixin;

import com.zaymax.gui.ZaymaxMenuScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public class PauseScreenMixin extends Screen {
    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void zaymax$addMenuButton(CallbackInfo ci) {
        this.addRenderableWidget(Button.builder(Component.literal("§6⚡ Zay Optimizer"), btn -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(new ZaymaxMenuScreen(this));
            }
        }).bounds(this.width / 2 - 102, this.height / 4 + 120 + 24, 204, 20).build());
    }
}
