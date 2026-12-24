package com.marrybye.retromcrenewed.mixins.early.ocean.client;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.ocean.world.ChunkBlockLight;

/** Joins the block light of a received chunk with the chunks that arrived before it. */
@Mixin(Chunk.class)
public abstract class ChunkClientMixin {

    @Shadow
    public World worldObj;

    @Inject(method = "fillChunk", at = @At("RETURN"))
    private void aqua$joinLight(byte[] data, int sections, int extraSections, boolean complete, CallbackInfo ci) {
        if (this.worldObj.isRemote && !this.worldObj.provider.hasNoSky) ChunkBlockLight.join((Chunk) (Object) this);
    }
}
