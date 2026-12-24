package com.marrybye.retromcrenewed.mixins.early.commands;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MapGenBase.class)
public interface MapGenBaseAccessor {

    @Accessor("worldObj")
    World commands$getWorld();

    @Accessor("worldObj")
    void commands$setWorld(World world);

    @Accessor("rand")
    Random commands$getRandom();
}
