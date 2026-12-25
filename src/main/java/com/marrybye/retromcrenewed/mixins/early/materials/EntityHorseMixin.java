package com.marrybye.retromcrenewed.mixins.early.materials;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.materials.HorseArmor;

@Mixin(EntityHorse.class)
public abstract class EntityHorseMixin {

    @ModifyReturnValue(method = "getHorseArmorIndex", at = @At("RETURN"))
    private int materials$getArmorIndex(int index, ItemStack stack) {
        return index != 0 ? index : HorseArmor.getIndex(stack);
    }

    @ModifyReturnValue(method = "func_146085_a", at = @At("RETURN"))
    private static boolean materials$isArmor(boolean armor, Item item) {
        return armor || HorseArmor.isOwn(item);
    }

    @ModifyExpressionValue(
        method = "getTotalArmorValue",
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/passive/EntityHorse;armorValues:[I"))
    private int[] materials$getProtection(int[] values) {
        return HorseArmor.addProtection(values);
    }

    /** A click with any horse armour opens the inventory. */
    @ModifyExpressionValue(
        method = "interact",
        at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;iron_horse_armor:Lnet/minecraft/item/Item;"))
    private Item materials$isArmor(Item iron, EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        return held != null && HorseArmor.isOwn(held.getItem()) ? held.getItem() : iron;
    }
}
