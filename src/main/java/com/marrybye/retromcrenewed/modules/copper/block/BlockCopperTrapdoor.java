package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.Random;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernTrapdoor;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

public class BlockCopperTrapdoor extends BlockModernTrapdoor {

    public static final String KIND = "copper_trapdoor";

    public BlockCopperTrapdoor(int state) {
        super(CopperFamily.getName(KIND, state), CopperMaterial.TRAPDOOR, new ModernSound("copper"));
        this.setResistance(10);
        this.setTickRandomly(state < CopperFamily.OXIDIZED);
        this.setHarvestLevel("pickaxe", 1);
        this.setBlockTextureName("retromcrenewed:" + CopperFamily.getTexture(KIND, state));
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }
}
