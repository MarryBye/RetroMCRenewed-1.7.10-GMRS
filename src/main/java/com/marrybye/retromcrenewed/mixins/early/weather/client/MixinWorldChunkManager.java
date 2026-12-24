package com.marrybye.retromcrenewed.mixins.early.weather.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraft.world.biome.WorldChunkManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/** Forces the client weather renderer to draw snow instead of rain in dimensions with absolute winter. */
@Mixin(WorldChunkManager.class)
public class MixinWorldChunkManager {

    @Inject(method = "getTemperatureAtHeight", at = @At("HEAD"), cancellable = true)
    private void weather$getTemperatureAtHeight(float temperature, int height, CallbackInfoReturnable<Float> cir) {
        if (!WeatherConfig.enabled || !WeatherConfig.absoluteWinter) {
            return;
        }
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) {
            if (WeatherConfig.containsInt(WeatherConfig.absoluteWinterDimensions, 0)
                && !WeatherConfig.containsInt(WeatherConfig.excludedDimensions, 0)) {
                cir.setReturnValue(0.0F);
            }
            return;
        }
        if (SnowSupport.isAbsoluteWinter(world)) {
            cir.setReturnValue(0.0F);
        }
    }
}
