package com.marrybye.retromcrenewed.mixins.early.weather.client;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.weather.client.SnowClientWorld;
import com.marrybye.retromcrenewed.modules.weather.world.SnowSupport;

/**
 * Flowers and modded plants inherit the plain block colour, so their tint has to be injected on Block itself. The
 * tint is blended with the unmodified base colour so texture and biome hue variation is preserved.
 */
@Mixin(Block.class)
public class MixinBlockPlantColor {

    @Inject(method = "colorMultiplier", at = @At("RETURN"), cancellable = true)
    private void weather$plantColor(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
        Block self = (Block) (Object) this;
        int metadata = world.getBlockMetadata(x, y, z);
        SnowSupport.TintKind kind = SnowSupport.classifyTintablePlant(world, x, y, z, self, metadata);
        if (kind == SnowSupport.TintKind.NONE) {
            return;
        }
        if (kind == SnowSupport.TintKind.LEAF) {
            if (SnowSupport.shouldTintLeaves(world, SnowClientWorld.resolve(world), x, y, z)) {
                cir.setReturnValue(SnowSupport.applyTint(cir.getReturnValue(), kind));
            }
            return;
        }
        if (SnowSupport.shouldTintPlants(world, SnowClientWorld.resolve(world), x, y, z)) {
            cir.setReturnValue(SnowSupport.applyTint(cir.getReturnValue(), kind));
        }
    }
}
