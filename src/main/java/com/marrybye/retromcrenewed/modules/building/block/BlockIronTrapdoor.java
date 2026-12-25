package com.marrybye.retromcrenewed.modules.building.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Trapdoor that only redstone moves: {@code BlockTrapDoor} refuses hands when the material is iron. */
public class BlockIronTrapdoor extends BlockModernTrapdoor {

    public BlockIronTrapdoor() {
        super("iron_trapdoor", Material.iron, Block.soundTypeMetal);
        this.setHardness(5.0F);
        this.setResistance(8.3F);
    }
}
