package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiMainMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.menu.client.PanoramaRenderer;

@Mixin(GuiMainMenu.class)
public abstract class GuiMainMenuMixin {

    @WrapOperation(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiMainMenu;renderSkybox(IIF)V"))
    private void menu$renderPanorama(GuiMainMenu menu, int mouseX, int mouseY, float partialTicks,
        Operation<Void> original) {
        if (PanoramaRenderer.isActive()) PanoramaRenderer.render();
        else original.call(menu, mouseX, mouseY, partialTicks);
    }

    /** Newer versions do not make the panorama brighter at the top and darker at the bottom. */
    @WrapOperation(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiMainMenu;drawGradientRect(IIIIII)V"))
    private void menu$drawGradient(GuiMainMenu menu, int left, int top, int right, int bottom, int startColor,
        int endColor, Operation<Void> original) {
        if (!PanoramaRenderer.isActive()) original.call(menu, left, top, right, bottom, startColor, endColor);
    }
}
