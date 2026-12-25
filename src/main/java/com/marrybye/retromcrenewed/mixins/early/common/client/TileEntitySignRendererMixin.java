package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.tileentity.TileEntitySign;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.sign.SignTexts;
import com.marrybye.retromcrenewed.common.sign.SignKind;

@Mixin(TileEntitySignRenderer.class)
public abstract class TileEntitySignRendererMixin {

    private static final String RENDER = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntitySign;DDDF)V";

    @Inject(
        method = RENDER,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/tileentity/TileEntitySignRenderer;func_147498_b()Lnet/minecraft/client/gui/FontRenderer;"))
    private void common$drawText(TileEntitySign sign, double x, double y, double z, float partialTicks,
        CallbackInfo ci) {
        SignTexts.draw(sign, SignKind.of(sign.getBlockType()));
    }

    @WrapOperation(
        method = RENDER,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private int common$isDrawn(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
        return 0;
    }
}
