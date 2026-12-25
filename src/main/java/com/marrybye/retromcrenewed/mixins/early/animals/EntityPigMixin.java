package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** The tag {@code pig_food}. */
@Mixin(EntityPig.class)
public class EntityPigMixin {

    @ModifyReturnValue(method = "isBreedingItem", at = @At("RETURN"))
    private boolean animals$eatsMore(boolean isFood, ItemStack stack) {
        return isFood || stack != null
            && (stack.getItem() == Items.potato || stack.getItem() == ModernBlocks.getItem("beetroot"));
    }
}
