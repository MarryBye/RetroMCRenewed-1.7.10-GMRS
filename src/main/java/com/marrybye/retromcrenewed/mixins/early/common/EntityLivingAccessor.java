package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.pathfinding.PathNavigate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The parts that move a mob, which 26.4 lets every mob replace. */
@Mixin(EntityLiving.class)
public interface EntityLivingAccessor {

    @Accessor("moveHelper")
    void retro$setMoveHelper(EntityMoveHelper helper);

    @Accessor("jumpHelper")
    void retro$setJumpHelper(EntityJumpHelper helper);

    @Accessor("navigator")
    void retro$setNavigator(PathNavigate navigator);

    @Accessor("equipmentDropChances")
    float[] retro$getEquipmentDropChances();
}
