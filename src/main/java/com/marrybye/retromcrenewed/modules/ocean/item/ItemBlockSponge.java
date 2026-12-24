package com.marrybye.retromcrenewed.modules.ocean.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.item.ItemBlockMetadata;

/** Sponge item block with separate names for dry and wet metadata variants. */
public class ItemBlockSponge extends ItemBlockMetadata {

    public ItemBlockSponge(Block block) {
        super(block);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return stack.getItemDamage() == 1 ? "tile.sponge.wet" : "tile.sponge";
    }
}
