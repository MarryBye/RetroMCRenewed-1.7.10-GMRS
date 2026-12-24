package com.marrybye.retromcrenewed.mixins.early.weather;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/**
 * Extends vanilla snow support to leaves, top slabs, inverted stairs and fully snowed blocks, and melts multi-layer
 * snow one layer at a time.
 */
@Mixin(BlockSnow.class)
public class MixinBlockSnow {

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void weather$canPlaceBlockAt(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!WeatherConfig.enabled) {
            return;
        }
        Block below = world.getBlock(x, y - 1, z);
        if (!WeatherConfig.snowOnLeaves && SnowSupport.isLeafBlock(world, x, y - 1, z, below)) {
            cir.setReturnValue(false);
            return;
        }
        Block existing = world.getBlock(x, y, z);
        if (existing != Blocks.snow_layer && existing.getMaterial() != Material.air) {
            return;
        }
        // Only adds support; everything vanilla accepts stays valid.
        if (SnowSupport.canSupportSnow(world, x, y - 1, z)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void weather$updateTick(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!WeatherConfig.enabled) {
            return;
        }
        if (!WeatherConfig.snowMelting) {
            ci.cancel();
            return;
        }
        if (world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > 11) {
            int meta = world.getBlockMetadata(x, y, z);
            int layers = meta & 7;
            if (layers > 0) {
                world.setBlockMetadataWithNotify(x, y, z, layers - 1, 3);
            } else {
                world.setBlockToAir(x, y, z);
            }
            ci.cancel();
        }
    }
}
