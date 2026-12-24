package com.marrybye.retromcrenewed.modules.ocean.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;

import com.marrybye.retromcrenewed.common.registry.ModTabs;

/**
 * Kelp item: places a kelp plant. Raw kelp is not edible in Minecraft 26.4.
 */
public class ItemKelp extends ItemBlock {

    public ItemKelp(Block block) {
        super(block);
        setTextureName("retromcrenewed:kelp");
        setUnlocalizedName("retromcrenewed.kelp");
        setCreativeTab(ModTabs.NATURE);
    }
}
