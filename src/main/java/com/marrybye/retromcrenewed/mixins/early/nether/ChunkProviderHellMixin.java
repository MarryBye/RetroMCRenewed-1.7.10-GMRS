package com.marrybye.retromcrenewed.mixins.early.nether;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderHell;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomeSource;
import com.marrybye.retromcrenewed.modules.nether.world.NetherSurface;

@Mixin(ChunkProviderHell.class)
public abstract class ChunkProviderHellMixin {

    @Shadow
    private World worldObj;
    @Shadow
    private Random hellRNG;

    @Unique
    private NetherSurface nether$surface;

    @WrapOperation(
        method = "provideChunk",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/gen/ChunkProviderHell;replaceBiomeBlocks(II[Lnet/minecraft/block/Block;[B[Lnet/minecraft/world/biome/BiomeGenBase;)V",
            remap = false))
    private void nether$replaceSurface(ChunkProviderHell provider, int chunkX, int chunkZ, Block[] blocks,
        byte[] metadata, BiomeGenBase[] biomes, Operation<Void> original) {
        if (!(this.worldObj.getWorldChunkManager() instanceof NetherBiomeSource)) {
            original.call(provider, chunkX, chunkZ, blocks, metadata, biomes);
            return;
        }
        Block[] raw = blocks.clone();
        original.call(provider, chunkX, chunkZ, blocks, metadata, biomes);
        if (this.nether$surface == null) this.nether$surface = new NetherSurface(this.worldObj.getSeed());
        this.nether$surface.replace(chunkX, chunkZ, raw, blocks, biomes, this.hellRNG);
    }
}
