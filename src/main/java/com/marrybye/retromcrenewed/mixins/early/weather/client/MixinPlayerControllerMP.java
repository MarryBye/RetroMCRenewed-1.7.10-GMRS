package com.marrybye.retromcrenewed.mixins.early.weather.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.client.SnowClientData;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/**
 * Predictively replaces a locally broken snowlogged block with a real snow layer on the client so there is no 1-tick
 * empty ground flash while waiting for the server block update.
 */
@Mixin(PlayerControllerMP.class)
public class MixinPlayerControllerMP {

    @Shadow
    @Final
    private Minecraft mc;

    @Unique
    private int weather$brokenSnowLayers;

    @Inject(method = "onPlayerDestroyBlock", at = @At("HEAD"))
    private void weather$captureClientBrokenSnow(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        this.weather$brokenSnowLayers = 0;
        if (!WeatherConfig.enabled || !WeatherConfig.snowLogging || !WeatherConfig.realSnowLogging) {
            return;
        }
        this.weather$brokenSnowLayers = SnowClientData.get(x, y, z);
    }

    @Inject(method = "onPlayerDestroyBlock", at = @At("RETURN"))
    private void weather$predictClientBrokenSnow(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        int layers = this.weather$brokenSnowLayers;
        this.weather$brokenSnowLayers = 0;
        if (layers <= 0 || !cir.getReturnValue() || this.mc == null || this.mc.theWorld == null) {
            return;
        }
        World world = this.mc.theWorld;
        SnowClientData.set(x, y, z, 0);
        if (world.getBlock(x, y, z)
            .getMaterial() == Material.air && SnowSupport.canSupportSnow(world, x, y - 1, z)) {
            int meta = Math.max(0, Math.min(7, layers - 1));
            world.setBlock(x, y, z, Blocks.snow_layer, meta, 3);
        }
    }
}
