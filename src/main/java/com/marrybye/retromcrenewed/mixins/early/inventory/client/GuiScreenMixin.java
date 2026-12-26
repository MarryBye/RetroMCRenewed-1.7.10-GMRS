package com.marrybye.retromcrenewed.mixins.early.inventory.client;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.marrybye.retromcrenewed.modules.inventory.client.InventoryMouse;

@Mixin(GuiScreen.class)
public abstract class GuiScreenMixin {

    /** Before the screen, which may be one of another mod with its own way to handle the mouse. */
    @WrapWithCondition(
        method = "handleInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleMouseInput()V"))
    private boolean inventory$handleMouse(GuiScreen screen) {
        return !(screen instanceof GuiContainer container) || !InventoryMouse.handle(container);
    }
}
