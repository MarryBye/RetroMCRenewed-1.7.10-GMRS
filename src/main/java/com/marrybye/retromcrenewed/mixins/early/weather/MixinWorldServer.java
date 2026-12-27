package com.marrybye.retromcrenewed.mixins.early.weather;

import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;

@Mixin(WorldServer.class)
public class MixinWorldServer {

    /** Rain that blocks notice, such as cauldrons. */
    @WrapOperation(
        method = "func_147456_g",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"))
    private BiomeGenBase weather$biomeOfLand(WorldServer world, int x, int z, Operation<BiomeGenBase> original) {
        return ChangedBiomes.getForWeather(world, x, z, original.call(world, x, z));
    }
}
