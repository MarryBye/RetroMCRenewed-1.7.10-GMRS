package com.marrybye.retromcrenewed.common.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** Item of a block with named variants. */
public class ItemBlockVariants extends ItemBlock {

    public ItemBlockVariants(Block block) {
        super(block);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "tile." + RetroMCRenewed.MODID
            + "."
            + ((IVariantNames) this.field_150939_a).getVariantName(stack.getItemDamage());
    }
}
