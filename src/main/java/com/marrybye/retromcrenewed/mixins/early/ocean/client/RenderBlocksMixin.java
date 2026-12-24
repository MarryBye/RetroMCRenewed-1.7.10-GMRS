package com.marrybye.retromcrenewed.mixins.early.ocean.client;

import net.minecraft.block.BlockCauldron;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.client.render.TessellatorAccess;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.world.BiomeWaterFogColors;

@Mixin(RenderBlocks.class)
public abstract class RenderBlocksMixin {

    @Shadow
    public IBlockAccess blockAccess;

    /** Vanilla draws the water of a cauldron untinted, which would show the grey texture. */
    @Inject(
        method = "renderBlockCauldron",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockLiquid;getLiquidIcon(Ljava/lang/String;)Lnet/minecraft/util/IIcon;"))
    private void aqua$tintCauldronWater(BlockCauldron cauldron, int x, int y, int z,
        CallbackInfoReturnable<Boolean> cir) {
        TessellatorAccess.current()
            .setColorOpaque_I(
                OceanConfig.newWaterColors ? BiomeWaterFogColors.getBlendedWaterColor(this.blockAccess, x, y, z)
                    : BiomeWaterFogColors.LEGACY_WATER_COLOR);
    }
}
