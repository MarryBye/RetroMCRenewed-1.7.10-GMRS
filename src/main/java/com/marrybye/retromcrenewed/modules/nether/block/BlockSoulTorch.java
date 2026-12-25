package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.BlockTorch;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSoulTorch extends BlockTorch {

    public BlockSoulTorch() {
        this.setHardness(0);
        this.setLightLevel(10 / 15F);
        this.setStepSound(soundTypeWood);
        this.setBlockName(RetroMCRenewed.MODID + ".soul_torch");
        this.setBlockTextureName(RetroMCRenewed.MODID + ":soul_torch");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z) & 7;
        double atX = x + 0.5D + (meta == 1 ? -0.27D : meta == 2 ? 0.27D : 0);
        double atY = y + (meta >= 1 && meta <= 4 ? 0.92D : 0.7D);
        double atZ = z + 0.5D + (meta == 3 ? -0.27D : meta == 4 ? 0.27D : 0);
        world.spawnParticle("smoke", atX, atY, atZ, 0, 0, 0);
        NetherModule.get()
            .showSoulFlame(world, atX, atY, atZ);
    }
}
