package com.marrybye.retromcrenewed.modules.building.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IBedItem;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernBed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Beds of every color but red. The damage is the color. */
public class ItemModernBed extends ItemBed implements IBedItem {

    private final BlockModernBed bed;

    public ItemModernBed(BlockModernBed bed) {
        this.bed = bed;
        this.setMaxStackSize(1);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".white_bed");
        // The renderer draws the block instead.
        this.setTextureName("bed");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + BlockModernBed.getName(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < ModernBlocks.COLORS.length; color++)
            if (color != ModernBlocks.RED) list.add(new ItemStack(item, 1, color));
    }

    @Override
    public Block getBed() {
        return this.bed;
    }

    @Override
    public void onPlaced(ItemStack stack, World world, int x, int y, int z) {
        BlockModernBed.paint(world, x, y, z, stack.getItemDamage());
    }
}
