package com.marrybye.retromcrenewed.mixins.early.emi.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiEvents;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;

@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin extends GuiScreen {

    @Inject(method = "initGui", at = @At("TAIL"))
    private void emi$addWidgets(CallbackInfo info) {
        EmiScreenManager.addWidgets(this);
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void emi$onKey(char letter, int key, CallbackInfo info) {
        if (RetroEMI.handleKeyboardInput()) info.cancel();
    }

    /** Below the slots, so that the items of the window and what opens over them stay in front. */
    @Inject(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V",
            shift = At.Shift.AFTER))
    private void emi$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo info) {
        EmiEvents.render(mouseX, mouseY, partialTicks);
    }
}
