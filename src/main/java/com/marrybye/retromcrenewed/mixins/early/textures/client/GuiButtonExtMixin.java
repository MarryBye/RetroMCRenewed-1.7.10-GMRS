package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.modules.textures.client.ModernSlider;

import cpw.mods.fml.client.config.GuiButtonExt;

/** The buttons of Forge, which draw themselves. */
@Mixin(GuiButtonExt.class)
public abstract class GuiButtonExtMixin extends GuiButton {

    private GuiButtonExtMixin(int id, int x, int y, String text) {
        super(id, x, y, text);
    }

    @WrapOperation(
        method = "drawButton",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/client/config/GuiUtils;drawContinuousTexturedBox(Lnet/minecraft/util/ResourceLocation;IIIIIIIIIIIIF)V",
            remap = false))
    private void textures$drawTrack(ResourceLocation texture, int x, int y, int u, int v, int width, int height,
        int textureWidth, int textureHeight, int top, int bottom, int left, int right, float zLevel,
        Operation<Void> original) {
        if (ModernSlider.isDrawnBy(this)) {
            ModernGui.SLIDER.draw(x, y, width, height);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(texture);
        } else {
            original.call(
                texture,
                x,
                y,
                u,
                v,
                width,
                height,
                textureWidth,
                textureHeight,
                top,
                bottom,
                left,
                right,
                zLevel);
        }
    }

    @WrapOperation(
        method = "drawButton",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/client/config/GuiButtonExt;mouseDragged(Lnet/minecraft/client/Minecraft;II)V"))
    private void textures$drawHandle(GuiButtonExt button, Minecraft minecraft, int mouseX, int mouseY,
        Operation<Void> original) {
        boolean slider = ModernSlider.isDrawnBy(button);
        if (slider) ModernSlider.start(button, this.field_146123_n);
        original.call(button, minecraft, mouseX, mouseY);
        if (slider) ModernSlider.stop();
    }

    @ModifyConstant(
        method = "drawButton",
        constant = { @Constant(intValue = 14737632), @Constant(intValue = 16777120) })
    private int textures$whiteText(int color) {
        return ModernGui.hasWidgets() ? 0xFFFFFF : color;
    }
}
