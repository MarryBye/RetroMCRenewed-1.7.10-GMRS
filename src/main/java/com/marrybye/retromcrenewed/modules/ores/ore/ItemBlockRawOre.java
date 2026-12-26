package com.marrybye.retromcrenewed.modules.ores.ore;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemBlockRawOre extends ItemBlock {

    public ItemBlockRawOre(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int meta) {
        return meta;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return ((BlockRawOre) field_150939_a).getName(stack.getItemDamage());
    }
}
