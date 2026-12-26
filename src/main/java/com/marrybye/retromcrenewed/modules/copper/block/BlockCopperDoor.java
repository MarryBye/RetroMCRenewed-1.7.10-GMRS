package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.Random;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernDoor;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

public class BlockCopperDoor extends BlockModernDoor {

    private final int state;
    public static final String KIND = "copper_door";
    /** The bit of the metadata for the upper half. */
    public static final int UPPER = 8;

    public BlockCopperDoor(int state) {
        super(CopperFamily.getName(KIND, state), CopperMaterial.DOOR, new ModernSound("copper"));
        this.state = state;
        this.setResistance(10);
        this.setTickRandomly(state < CopperFamily.OXIDIZED);
        this.setBlockTextureName("retromcrenewed:" + CopperFamily.getTexture(KIND, state));
    }

    @Override
    public int damageDropped(int meta) {
        return this.state;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }
}
