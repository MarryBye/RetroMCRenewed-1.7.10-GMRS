package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;

/** The sounds of hitting a block. */
@Mixin(PlayerControllerMP.class)
public class PlayerControllerMPMixin {

    @ModifyExpressionValue(
        method = "onPlayerDamageBlock",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/Block;stepSound:Lnet/minecraft/block/Block$SoundType;",
            opcode = Opcodes.GETFIELD))
    private Block.SoundType common$hitMaterial(Block.SoundType sound, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
        var world = Minecraft.getMinecraft().theWorld;
        return world.getBlock(x, y, z) instanceof IPlacedSound placed ? placed.getSound(world, x, y, z) : sound;
    }
}
