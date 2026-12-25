package com.marrybye.retromcrenewed.modules.copper.block;

import net.minecraft.tileentity.TileEntityChest;

import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

public class TileEntityCopperChest extends TileEntityChest {

    private static final int WEATHERED = 2;

    @Override
    public int func_145980_j() {
        return BlockCopperChest.TYPE;
    }

    /** Old hinges sound worse: CopperChestBlock.getHingeSound. */
    public String getSound(boolean open) {
        int age = this.getBlockType() instanceof BlockCopperChest chest ? chest.getAge() : 0;
        String kind = age == CopperFamily.OXIDIZED ? "_oxidized" : age == WEATHERED ? "_weathered" : "";
        return "retromcrenewed:block.copper_chest" + kind + (open ? ".open" : ".close");
    }
}
