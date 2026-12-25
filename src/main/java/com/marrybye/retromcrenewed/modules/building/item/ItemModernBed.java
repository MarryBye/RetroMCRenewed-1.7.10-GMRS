package com.marrybye.retromcrenewed.modules.building.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBed;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IBedItem;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernBed;

/** Bed of a color other than red. */
public class ItemModernBed extends ItemBed implements IBedItem {

    private final BlockModernBed bed;

    public ItemModernBed(BlockModernBed bed) {
        this.bed = bed;
        this.setMaxStackSize(1);
        this.setUnlocalizedName(RetroMCRenewed.MODID + "." + bed.getName());
        // The renderer draws the block instead.
        this.setTextureName("bed");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public BlockModernBed getBed() {
        return this.bed;
    }
}
