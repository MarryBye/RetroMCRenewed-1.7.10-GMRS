package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    @WrapWithCondition(
        method = "handleInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleMouseInput()V"))
    private boolean retromc$scroll(GuiScreen screen) {
        return !Wheel.handle(screen);
    }
}
