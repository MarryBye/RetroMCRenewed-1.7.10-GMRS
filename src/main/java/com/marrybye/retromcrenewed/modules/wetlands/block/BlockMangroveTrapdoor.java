package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

public class BlockMangroveTrapdoor extends BlockTrapDoor {

    public BlockMangroveTrapdoor() {
        super(Material.wood);
        setBlockName("mangrove_trapdoor");
        setBlockTextureName("retromcrenewed:mangrove_trapdoor");
        setCreativeTab(CreativeTabs.tabRedstone);
        setHardness(3.0F);
        setStepSound(soundTypeWood);
    }
}
