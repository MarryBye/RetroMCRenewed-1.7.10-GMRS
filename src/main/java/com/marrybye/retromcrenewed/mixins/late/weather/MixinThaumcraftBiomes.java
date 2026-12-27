package com.marrybye.retromcrenewed.mixins.late.weather;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.weather.handler.SnowSyncHandler;

/** Nodes, taint and flowers of Thaumcraft change biomes here, one column after the other. */
@Pseudo
@Mixin(targets = "thaumcraft.common.lib.utils.Utils", remap = false)
public class MixinThaumcraftBiomes {

    @Inject(method = "setBiomeAt", at = @At("TAIL"), remap = false, require = 0)
    private static void weather$tellOriginalBiome(World world, int x, int z, BiomeGenBase biome, CallbackInfo ci) {
        SnowSyncHandler.onBiomeChanged(world, x, z, biome);
    }
}
