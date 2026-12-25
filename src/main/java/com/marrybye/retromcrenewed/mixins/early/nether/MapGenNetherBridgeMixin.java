package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.world.gen.structure.MapGenNetherBridge;
import net.minecraft.world.gen.structure.MapGenStructure;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.world.structure.NetherComplexes;

@Mixin(MapGenNetherBridge.class)
public abstract class MapGenNetherBridgeMixin extends MapGenStructure {

    /** Fortresses share their places with the bastions. */
    @WrapMethod(method = "canSpawnStructureAtCoords")
    private boolean nether$sharePlaces(int chunkX, int chunkZ, Operation<Boolean> original) {
        return NetherConfig.generateBastions ? NetherComplexes.isFortress(this.worldObj, chunkX, chunkZ)
            : original.call(chunkX, chunkZ);
    }
}
