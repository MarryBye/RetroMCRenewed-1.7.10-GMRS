package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.structure.MapGenStructure;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.commands.Structures;

@Mixin(MapGenBase.class)
public class MapGenBaseMixin {

    /** Every structure of the game and of mods comes through here, so /locate knows them without asking the mods. */
    @Inject(method = "func_151539_a", at = @At("HEAD"))
    private void commands$remember(IChunkProvider provider, World world, int chunkX, int chunkZ, Block[] blocks,
        CallbackInfo ci) {
        if ((Object) this instanceof MapGenStructure structure) Structures.remember(world, structure);
    }
}
