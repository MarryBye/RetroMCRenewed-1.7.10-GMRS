package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.gui.Gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.textures.client.ModernSlider;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Inject(method = "drawTexturedModalRect", at = @At("HEAD"), cancellable = true)
    private void textures$drawHandle(int x, int y, int u, int v, int width, int height, CallbackInfo ci) {
        if (ModernSlider.drawHandle(x, y, u, v, width, height)) ci.cancel();
    }
}
