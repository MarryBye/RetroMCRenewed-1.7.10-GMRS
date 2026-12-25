package com.marrybye.retromcrenewed.mixins.early.nature;

import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerBiome;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;

/** AddBambooJungleLayer of 1.14. */
@Mixin(GenLayerBiome.class)
public abstract class GenLayerBiomeMixin extends GenLayer {

    private GenLayerBiomeMixin(long seed) {
        super(seed);
    }

    @ModifyReturnValue(method = "getInts", at = @At("RETURN"))
    private int[] nature$addBamboo(int[] biomes, int areaX, int areaZ, int width, int depth) {
        for (int z = 0; z < depth; z++) for (int x = 0; x < width; x++) {
            this.initChunkSeed(areaX + x + 1001, areaZ + z);
            if (NatureBiomes.replacesJungle(biomes[x + z * width], this.nextInt(10)))
                biomes[x + z * width] = NatureBiomes.bambooJungle.biomeID;
        }
        return biomes;
    }
}
