package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.GuiButton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.client.gui.Sliders;

@Mixin(GuiButton.class)
public abstract class GuiButtonMixin {

    @Inject(method = "mousePressed", at = @At("RETURN"))
    private void retromc$press(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) Sliders.press((GuiButton) (Object) this);
    }
}
