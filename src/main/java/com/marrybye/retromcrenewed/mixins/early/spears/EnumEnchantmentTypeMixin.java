package com.marrybye.retromcrenewed.mixins.early.spears;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;

/** The tag enchantable/melee_weapon: spears take what swords do, except for Sweeping Edge, which checks by itself. */
@Mixin(EnumEnchantmentType.class)
public abstract class EnumEnchantmentTypeMixin {

    @ModifyReturnValue(method = "canEnchantItem", at = @At("RETURN"))
    private boolean spears$isWeapon(boolean original, Item item) {
        return original || (Object) this == EnumEnchantmentType.weapon && item instanceof ItemSpear;
    }
}
