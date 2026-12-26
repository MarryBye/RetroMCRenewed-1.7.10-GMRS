package com.marrybye.retromcrenewed.mixins.early.pale;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerBiome;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;

/** Pale gardens in place of some dark forests. */
@Mixin(GenLayerBiome.class)
public abstract class GenLayerBiomeMixin extends GenLayer {

    private GenLayerBiomeMixin(long seed) {
        super(seed);
    }

    @ModifyReturnValue(method = "getInts", at = @At("RETURN"))
    private int[] pale$addPaleGardens(int[] biomes, int areaX, int areaZ, int width, int depth) {
        for (int z = 0; z < depth; z++) for (int x = 0; x < width; x++) {
            this.initChunkSeed(areaX + x + 2003, areaZ + z);
            if (PaleBiomes.replacesDarkForest(biomes[x + z * width], this.nextInt(4)))
                biomes[x + z * width] = PaleBiomes.paleGarden.biomeID;
        }
        return biomes;
    }
}
