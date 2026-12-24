package com.marrybye.retromcrenewed.modules.wetlands.block;

import java.util.Random;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.registry.ModTabs;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockMangroveDoor extends BlockDoor {

    public BlockMangroveDoor() {
        super(Material.wood);
        setBlockName("mangrove_door");
        setBlockTextureName("retromcrenewed:mangrove_door");
        setCreativeTab(ModTabs.NATURE);
        setHardness(3.0F);
        setStepSound(soundTypeWood);
        disableStats();
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return (meta & 8) != 0 ? null : WetlandItems.mangroveDoor;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(WetlandItems.mangroveDoor, 1, 0);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return WetlandItems.mangroveDoor;
    }
}
