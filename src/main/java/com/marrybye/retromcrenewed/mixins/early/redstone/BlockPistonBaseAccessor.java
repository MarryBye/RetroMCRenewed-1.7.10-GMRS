package com.marrybye.retromcrenewed.mixins.early.redstone;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockPistonBase.class)
public interface BlockPistonBaseAccessor {

    @Invoker("canPushBlock")
    static boolean redstone$canPush(Block block, World world, int x, int y, int z, boolean destroy) {
        throw new AssertionError();
    }
}
