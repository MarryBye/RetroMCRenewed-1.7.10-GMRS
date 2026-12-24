package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;

@Mixin(GuiTextField.class)
public abstract class GuiTextFieldMixin {

    @Shadow
    public int xPosition;

    @Shadow
    public abstract boolean isFocused();

    /** The first rectangle is the border, the second one the inside. */
    @WrapOperation(
        method = "drawTextBox",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiTextField;drawRect(IIIII)V"))
    private void textures$drawBox(int left, int top, int right, int bottom, int color, Operation<Void> original) {
        if (!ModernGui.hasWidgets()) {
            original.call(left, top, right, bottom, color);
        } else if (left < this.xPosition) {
            ModernGui.drawTextField(left, top, right - left, bottom - top, isFocused());
        }
    }
}
