package com.marrybye.retromcrenewed.mixins.early.weather;

import net.minecraft.block.material.Material;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.world.SnowLogging;

/**
 * Converts a broken snowlogged block's snow into a real snow layer immediately inside {@code removeBlock}, avoiding the
 * 1-tick empty ground gap that occurs when waiting for the next world tick.
 */
@Mixin(ItemInWorldManager.class)
public class MixinItemInWorldManager {

    @Shadow
    public World theWorld;

    @Unique
    private final java.util.ArrayDeque<Integer> weather$brokenSnowStack = new java.util.ArrayDeque<Integer>();

    @Inject(method = "removeBlock(IIIZ)Z", at = @At("HEAD"), remap = false)
    private void weather$captureBrokenSnow(int x, int y, int z, boolean canHarvest,
        CallbackInfoReturnable<Boolean> cir) {
        int layers = 0;
        if (this.theWorld != null && !this.theWorld.isRemote
            && WeatherConfig.enabled
            && WeatherConfig.snowLogging
            && WeatherConfig.realSnowLogging) {
            layers = SnowLogging.takeLayersSilent(this.theWorld, x, y, z);
        }
        this.weather$brokenSnowStack.push(layers);
    }

    @Inject(method = "removeBlock(IIIZ)Z", at = @At("RETURN"), remap = false)
    private void weather$restoreBrokenSnow(int x, int y, int z, boolean canHarvest,
        CallbackInfoReturnable<Boolean> cir) {
        int layers = this.weather$brokenSnowStack.isEmpty() ? 0 : this.weather$brokenSnowStack.pop();
        if (layers <= 0 || this.theWorld == null || this.theWorld.isRemote) {
            return;
        }
        if (cir.getReturnValue() && this.theWorld.getBlock(x, y, z)
            .getMaterial() == Material.air) {
            SnowLogging.placeRealSnow(this.theWorld, x, y, z, layers);
            SnowLogging.sync(this.theWorld, x, y, z);
        } else {
            // Break was cancelled or block stayed; restore the snowlog entry.
            SnowLogging.setLayers(this.theWorld, x, y, z, layers);
        }
    }
}
