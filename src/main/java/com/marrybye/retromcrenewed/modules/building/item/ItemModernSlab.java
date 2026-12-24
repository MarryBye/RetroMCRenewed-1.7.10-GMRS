package com.marrybye.retromcrenewed.modules.building.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;

import com.marrybye.retromcrenewed.modules.building.block.BlockModernSlab;

/** Item of {@link BlockModernSlab}. The registry looks for a constructor with these very types. */
public class ItemModernSlab extends ItemSlab {

    public ItemModernSlab(Block block, BlockModernSlab single, BlockModernSlab full, Boolean isDouble) {
        super(block, single, full, isDouble);
    }
}
