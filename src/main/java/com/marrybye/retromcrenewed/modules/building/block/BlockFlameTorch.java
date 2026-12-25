package com.marrybye.retromcrenewed.modules.building.block;

import java.util.Random;

import net.minecraft.block.BlockTorch;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A torch with a flame of another colour. */
public abstract class BlockFlameTorch extends BlockTorch {

    protected BlockFlameTorch(String name, int light) {
        this.setHardness(0);
        this.setLightLevel(light / 15F);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, name, CreativeTabs.tabDecorations);
    }

    /** Only runs on the client. */
    protected abstract void showFlame(World world, double x, double y, double z);

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z) & 7;
        double atX = x + 0.5D + (meta == 1 ? -0.27D : meta == 2 ? 0.27D : 0);
        double atY = y + (meta >= 1 && meta <= 4 ? 0.92D : 0.7D);
        double atZ = z + 0.5D + (meta == 3 ? -0.27D : meta == 4 ? 0.27D : 0);
        world.spawnParticle("smoke", atX, atY, atZ, 0, 0, 0);
        this.showFlame(world, atX, atY, atZ);
    }
}
