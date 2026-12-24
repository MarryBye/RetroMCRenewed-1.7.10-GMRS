package com.marrybye.retromcrenewed.mixins.early.wetlands.client;

import net.minecraft.block.BlockLeaves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

/**
 * Vanilla only calls {@code setGraphicsLevel} for the two built-in leaf blocks, so modded leaves keep the fast-mode
 * default forever. Mirror the current fancy-graphics setting every time renderers are reloaded.
 */
@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {

    @Inject(method = "loadRenderers", at = @At("HEAD"))
    private void aqua$updateModdedLeafGraphics(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.gameSettings == null) return;
        if (WetlandBlocks.mangroveLeaves instanceof BlockLeaves leaves) {
            leaves.setGraphicsLevel(minecraft.gameSettings.fancyGraphics);
        }
    }
}
