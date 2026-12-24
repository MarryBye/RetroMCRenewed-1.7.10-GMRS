package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.GameModes;

@Mixin(EntityLivingBase.class)
public class EntityLivingBaseMixin {

    /** Arrows fly through spectators, and mobs do not push them. */
    @ModifyReturnValue(method = { "canBeCollidedWith", "canBePushed" }, at = @At("RETURN"))
    private boolean commands$passThrough(boolean collides) {
        return collides && !GameModes.isSpectator(this);
    }
}
