package com.marrybye.retromcrenewed.modules.chests;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChest;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipe;

/** The template of a tier, a chest of the tier below and one piece of the material. */
final class ChestUpgrade implements SmithingRecipe {

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() == ChestsModule.template;
    }

    /** The tier that a chest can become, or null. */
    private static ChestTier getNext(ItemStack stack) {
        if (OreNames.is(stack, "chestWood") || stack.getItem() == Item.getItemFromBlock(Blocks.chest))
            return ChestTier.COPPER;
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block instanceof BlockCopperChest) return ChestTier.GOLD;
        if (block != ChestsModule.chest) return null;
        ChestTier tier = ChestTier.get(stack.getItemDamage());
        return tier == ChestTier.NETHERITE ? null : ChestTier.get(tier.ordinal() + 1);
    }

    @Override
    public boolean isBase(ItemStack stack) {
        return getNext(stack) != null;
    }

    @Override
    public boolean isAddition(ItemStack stack) {
        for (ChestTier tier : ChestTier.values()) if (OreNames.is(stack, tier.material)) return true;
        return false;
    }

    /** Keeps its name. */
    @Override
    public ItemStack craft(ItemStack template, ItemStack base, ItemStack addition) {
        ChestTier tier = ChestTier.get(template.getItemDamage());
        if (getNext(base) != tier || !OreNames.is(addition, tier.material)) return null;
        ItemStack result = ChestsModule.getChest(tier);
        if (base.hasTagCompound()) result.setTagCompound(
            (NBTTagCompound) base.getTagCompound()
                .copy());
        return result;
    }
}
