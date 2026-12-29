package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.CenterSupport;
import com.marrybye.retromcrenewed.common.block.IWaterloggable;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CandleBlock of 26.4. The metadata holds the number of candles less one, and 4 while they burn. */
public class BlockCandle extends BlockCandleBase implements IVariantNames, IWaterloggable {

    /** Without a dye and in sixteen colours. */
    public static final int COLORS = 17;
    public static final int MAX = 4;
    private static final int LIT = 4;
    private static final String[] MODELS = { "_one_candle", "_two_candles", "_three_candles", "_four_candles" };
    private static final int[][][] WICKS = { { { 8, 8, 8 } }, { { 6, 7, 8 }, { 10, 8, 7 } },
        { { 8, 5, 10 }, { 6, 7, 8 }, { 9, 8, 7 } }, { { 7, 5, 9 }, { 10, 7, 9 }, { 6, 7, 6 }, { 9, 8, 6 } } };
    /** Corners of the shapes, of which all start on the ground and are six pixels high. */
    private static final int[][] SHAPES = { { 7, 7, 9, 9 }, { 5, 6, 11, 9 }, { 5, 6, 10, 11 }, { 5, 5, 11, 10 } };

    public BlockCandle() {
        super("candle", "candle", LIT);
        this.setHardness(0.1F);
        this.setStepSound(new ModernSound("candle"));
        ModernBlocks.setup(this, "candle", CreativeTabs.tabDecorations);
    }

    public static int getCount(int meta) {
        return (meta & 3) + 1;
    }

    @Override
    public String getVariantName(int damage) {
        return getCandleName(damage);
    }

    @Override
    protected int[][] getWicks(int meta) {
        return WICKS[meta & 3];
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return getCandleName(world == null ? 0 : getColor(world, x, y, z)) + MODELS[meta & 3]
            + (this.isLit(meta) ? "_lit" : "");
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int[] shape = SHAPES[world.getBlockMetadata(x, y, z) & 3];
        this.setBlockBounds(shape[0] / 16F, 0, shape[1] / 16F, shape[2] / 16F, 6 / 16F, shape[3] / 16F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return AxisAlignedBB
            .getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this) return 0;
        int meta = world.getBlockMetadata(x, y, z);
        return this.isLit(meta) ? LIGHT_PER_CANDLE * getCount(meta) : 0;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return CenterSupport.canStandAt(world, x, y, z);
    }

    @Override
    protected boolean canBeLit(World world, int x, int y, int z) {
        return super.canBeLit(world, x, y, z) && !FluidlogManager.isWaterlogged(world, x, y, z);
    }

    @Override
    public void onWaterChanged(World world, int x, int y, int z) {
        if (this.isLit(world.getBlockMetadata(x, y, z)) && FluidlogManager.isWaterlogged(world, x, y, z))
            this.extinguish(world, x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.getHeldItem() == null && player.capabilities.allowEdit
            && this.isLit(world.getBlockMetadata(x, y, z))) {
            this.extinguish(world, x, y, z);
            return true;
        }
        return this.light(world, x, y, z, player);
    }

    /** Whether another candle of this colour still finds a place there. */
    public boolean canAdd(World world, int x, int y, int z, int color) {
        return world.getBlock(x, y, z) == this && getCount(world.getBlockMetadata(x, y, z)) < MAX
            && getColor(world, x, y, z) == color;
    }

    public void add(World world, int x, int y, int z) {
        change(world, x, y, z, world.getBlockMetadata(x, y, z) + 1);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this, getCount(meta), getBrokenColor(world, x, y, z)));
        return drops;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return getColor(world, x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int color = 0; color < COLORS; color++) list.add(new ItemStack(item, 1, color));
    }
}
