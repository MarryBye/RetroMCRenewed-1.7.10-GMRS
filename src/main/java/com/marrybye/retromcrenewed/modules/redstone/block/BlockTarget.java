package com.marrybye.retromcrenewed.modules.redstone.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.IProjectileTarget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** TargetBlock of 26.4. The metadata is the strength of its signal. */
public class BlockTarget extends Block implements IProjectileTarget {

    private static final int ARROW_TICKS = 20;
    private static final int OTHER_TICKS = 8;

    @SideOnly(Side.CLIENT)
    private IIcon top;

    public BlockTarget() {
        super(Material.grass);
        this.setHardness(0.5F);
        this.setHarvestLevel("hoe", 0);
        this.setStepSound(soundTypeGrass);
        this.setBlockName("retromcrenewed.target");
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public void onProjectileHit(World world, int x, int y, int z, Entity projectile, Vec3 hit, int side) {
        // It is powered as long as a tick is scheduled.
        if (world.getBlockMetadata(x, y, z) != 0) return;
        world.setBlockMetadataWithNotify(x, y, z, getStrength(hit.xCoord, hit.yCoord, hit.zCoord, side), 3);
        world.scheduleBlockUpdate(x, y, z, this, projectile instanceof EntityArrow ? ARROW_TICKS : OTHER_TICKS);
    }

    /** 15 in the middle of the side, 1 at its edge. */
    static int getStrength(double x, double y, double z, int side) {
        double fromX = getDistance(x);
        double fromY = getDistance(y);
        double fromZ = getDistance(z);
        double distance = side < 2 ? Math.max(fromX, fromZ)
            : side < 4 ? Math.max(fromX, fromY) : Math.max(fromY, fromZ);
        return Math.max(1, (int) Math.ceil(15.0D * Math.max(0.0D, Math.min(1.0D, (0.5D - distance) / 0.5D))));
    }

    private static double getDistance(double coordinate) {
        return Math.abs(coordinate - Math.floor(coordinate) - 0.5D);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.getBlockMetadata(x, y, z) != 0) world.setBlockMetadataWithNotify(x, y, z, 0, 3);
    }

    /** One that a piston has moved has no tick to turn it off. */
    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote && world.getBlockMetadata(x, y, z) != 0) world.setBlockMetadataWithNotify(x, y, z, 0, 2);
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    /** It is a source and conducts the signals of others like any full block. */
    @Override
    public int isProvidingWeakPower(IBlockAccess access, int x, int y, int z, int side) {
        int own = access.getBlockMetadata(x, y, z);
        return own < 15 && access instanceof World world
            ? MathHelper.clamp_int(world.getBlockPowerInput(x, y, z), own, 15)
            : own;
    }

    @Override
    public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:target_side");
        this.top = register.registerIcon("retromcrenewed:target_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side < 2 ? this.top : this.blockIcon;
    }
}
