package com.marrybye.retromcrenewed.mixins.early.caves.client;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.caves.client.SulfurWater;

/** Watches where sulfur is, see {@link SulfurWater}. */
@Mixin(Chunk.class)
public abstract class ChunkMixin {

    @Shadow
    public World worldObj;

    @Shadow
    public abstract Block getBlock(int x, int y, int z);

    @Inject(method = "fillChunk", at = @At("RETURN"))
    private void caves$onFilled(byte[] data, int sections, int extraSections, boolean complete, CallbackInfo ci) {
        if (this.worldObj.isRemote) SulfurWater.onChunkFilled((Chunk) (Object) this);
    }

    @Inject(method = "func_150807_a", at = @At("HEAD"))
    private void caves$watchSulfur(int x, int y, int z, Block block, int meta, CallbackInfoReturnable<Boolean> cir) {
        if (this.worldObj.isRemote) SulfurWater.onBlockChange((Chunk) (Object) this, this.getBlock(x, y, z), block);
    }
}
