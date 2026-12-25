package com.marrybye.retromcrenewed.modules.end.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.end.tile.TileEntityMobHead;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The heads that 1.7.10 does not know. The metadata is 1 on the ground, or the side of the wall it is on. */
public class BlockMobHead extends BlockContainer {

    private static final int GROUND = 1;

    /** Whether it is a piglin and no dragon. */
    public final boolean piglin;

    public BlockMobHead(String name, boolean piglin) {
        super(Material.circuits);
        this.piglin = piglin;
        this.setBlockName("retromcrenewed." + name);
        this.setHardness(1);
        this.setStepSound(soundTypeStone);
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityMobHead();
    }

    public static boolean isOnGround(int meta) {
        return meta < 2;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return side != 0 && super.canPlaceBlockOnSide(world, x, y, z, side);
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return Math.max(side, GROUND);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityMobHead head)
            head.setRotation(MathHelper.floor_double(placer.rotationYaw * 16 / 360 + 0.5D) & 15);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float side = this.piglin ? 0.1875F : 0.25F;
        switch (world.getBlockMetadata(x, y, z)) {
            case 2 -> this.setBlockBounds(side, 0.25F, 0.5F, 1 - side, 0.75F, 1);
            case 3 -> this.setBlockBounds(side, 0.25F, 0, 1 - side, 0.75F, 0.5F);
            case 4 -> this.setBlockBounds(0.5F, 0.25F, side, 1, 0.75F, 1 - side);
            case 5 -> this.setBlockBounds(0, 0.25F, side, 0.5F, 0.75F, 1 - side);
            default -> this.setBlockBounds(side, 0, side, 1 - side, 0.5F, 1 - side);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** Only for the particles. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return Blocks.soul_sand.getIcon(side, 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {}
}
