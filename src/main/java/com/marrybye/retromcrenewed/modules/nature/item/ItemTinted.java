package com.marrybye.retromcrenewed.modules.nature.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Shows the colour of its block. */
public class ItemTinted extends ItemBlock {

    public ItemTinted(Block block) {
        super(block);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return this.field_150939_a.getRenderColor(stack.getItemDamage());
    }
}
