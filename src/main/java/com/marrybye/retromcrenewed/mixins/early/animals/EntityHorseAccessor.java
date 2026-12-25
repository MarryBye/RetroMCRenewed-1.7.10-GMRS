package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.inventory.AnimalChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityHorse.class)
public interface EntityHorseAccessor {

    @Accessor
    AnimalChest getHorseChest();
}
