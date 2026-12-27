package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MapGenStructure.class)
public interface MapGenStructureAccessor {

    @Invoker("canSpawnStructureAtCoords")
    boolean common$isAt(int chunkX, int chunkZ);

    @Invoker("getStructureStart")
    StructureStart common$createStart(int chunkX, int chunkZ);
}
