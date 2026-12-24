package com.marrybye.retromcrenewed.mixins.early.foliage;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLivingBase.class)
public interface AccessorEntityLivingBase {

    @Accessor("isJumping")
    boolean foliage$isJumping();
}
