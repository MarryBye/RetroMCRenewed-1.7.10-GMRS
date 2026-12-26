package com.marrybye.retromcrenewed.mixins.early.cauldron;

import net.minecraft.block.BlockCauldron;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.cauldron.CauldronContent;

@Mixin(WorldServer.class)
public abstract class WorldServerMixin {

    /** 1.7.10 tells blocks only about rain, so snow in the biomes that have nothing else is passed on here. */
    @WrapOperation(
        method = "func_147456_g",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"))
    private BiomeGenBase cauldron$snow(WorldServer world, int x, int z, Operation<BiomeGenBase> original) {
        BiomeGenBase biome = original.call(world, x, z);
        int y = world.getPrecipitationHeight(x, z) - 1;
        if (biome.getEnableSnow() && !biome.canSpawnLightningBolt()
            && world.getBlock(x, y, z) instanceof BlockCauldron) {
            CauldronContent.precipitate(world, x, y, z);
        }
        return biome;
    }
}
