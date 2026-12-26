package com.marrybye.retromcrenewed.modules.trees;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.block.IPlacedLook;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.ModernToolHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A log of any tree that somebody is chopping. The metadata is that of the log, with its axis. */
public class BlockChoppedLog extends Block implements ITileEntityProvider, IPlacedLook {

    private static final int AXIS = 12;
    private static final int AXIS_X = 4;
    private static final int AXIS_Z = 8;
    /** So long the trunk has its bark and its thickness above and below the notch. */
    private static final int LAST_WITH_BARK = 3;

    public static int renderId;

    public BlockChoppedLog() {
        super(Material.wood);
        this.setHardness(2.0F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("retromcrenewed.chopped_log");
        this.setHarvestLevel("axe", 0);
        this.setLightOpacity(0);
    }

    public static TileEntityChoppedLog getTile(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityChoppedLog tile ? tile : null;
    }

    private static int getChops(IBlockAccess world, int x, int y, int z) {
        TileEntityChoppedLog tile = getTile(world, x, y, z);
        return tile == null ? 1 : tile.getChops();
    }

    public static boolean hasBark(int chops) {
        return chops <= LAST_WITH_BARK;
    }

    /** Half of the thickness in the middle. */
    public static float getRadius(int chops) {
        return (8 - chops) / 16.0F;
    }

    /** The same at both ends. */
    public static float getEndRadius(int chops) {
        return hasBark(chops) ? 0.5F : getRadius(chops) + 0.125F;
    }

    /** A part of the log: from and to along its axis, and its radius. */
    public static float[] getBounds(int meta, float from, float to, float radius) {
        float low = 0.5F - radius;
        float high = 0.5F + radius;
        return switch (meta & AXIS) {
            case AXIS_X -> new float[] { from, low, low, to, high, high };
            case AXIS_Z -> new float[] { low, low, from, high, high, to };
            default -> new float[] { low, from, low, high, to, high };
        };
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float[] box = getBounds(world.getBlockMetadata(x, y, z), 0, 1, getEndRadius(getChops(world, x, y, z)));
        this.setBlockBounds(box[0], box[1], box[2], box[3], box[4], box[5]);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityChoppedLog();
    }

    private static Block getLog(IBlockAccess world, int x, int y, int z) {
        TileEntityChoppedLog tile = getTile(world, x, y, z);
        return tile == null ? Blocks.log : tile.getLog();
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        Block log = getLog(world, x, y, z);
        return log == this ? this.blockHardness : log.getBlockHardness(world, x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (BrokenTiles.find(world, x, y, z) instanceof TileEntityChoppedLog tile) drops.add(
            new ItemStack(
                tile.getLog(),
                1,
                tile.getLog()
                    .damageDropped(meta)));
        return drops;
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        Block log = getLog(world, x, y, z);
        return new ItemStack(log, 1, log.damageDropped(world.getBlockMetadata(x, y, z)));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(getLog(world, x, y, z));
    }

    @Override
    public boolean isWood(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean canSustainLeaves(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return renderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    /** The wood below the bark; logs of other mods show their rings on all sides. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        Block log = getLog(world, x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        ModernBlocks.Variant stripped = ModernToolHandler.getStripped(log, meta);
        if (stripped != null) return stripped.block.getIcon(side, stripped.meta);
        int end = switch (meta & AXIS) {
            case AXIS_X -> 5;
            case AXIS_Z -> 3;
            default -> 1;
        };
        return log.getIcon(end, meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return Blocks.log.getIcon(side, meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {}
}
