package com.marrybye.retromcrenewed.mixins.early.weather;

import java.util.Random;

import net.minecraft.block.BlockMushroom;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.world.SnowLogging;

/** Clears the snow of a mushroom before it grows huge. Saplings use Forge's SaplingGrowTreeEvent instead. */
@Mixin(BlockMushroom.class)
public class MixinBlockMushroom {

    @Inject(method = "func_149884_c", at = @At("HEAD"))
    private void weather$clearSnowBeforeGrowth(World world, int x, int y, int z, Random random,
        CallbackInfoReturnable<Boolean> cir) {
        SnowLogging.clearForGrowth(world, x, y, z);
    }
}
