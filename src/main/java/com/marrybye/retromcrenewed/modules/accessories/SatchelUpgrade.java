package com.marrybye.retromcrenewed.modules.accessories;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemSatchel;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipe;

/** The template of a tier, a satchel of the tier below and one piece of the material. */
final class SatchelUpgrade implements SmithingRecipe {

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() == AccessoryItems.satchelTemplate;
    }

    @Override
    public boolean isBase(ItemStack stack) {
        return AccessoryItems.isSatchel(stack) && ChestTier.getNext(ItemSatchel.getTier(stack)) != null;
    }

    @Override
    public boolean isAddition(ItemStack stack) {
        for (ChestTier tier : ChestTier.values()) if (OreNames.is(stack, tier.material)) return true;
        return false;
    }

    /** Keeps its name and what is in it. */
    @Override
    public ItemStack craft(ItemStack template, ItemStack base, ItemStack addition) {
        ChestTier tier = ChestTier.get(template.getItemDamage());
        if (ChestTier.getNext(ItemSatchel.getTier(base)) != tier || !OreNames.is(addition, tier.material)) return null;
        ItemStack result = new ItemStack(AccessoryItems.satchel, 1, ChestTier.toNumber(tier));
        if (base.hasTagCompound()) result.setTagCompound(
            (NBTTagCompound) base.getTagCompound()
                .copy());
        return result;
    }
}
