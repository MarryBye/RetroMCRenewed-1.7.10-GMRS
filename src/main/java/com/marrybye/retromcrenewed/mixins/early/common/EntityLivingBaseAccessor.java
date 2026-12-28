package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityLivingBase.class)
public interface EntityLivingBaseAccessor {

    @Accessor("isJumping")
    boolean retro$isJumping();

    @Invoker("dropFewItems")
    void retro$dropFewItems(boolean byPlayer, int looting);

    @Invoker("dropRareDrop")
    void retro$dropRareDrop(int looting);
}
