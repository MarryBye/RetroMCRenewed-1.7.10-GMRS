package com.marrybye.retromcrenewed.mixins.early.mobs;

import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.monster.EntitySkeleton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntitySkeleton.class)
public interface EntitySkeletonAccessor {

    @Accessor("aiArrowAttack")
    EntityAIArrowAttack aqua$getArrowAttack();

    @Accessor("aiArrowAttack")
    void aqua$setArrowAttack(EntityAIArrowAttack attack);
}
