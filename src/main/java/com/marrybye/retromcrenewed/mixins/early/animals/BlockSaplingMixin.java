package com.marrybye.retromcrenewed.mixins.early.animals;

import java.util.Random;

import net.minecraft.block.BlockSapling;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.animals.world.BeeNests;

@Mixin(BlockSapling.class)
public abstract class BlockSaplingMixin {

    /** The sapling became a tree. */
    @Inject(method = "func_149878_d", at = @At("TAIL"))
    private void animals$addBees(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (!world.isRemote) BeeNests.onTreeGrown(world, random, x, y, z);
    }
}
