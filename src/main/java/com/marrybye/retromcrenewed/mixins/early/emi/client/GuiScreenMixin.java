package com.marrybye.retromcrenewed.mixins.early.emi.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiEvents;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void emi$onMouse(CallbackInfo info) {
        Object screen = this;
        // The creative inventory asks before its own handling.
        if (!(screen instanceof GuiContainer) || screen instanceof GuiContainerCreative) return;
        if (RetroEMI.handleMouseInput()) info.cancel();
    }

    @Inject(
        method = "drawDefaultBackground",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiScreen;drawWorldBackground(I)V",
            shift = At.Shift.AFTER))
    private void emi$drawBackground(CallbackInfo info) {
        if ((Object) this instanceof GuiContainer screen) EmiEvents.drawBackground(screen);
    }
}
