package com.marrybye.retromcrenewed.mixins.early.ocean;

import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.client.render.BiomeWaterFogColors;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.FrozenOceanSurface;

@Mixin(BiomeGenBase.class)
public abstract class BiomeMixin {

    @Shadow(remap = false)
    public abstract int getWaterColorMultiplier();

    /* For OptiFine */
    @SuppressWarnings("unused")
    public int aqua$waterColorMultiplier() {
        if (OceanConfig.newWaterColors) {
            /* We might call getWaterColorForBiome twice, but it's fine because it caches after the first call */
            return BiomeWaterFogColors.getWaterColorForBiome((BiomeGenBase) (Object) this, getWaterColorMultiplier());
        } else return getWaterColorMultiplier();
    }

    /**
     * 26.4 {@code TemperatureModifier.FROZEN}: parts of the frozen ocean are at 0.2 and do not freeze over. Adds to the
     * result instead of replacing it, so the height rules of world generation mods stay in effect.
     */
    @Inject(method = "getFloatTemperature", at = @At("RETURN"), cancellable = true)
    private void aqua$openWaterInFrozenOcean(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
        if ((Object) this == AquaBiomes.frozenOcean && FrozenOceanSurface.isOpenWater(x, z)) {
            cir.setReturnValue(cir.getReturnValueF() + 0.2F);
        }
    }

    @Inject(method = "getWaterColorMultiplier", at = @At("TAIL"), remap = false, cancellable = true)
    private void forceNewColor(CallbackInfoReturnable<Integer> cir) {
        if (OceanConfig.newWaterColors) {
            cir.setReturnValue(
                BiomeWaterFogColors.getWaterColorForBiome((BiomeGenBase) (Object) this, cir.getReturnValue()));
        }
    }
}
