package com.marrybye.retromcrenewed.modules.end.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockRod;
import com.marrybye.retromcrenewed.modules.end.EndModule;

/** EndRodBlock of 26.4. The metadata is the side to which it points. */
public class BlockEndRod extends BlockRod {

    public BlockEndRod() {
        super(Material.circuits, "end_rod");
        this.setLightLevel(14F / 15);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, "end_rod", CreativeTabs.tabDecorations);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return "end_rod";
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        ForgeDirection face = ForgeDirection.getOrientation(side);
        int behindX = x - face.offsetX;
        int behindY = y - face.offsetY;
        int behindZ = z - face.offsetZ;
        boolean continues = world.getBlock(behindX, behindY, behindZ) == this
            && world.getBlockMetadata(behindX, behindY, behindZ) == side;
        return continues ? face.getOpposite()
            .ordinal() : side;
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        ForgeDirection side = getFacing(world.getBlockMetadata(x, y, z));
        double startX = x + 0.55D - random.nextFloat() * 0.1F;
        double startY = y + 0.55D - random.nextFloat() * 0.1F;
        double startZ = z + 0.55D - random.nextFloat() * 0.1F;
        double way = 0.4F - (random.nextFloat() + random.nextFloat()) * 0.4F;
        if (random.nextInt(5) != 0) return;
        EndModule.get()
            .showEndRod(
                world,
                startX + side.offsetX * way,
                startY + side.offsetY * way,
                startZ + side.offsetZ * way,
                random.nextGaussian() * 0.005D,
                random.nextGaussian() * 0.005D,
                random.nextGaussian() * 0.005D);
    }
}
