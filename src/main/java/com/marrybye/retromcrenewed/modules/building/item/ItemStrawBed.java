package com.marrybye.retromcrenewed.modules.building.item;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IBedItem;

public class ItemStrawBed extends ItemBed implements IBedItem {

    private final Block bed;

    public ItemStrawBed(Block bed) {
        this.bed = bed;
        this.setMaxStackSize(16);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".straw_bed");
        // The renderer draws the block instead.
        this.setTextureName("bed");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public Block getBed() {
        return this.bed;
    }

    @Override
    public void onPlaced(ItemStack stack, World world, int x, int y, int z) {}
}
