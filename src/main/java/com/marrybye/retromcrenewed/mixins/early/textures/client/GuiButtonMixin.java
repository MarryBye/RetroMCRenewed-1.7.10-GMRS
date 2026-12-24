package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.modules.textures.client.ModernSlider;

@Mixin(GuiButton.class)
public abstract class GuiButtonMixin {

    @Shadow
    @Final
    protected static ResourceLocation buttonTextures;
    @Shadow
    public int width;
    @Shadow
    public int xPosition;
    @Shadow
    protected boolean field_146123_n;

    /** The background consists of two halves. */
    @WrapOperation(
        method = "drawButton",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiButton;drawTexturedModalRect(IIIIII)V"))
    private void textures$drawTrack(GuiButton button, int x, int y, int u, int v, int width, int height,
        Operation<Void> original) {
        if (!ModernSlider.isDrawnBy(button)) {
            original.call(button, x, y, u, v, width, height);
        } else if (x == this.xPosition) {
            ModernGui.SLIDER.draw(x, y, this.width, height);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(buttonTextures);
        }
    }

    @WrapOperation(
        method = "drawButton",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiButton;mouseDragged(Lnet/minecraft/client/Minecraft;II)V"))
    private void textures$drawHandle(GuiButton button, Minecraft minecraft, int mouseX, int mouseY,
        Operation<Void> original) {
        boolean slider = ModernSlider.isDrawnBy(button);
        if (slider) ModernSlider.start(button, this.field_146123_n);
        original.call(button, minecraft, mouseX, mouseY);
        if (slider) ModernSlider.stop();
    }

    /** The text stays white, also under the mouse. */
    @ModifyConstant(
        method = "drawButton",
        constant = { @Constant(intValue = 14737632), @Constant(intValue = 16777120) })
    private int textures$whiteText(int color) {
        return ModernGui.hasWidgets() ? 0xFFFFFF : color;
    }
}
