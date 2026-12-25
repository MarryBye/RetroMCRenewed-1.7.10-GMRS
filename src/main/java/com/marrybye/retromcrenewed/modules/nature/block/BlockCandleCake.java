package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CandleCakeBlock of 26.4: a cake with one candle, which burns if the metadata is 1. */
public class BlockCandleCake extends BlockCandleBase {

    private static final int[][] WICKS = { { 8, 16, 8 } };
    /** Pixels of the cake and of the candle: side, bottom and top. */
    private static final int[][] SHAPES = { { 1, 0, 8 }, { 7, 8, 14 } };
    private static final int FOOD = 2;
    private static final float SATURATION = 0.1F;
    private static final int FULL_CAKE_SIGNAL = 14;

    public BlockCandleCake() {
        super("cake_side", null, 1);
        this.setHardness(0.5F);
        this.setStepSound(soundTypeCloth);
        this.disableStats();
        this.setPixelBounds(14, 0, 14);
        ModernBlocks.setup(this, "candle_cake", null);
    }

    /** {@code CakeBlock.useItemOn}: a player puts the candle in the hand on a whole cake. */
    public static boolean addCandle(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Item.getItemFromBlock(NatureBlocks.candle)
            || world.getBlock(x, y, z) != Blocks.cake
            || world.getBlockMetadata(x, y, z) != 0) return false;
        if (world.isRemote) return true;
        world.setBlock(x, y, z, NatureBlocks.candleCake, 0, 3);
        setColor(world, x, y, z, held.getItemDamage());
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.cake.add_candle", 1, 1);
        if (!player.capabilities.isCreativeMode) held.stackSize--;
        return true;
    }

    @Override
    protected int[][] getWicks(int meta) {
        return WICKS;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return getCandleName(world == null ? 0 : getColor(world, x, y, z)) + (this.isLit(meta) ? "_cake_lit" : "_cake");
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y, z) == this && this.isLit(world.getBlockMetadata(x, y, z)) ? LIGHT_PER_CANDLE : 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
        for (int[] shape : SHAPES) {
            double side = shape[0] / 16.0D;
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                x + side,
                y + shape[1] / 16.0D,
                z + side,
                x + 1 - side,
                y + shape[2] / 16.0D,
                z + 1 - side);
            if (mask.intersectsWith(box)) list.add(box);
        }
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return world.getBlock(x, y - 1, z)
            .getMaterial()
            .isSolid();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (this.light(world, x, y, z, player)) return true;
        ItemStack held = player.getHeldItem();
        // In 26.4 these two never eat the cake.
        if (held != null && (held.getItem() == Items.flint_and_steel || held.getItem() == Items.fire_charge))
            return false;
        if (hitY > 0.5F && held == null && this.isLit(world.getBlockMetadata(x, y, z))) {
            this.extinguish(world, x, y, z);
            return true;
        }
        if (!player.canEat(false)) return false;
        if (world.isRemote) return true;
        player.getFoodStats()
            .addStats(FOOD, SATURATION);
        this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        world.setBlock(x, y, z, Blocks.cake, 1, 3);
        return true;
    }

    /** Only the candle is left of it. */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(NatureBlocks.candle, 1, getBrokenColor(world, x, y, z)));
        return drops;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return FULL_CAKE_SIGNAL;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Items.cake;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return 0;
    }
}
