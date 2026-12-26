package com.marrybye.retromcrenewed.mixins.early.chests.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntityRendererChestHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.modules.chests.ChestsModule;
import com.marrybye.retromcrenewed.modules.chests.client.MetalChestRenderer;

/** For the chest in a minecart; 1.7.10 draws a wooden one for every unknown chest. */
@Mixin(TileEntityRendererChestHelper.class)
public class ChestHelperMixin {

    @Inject(method = "renderChest", at = @At("HEAD"), cancellable = true)
    private void chests$drawMetal(Block block, int damage, float brightness, CallbackInfo ci) {
        if (block != ChestsModule.chest) return;
        MetalChestRenderer.draw(ChestTier.get(damage));
        ci.cancel();
    }
}
