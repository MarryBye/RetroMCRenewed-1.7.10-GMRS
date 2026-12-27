package com.marrybye.retromcrenewed.mixins.early.weather;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;
import com.marrybye.retromcrenewed.modules.weather.world.SnowChunkStorage;
import com.marrybye.retromcrenewed.modules.weather.world.SnowLogging;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/**
 * Routes vanilla world snow and water-freeze checks through this mod's biome and absolute winter rules without
 * breaking vanilla snow or ice outside those rules. The temperature value is changed with ModifyExpressionValue
 * instead of a conflicting Redirect, and the original biome temperature is kept whenever this module is disabled or the
 * biome is not snowy. Also converts snowlogged blocks that lose their block without a player (explosions, water,
 * fire, pistons) in the same tick.
 */
@Mixin(World.class)
public class MixinWorld {

    /** Snow, ice, rain on blocks and lightning. */
    @ModifyExpressionValue(
        method = { "canSnowAtBody", "canBlockFreezeBody", "canLightningStrikeAt" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"))
    private BiomeGenBase weather$biomeOfLand(BiomeGenBase biome, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 2) int z) {
        return ChangedBiomes.getForWeather((World) (Object) this, x, z, biome);
    }

    @ModifyExpressionValue(
        method = "canSnowAtBody",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F"))
    private float weather$snowTemperature(float original, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
        World world = (World) (Object) this;
        if (WeatherConfig.enabled && SnowSupport.isSnowyBiome(world, x, y, z)) {
            return -1.0F;
        }
        return original;
    }

    @ModifyExpressionValue(
        method = "canBlockFreezeBody",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F"))
    private float weather$freezeTemperature(float original, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 2) int z) {
        return SnowSupport.freezeTemperature((World) (Object) this, x, z, original);
    }

    @Inject(method = "setBlock", at = @At("RETURN"))
    private void weather$convertSnowloggedBlock(int x, int y, int z, Block blockIn, int metadataIn, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        World world = (World) (Object) this;
        if (world.isRemote || !WeatherConfig.enabled || !WeatherConfig.snowLogging || !WeatherConfig.realSnowLogging) {
            return;
        }
        // Almost every call ends here: the map lookup is cheaper than classifying the block.
        if (SnowChunkStorage.getLayers(world.provider.dimensionId, x, y, z) <= 0
            || SnowLogging.canHoldSnow(blockIn, metadataIn)) {
            return;
        }
        int layers = SnowLogging.takeLayersSilent(world, x, y, z);
        if (layers <= 0) {
            return;
        }
        if (blockIn.getMaterial() == Material.air) {
            SnowLogging.placeRealSnow(world, x, y, z, layers);
        } else if (SnowSupport.canSupportSnow(world, x, y, z)) {
            SnowLogging.placeRealSnow(world, x, y + 1, z, layers);
        } else {
            SnowLogging.dropSnowball(world, x, y, z, layers);
        }
        SnowLogging.sync(world, x, y, z);
    }
}
