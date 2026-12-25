package com.marrybye.retromcrenewed.modules.building.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;

import com.marrybye.retromcrenewed.modules.building.block.BlockPlainSlab;

/** Item of {@link BlockPlainSlab}. The registry looks for a constructor with these very types. */
public class ItemPlainSlab extends ItemSlab {

    public ItemPlainSlab(Block block, BlockPlainSlab single, BlockPlainSlab full, Boolean isDouble) {
        super(block, single, full, isDouble);
    }
}
