package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;

/** The sound of breaking a block, which is played while the block still exists. */
@Mixin(RenderGlobal.class)
public class RenderGlobalMixin {

    @Shadow
    private WorldClient theWorld;

    @ModifyExpressionValue(
        method = "playAuxSFX",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/Block;stepSound:Lnet/minecraft/block/Block$SoundType;",
            opcode = Opcodes.GETFIELD))
    private Block.SoundType common$breakMaterial(Block.SoundType sound, @Local(argsOnly = true, ordinal = 1) int x,
        @Local(argsOnly = true, ordinal = 2) int y, @Local(argsOnly = true, ordinal = 3) int z) {
        return this.theWorld.getBlock(x, y, z) instanceof IPlacedSound placed ? placed.getSound(this.theWorld, x, y, z)
            : sound;
    }
}
