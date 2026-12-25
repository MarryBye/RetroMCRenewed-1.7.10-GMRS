package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;

@Mixin(ItemBlock.class)
public class ItemBlockMixin {

    @Final
    @Shadow
    public Block field_150939_a;

    /** The block has been placed already. */
    @ModifyExpressionValue(
        method = "onItemUse",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/Block;stepSound:Lnet/minecraft/block/Block$SoundType;",
            opcode = Opcodes.GETFIELD))
    private Block.SoundType common$placeMaterial(Block.SoundType sound, @Local(argsOnly = true) World world,
        @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y,
        @Local(argsOnly = true, ordinal = 2) int z) {
        return this.field_150939_a instanceof IPlacedSound placed ? placed.getSound(world, x, y, z) : sound;
    }
}
