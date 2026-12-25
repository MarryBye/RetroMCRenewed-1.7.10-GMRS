package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Fire on soul sand and soul soil: it burns forever, does not spread and hurts more. */
public class BlockSoulFire extends BlockFire {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockSoulFire() {
        this.setHardness(0);
        this.setLightLevel(10 / 15F);
        this.setStepSound(soundTypeWood);
        this.disableStats();
        this.setTickRandomly(false);
        this.setBlockName(RetroMCRenewed.MODID + ".soul_fire");
    }

    public static boolean canBurnOn(Block block) {
        return block == Blocks.soul_sand || block == NetherBlocks.soulSoil;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return canBurnOn(world.getBlock(x, y - 1, z));
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.canPlaceBlockAt(world, x, y, z)) world.setBlockToAir(x, y, z);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {}

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {}

    @Override
    public boolean isBurning(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase) entity.attackEntityFrom(DamageSource.inFire, 2);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[] { register.registerIcon(RetroMCRenewed.MODID + ":soul_fire_0"),
            register.registerIcon(RetroMCRenewed.MODID + ":soul_fire_1") };
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getFireIcon(int layer) {
        return this.icons[layer];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[0];
    }
}
