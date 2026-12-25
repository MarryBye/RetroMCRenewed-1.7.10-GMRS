package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkProviderEnd;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.end.world.EndBiomeSource;
import com.marrybye.retromcrenewed.modules.end.world.EndIslands;

/** The outer islands. */
@Mixin(ChunkProviderEnd.class)
public abstract class ChunkProviderEndMixin {

    @Shadow
    private World endWorld;

    @Unique
    private EndIslands end$islands;

    /** The height is 100 minus eight times this distance, so another distance gives the height of the other islands. */
    @WrapOperation(
        method = "initializeNoiseField",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MathHelper;sqrt_float(F)F"))
    private float end$addIslands(float square, Operation<Float> original, @Local(ordinal = 0) float x,
        @Local(ordinal = 1) float z) {
        if (!(this.endWorld.getWorldChunkManager() instanceof EndBiomeSource)) return original.call(square);
        if (this.end$islands == null) this.end$islands = new EndIslands(this.endWorld.getSeed());
        return (100 - this.end$islands.getHeight((int) x, (int) z)) / 8;
    }
}
