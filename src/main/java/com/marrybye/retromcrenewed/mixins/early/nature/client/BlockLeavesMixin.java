package com.marrybye.retromcrenewed.mixins.early.nature.client;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nature.NatureModule;

@Mixin(BlockLeaves.class)
public abstract class BlockLeavesMixin {

    @Inject(method = "randomDisplayTick", at = @At("TAIL"))
    private void nature$dropLeaf(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        NatureModule.get()
            .showLeaf(world, x, y, z, (Block) (Object) this);
    }
}
