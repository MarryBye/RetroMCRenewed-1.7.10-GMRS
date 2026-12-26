package com.marrybye.retromcrenewed.modules.chests;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChest;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.item.ItemShulkerBox;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipe;

/** The template of a tier, a chest or shulker box of the tier below and one piece of the material. */
final class ChestUpgrade implements SmithingRecipe {

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() == ChestsModule.template;
    }

    /** The tier that a chest can become, or null. */
    private static ChestTier getNext(ItemStack stack) {
        if (OreNames.is(stack, "chestWood") || stack.getItem() == Item.getItemFromBlock(Blocks.chest))
            return ChestTier.COPPER;
        if (BlockShulkerBox.isBox(stack)) return ChestTier.getNext(BlockShulkerBox.getTier(stack));
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block instanceof BlockCopperChest) return ChestTier.GOLD;
        if (block != ChestsModule.chest) return null;
        return ChestTier.getNext(ChestTier.get(stack.getItemDamage()));
    }

    /** How many slots a chest that is an item has, 0 if it is no chest. */
    static int getSlots(ItemStack stack) {
        if (BlockShulkerBox.isBox(stack)) return 0;
        if (stack.getItem() == Item.getItemFromBlock(ChestsModule.chest))
            return ChestTier.get(stack.getItemDamage()).slots;
        ChestTier next = getNext(stack);
        return next == null ? 0 : next == ChestTier.COPPER ? ChestTier.WOOD_SLOTS : ChestTier.COPPER.slots;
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
        if (BlockShulkerBox.isBox(base)) return ItemShulkerBox.change(base, BlockShulkerBox.getColor(base), tier);
        ItemStack result = tier.getChest();
        if (base.hasTagCompound()) result.setTagCompound(
            (NBTTagCompound) base.getTagCompound()
                .copy());
        return result;
    }
}
