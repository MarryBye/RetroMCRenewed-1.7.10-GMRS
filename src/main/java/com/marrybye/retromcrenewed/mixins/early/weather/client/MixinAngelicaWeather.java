package com.marrybye.retromcrenewed.mixins.early.weather.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/**
 * Angelica replaces the vanilla weather renderer, so {@link MixinEntityRenderer} never runs with it. Its columns sample
 * the temperature near sea level and derive the other heights themselves. Without Angelica this mixin has no target.
 */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.render.WeatherColumns", remap = false)
public class MixinAngelicaWeather {

    @WrapOperation(
        method = "sample",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/WorldClient;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;",
            remap = true),
        remap = false,
        require = 0)
    private BiomeGenBase weather$biomeOfLand(WorldClient world, int x, int z, Operation<BiomeGenBase> original) {
        return ChangedBiomes.getForWeather(world, x, z, original.call(world, x, z));
    }

    @WrapOperation(
        method = "sample",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F",
            remap = true),
        remap = false,
        require = 0)
    private float weather$snowyBiomeWeather(BiomeGenBase biome, int x, int y, int z, Operation<Float> original) {
        return SnowSupport.weatherTemperature(Minecraft.getMinecraft().theWorld, x, z, original.call(biome, x, y, z));
    }
}
