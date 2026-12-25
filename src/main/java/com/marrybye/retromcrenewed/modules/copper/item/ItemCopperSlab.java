package com.marrybye.retromcrenewed.modules.copper.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;

import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperSlab;

/** The registry looks for a constructor with these very types. */
public class ItemCopperSlab extends ItemSlab {

    public ItemCopperSlab(Block block, BlockCopperSlab single, BlockCopperSlab full, Boolean isDouble) {
        super(block, single, full, isDouble);
    }
}
