package com.marrybye.retromcrenewed.modules.copper.client;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import com.marrybye.retromcrenewed.common.client.render.ChestSkinRenderer;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChest;

/** The chests of 1.7.10 in copper. */
final class CopperChestRenderer extends ChestSkinRenderer {

    private static final Skin[] AGES = { new Skin("copper"), new Skin("copper_exposed"), new Skin("copper_weathered"),
        new Skin("copper_oxidized") };

    private static Skin getSkin(Block block) {
        return AGES[block instanceof BlockCopperChest chest ? chest.getAge() : 0];
    }

    @Override
    protected Skin getSkin(TileEntityChest chest) {
        return getSkin(chest.getBlockType());
    }

    @Override
    protected Skin getSkin(ItemStack stack) {
        return getSkin(Block.getBlockFromItem(stack.getItem()));
    }
}
