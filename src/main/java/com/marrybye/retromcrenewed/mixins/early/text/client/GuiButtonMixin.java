package com.marrybye.retromcrenewed.mixins.early.text.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.text.client.ScrollingText;

@Mixin(GuiButton.class)
public abstract class GuiButtonMixin {

    @Shadow
    public int width;
    @Shadow
    public int height;
    @Shadow
    public int xPosition;
    @Shadow
    public int yPosition;

    @WrapOperation(
        method = "drawButton",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiButton;drawCenteredString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V"))
    private void text$drawText(GuiButton button, FontRenderer font, String text, int x, int y, int color,
        Operation<Void> original) {
        if (ScrollingText.isNeeded(font, text, this.width)) {
            ScrollingText.draw(font, text, this.xPosition, this.yPosition, y, this.width, this.height, color);
        } else {
            original.call(button, font, text, x, y, color);
        }
    }
}
