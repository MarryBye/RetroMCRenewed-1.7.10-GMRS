package com.marrybye.retromcrenewed.mixins.early.weather.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/** Makes the drawn weather agree with the biomes where this module lets snow settle. */
@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

    @WrapOperation(
        method = { "renderRainSnow", "addRainParticles" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/WorldClient;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"),
        require = 0)
    private BiomeGenBase weather$biomeOfLand(WorldClient world, int x, int z, Operation<BiomeGenBase> original) {
        return ChangedBiomes.getForWeather(world, x, z, original.call(world, x, z));
    }

    /**
     * Vanilla picks rain or snow by temperature alone. Some modded biomes, such as the Dead Forest of Biomes O' Plenty,
     * enable snow but stay above the snow temperature, so rain fell there while snow settled on the ground.
     */
    @WrapOperation(
        method = { "renderRainSnow", "addRainParticles" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F"),
        require = 0)
    private float weather$snowyBiomeWeather(BiomeGenBase biome, int x, int y, int z, Operation<Float> original) {
        return SnowSupport.weatherTemperature(Minecraft.getMinecraft().theWorld, x, z, original.call(biome, x, y, z));
    }

    /** Biomes excluded in the options keep their own rain during absolute winter. */
    @ModifyExpressionValue(
        method = "renderRainSnow",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/WorldChunkManager;getTemperatureAtHeight(FI)F"),
        require = 0)
    private float weather$excludedBiomeWeather(float temperature, @Local BiomeGenBase biome) {
        World world = Minecraft.getMinecraft().theWorld;
        return SnowSupport.isAbsoluteWinter(world) && SnowSupport.isExcludedDimensionBiome(biome) ? biome.temperature
            : temperature;
    }

    /** Suppresses rain splash particles during absolute winter; snow is drawn by the weather renderer instead. */
    @Inject(method = "addRainParticles", at = @At("HEAD"), cancellable = true)
    private void weather$addRainParticles(CallbackInfo ci) {
        if (WeatherConfig.enabled && WeatherConfig.absoluteWinter) {
            World world = Minecraft.getMinecraft().theWorld;
            if (world != null && SnowSupport.isAbsoluteWinter(world)) {
                ci.cancel();
            }
        }
    }
}
