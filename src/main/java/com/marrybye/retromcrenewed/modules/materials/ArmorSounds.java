package com.marrybye.retromcrenewed.modules.materials;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.item.IWearable;
import com.marrybye.retromcrenewed.common.item.Materials;

/** The sound of putting on armour, LivingEntity.onEquipItem of 26.4. */
public final class ArmorSounds {

    private ArmorSounds() {}

    public static void play(EntityLivingBase entity, ItemStack old, ItemStack stack) {
        // The first tick only finds out what the entity was loaded with.
        if (entity.ticksExisted <= 1 || stack == null
            || GameModes.isSpectator(entity)
            || old != null && old.getItem() == stack.getItem() && ItemStack.areItemStackTagsEqual(old, stack)) return;
        String sound = stack.getItem() instanceof IWearable wearable ? wearable.getEquipSound()
            : stack.getItem() instanceof ItemArmor armor ? "retromcrenewed:item.armor.equip_" + getName(armor) : null;
        if (sound != null) entity.worldObj.playSoundAtEntity(entity, sound, 1.0F, 1.0F);
    }

    private static String getName(ItemArmor armor) {
        ArmorMaterial material = armor.getArmorMaterial();
        if (material == Materials.COPPER_ARMOR) return "copper";
        if (material == Materials.NETHERITE_ARMOR) return "netherite";
        return switch (material) {
            case CLOTH -> "leather";
            case CHAIN -> "chain";
            case IRON -> "iron";
            case GOLD -> "gold";
            case DIAMOND -> "diamond";
            default -> armor.getUnlocalizedName()
                .contains("turtle") ? "turtle" : "generic";
        };
    }
}
