package com.marrybye.retromcrenewed.mixins.early.emi.client;

import net.minecraft.client.gui.inventory.GuiContainerCreative;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;

@Mixin(GuiContainerCreative.class)
public abstract class GuiContainerCreativeMixin {

    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void emi$onMouse(CallbackInfo info) {
        if (RetroEMI.handleMouseInput()) info.cancel();
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void emi$onKey(char letter, int key, CallbackInfo info) {
        if (RetroEMI.handleKeyboardInput()) info.cancel();
    }
}
