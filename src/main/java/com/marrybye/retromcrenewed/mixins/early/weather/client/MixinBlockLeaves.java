package com.marrybye.retromcrenewed.mixins.early.weather.client;

import net.minecraft.block.BlockLeaves;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.client.SnowClientWorld;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/**
 * Keeps the vanilla leaf texture and only blends a frost tint while the canopy is covered by snow or sits on an open
 * snowy column. Under a solid roof the leaves stay green.
 */
@Mixin(BlockLeaves.class)
public class MixinBlockLeaves {

    @Inject(method = "colorMultiplier", at = @At("RETURN"), cancellable = true)
    private void weather$colorMultiplier(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        if (SnowSupport.shouldTintLeaves(world, SnowClientWorld.resolve(world), x, y, z)) {
            cir.setReturnValue(SnowSupport.applyTint(cir.getReturnValue(), SnowSupport.TintKind.LEAF));
        }
    }
}
