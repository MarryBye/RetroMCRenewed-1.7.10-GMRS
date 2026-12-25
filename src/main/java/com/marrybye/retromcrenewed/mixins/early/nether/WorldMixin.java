package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

@Mixin(World.class)
public abstract class WorldMixin {

    /** Soul fire is put out by hand too. */
    @ModifyExpressionValue(
        method = "extinguishFire",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
    private Block nether$extinguishSoulFire(Block block) {
        return block == NetherBlocks.soulFire ? Blocks.fire : block;
    }
}
