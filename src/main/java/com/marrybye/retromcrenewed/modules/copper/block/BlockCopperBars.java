package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.Random;

import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

public class BlockCopperBars extends BlockPane {

    private static final String KIND = "copper_bars";

    public BlockCopperBars(int state) {
        super(texture(state), texture(state), Material.iron, true);
        this.setHardness(5);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(new ModernSound("copper"));
        this.setTickRandomly(state < CopperFamily.OXIDIZED);
        ModernBlocks.setup(this, CopperFamily.getName(KIND, state), CreativeTabs.tabDecorations);
        this.setBlockTextureName(texture(state));
    }

    private static String texture(int state) {
        return "retromcrenewed:" + CopperFamily.getTexture(KIND, state);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }
}
