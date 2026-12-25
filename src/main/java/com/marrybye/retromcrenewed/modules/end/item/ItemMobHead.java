package com.marrybye.retromcrenewed.modules.end.item;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.end.block.BlockMobHead;

/** Heads can be worn. */
public class ItemMobHead extends ItemBlock {

    private static final int HELMET_TYPE = 0;

    public ItemMobHead(Block block) {
        super(block);
    }

    @Override
    public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
        return armorType == HELMET_TYPE;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return ((BlockMobHead) this.field_150939_a).piglin ? EnumRarity.uncommon : EnumRarity.epic;
    }
}
