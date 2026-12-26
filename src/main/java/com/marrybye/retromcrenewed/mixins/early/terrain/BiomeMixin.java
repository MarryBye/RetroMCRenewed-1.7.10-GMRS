package com.marrybye.retromcrenewed.mixins.early.terrain;

import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.terrain.world.SnowLine;

/** Moves the snow line up, so ordinary mountains stay green. Forge has no hook for the temperature at a height. */
@Mixin(BiomeGenBase.class)
public abstract class BiomeMixin {

    /** Stony shores have a temperature of 0.5 in Tectonic instead of 0.2. */
    private static final float WARMER_SHORE = 0.3F;

    @ModifyVariable(method = "getFloatTemperature", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private int terrain$raiseSnowLine(int y) {
        return y - SnowLine.offset();
    }

    @Inject(method = "getFloatTemperature", at = @At("RETURN"), cancellable = true)
    private void terrain$warmShore(int x, int y, int z, CallbackInfoReturnable<Float> result) {
        if ((Object) this == BiomeGenBase.stoneBeach && SnowLine.isActive()) {
            result.setReturnValue(result.getReturnValueF() + WARMER_SHORE);
        }
    }
}
