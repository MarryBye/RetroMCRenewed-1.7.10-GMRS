package com.marrybye.retromcrenewed.modules.wetlands.block;

import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;

import com.marrybye.retromcrenewed.common.registry.ModTabs;

public class BlockMangroveTrapdoor extends BlockTrapDoor {

    public BlockMangroveTrapdoor() {
        super(Material.wood);
        setBlockName("mangrove_trapdoor");
        setBlockTextureName("retromcrenewed:mangrove_trapdoor");
        setCreativeTab(ModTabs.NATURE);
        setHardness(3.0F);
        setStepSound(soundTypeWood);
    }
}
