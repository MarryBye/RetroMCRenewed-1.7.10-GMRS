package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.pale.world.PaleMossPatch;

/** Everything that grows on the green moss grows on it, too. */
public class BlockPaleMoss extends Block implements IGrowable {

    public BlockPaleMoss() {
        super(Material.grass);
        this.setHardness(0.1F);
        this.setStepSound(new ModernSound("moss"));
        this.setHarvestLevel("hoe", 0);
        ModernBlocks.setup(this, "pale_moss_block", CreativeTabs.tabBlock);
    }

    @Override
    public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction,
        IPlantable plantable) {
        return ModernItems.getBlock("moss_block")
            .canSustainPlant(world, x, y, z, direction, plantable);
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        return world.isAirBlock(x, y + 1, z);
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        PaleMossPatch.spread(world, random, x, y + 1, z);
    }
}
