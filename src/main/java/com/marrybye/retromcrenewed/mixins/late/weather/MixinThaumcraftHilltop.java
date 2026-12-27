package com.marrybye.retromcrenewed.mixins.late.weather;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/** The stones on hills get no vines in snowy biomes. Thaumcraft does not notice snow that comes from the height. */
@Pseudo
@Mixin(targets = "thaumcraft.common.lib.world.WorldGenHilltopStones", remap = false)
public class MixinThaumcraftHilltop {

    @WrapOperation(
        method = { "generate", "func_76484_a" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getEnableSnow()Z", remap = true),
        remap = false,
        require = 0)
    private boolean weather$isSnowy(BiomeGenBase biome, Operation<Boolean> original,
        @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
        return original.call(biome) || SnowSupport.isSnowyBiome(world, x, y, z);
    }
}
