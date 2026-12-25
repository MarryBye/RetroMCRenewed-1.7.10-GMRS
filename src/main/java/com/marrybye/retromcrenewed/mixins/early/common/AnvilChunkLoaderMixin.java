package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.core.OldWorlds;

@Mixin(AnvilChunkLoader.class)
public class AnvilChunkLoaderMixin {

    @Inject(method = "readChunkFromNBT", at = @At("HEAD"))
    private void common$convertOldBlocks(World world, NBTTagCompound level, CallbackInfoReturnable<Chunk> cir) {
        OldWorlds.convertChunk(level);
    }
}
