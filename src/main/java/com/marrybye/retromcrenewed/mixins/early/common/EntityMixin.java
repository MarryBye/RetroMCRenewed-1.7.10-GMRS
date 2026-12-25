package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;

@Mixin(Entity.class)
public class EntityMixin {

    @Shadow
    public World worldObj;

    @ModifyExpressionValue(
        method = "func_145780_a",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/Block;stepSound:Lnet/minecraft/block/Block$SoundType;",
            opcode = Opcodes.GETFIELD,
            ordinal = 0))
    private Block.SoundType common$stepOnMaterial(Block.SoundType sound, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z,
        @Local(argsOnly = true) Block block) {
        return block instanceof IPlacedSound placed ? placed.getSound(this.worldObj, x, y, z) : sound;
    }
}
