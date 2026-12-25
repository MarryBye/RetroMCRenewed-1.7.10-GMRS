package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.block.IProjectileTarget;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** AbstractCandleBlock of 26.4. The colour is in the tile entity. */
public abstract class BlockCandleBase extends BlockPlacedModel implements IProjectileTarget {

    static final int LIGHT_PER_CANDLE = 3;

    private final int litBit;

    protected BlockCandleBase(String particle, String itemTexture, int litBit) {
        super(Material.circuits, particle, itemTexture);
        this.litBit = litBit;
    }

    /** Name in 26.4 of the candle with this colour. */
    public static String getCandleName(int color) {
        return color == 0 ? "candle" : DyeColors.getName(color - 1) + "_candle";
    }

    public static int getColor(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityCandle candle ? candle.getColor() : 0;
    }

    static int getBrokenColor(World world, int x, int y, int z) {
        return BrokenTiles.find(world, x, y, z) instanceof TileEntityCandle candle ? candle.getColor() : 0;
    }

    public static void setColor(World world, int x, int y, int z, int color) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityCandle candle) candle.setColor(color);
    }

    /** Where the wicks are, in pixels. */
    protected abstract int[][] getWicks(int meta);

    protected final boolean isLit(int meta) {
        return (meta & this.litBit) != 0;
    }

    protected boolean canBeLit(World world, int x, int y, int z) {
        return !this.isLit(world.getBlockMetadata(x, y, z));
    }

    /** Setting the block again would take away the tile entity, and the metadata alone does not change the light. */
    protected static void change(World world, int x, int y, int z, int meta) {
        world.setBlockMetadataWithNotify(x, y, z, meta, 3);
        world.func_147451_t(x, y, z);
    }

    protected final void setLit(World world, int x, int y, int z, boolean lit) {
        int meta = world.getBlockMetadata(x, y, z);
        change(world, x, y, z, lit ? meta | this.litBit : meta & ~this.litBit);
    }

    protected final void extinguish(World world, int x, int y, int z) {
        for (int[] wick : this.getWicks(world.getBlockMetadata(x, y, z)))
            world.spawnParticle("smoke", x + wick[0] / 16.0D, y + wick[1] / 16.0D, z + wick[2] / 16.0D, 0, 0.1D, 0);
        if (world.isRemote) return;
        this.setLit(world, x, y, z, false);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.candle.extinguish", 1, 1);
    }

    /** What flint and steel and fire charges do. */
    protected final boolean light(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.flint_and_steel && held.getItem() != Items.fire_charge
            || !this.canBeLit(world, x, y, z)) return false;
        if (world.isRemote) return true;
        this.setLit(world, x, y, z, true);
        boolean flint = held.getItem() == Items.flint_and_steel;
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            flint ? "fire.ignite" : "mob.ghast.fireball",
            1,
            world.rand.nextFloat() * 0.4F + 0.8F);
        if (flint) held.damageItem(1, player);
        else if (!player.capabilities.isCreativeMode) held.stackSize--;
        return true;
    }

    @Override
    public void onProjectileHit(World world, int x, int y, int z, Entity projectile, Vec3 hit, int side) {
        if (projectile.isBurning() && this.canBeLit(world, x, y, z)) this.setLit(world, x, y, z, true);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if (!this.isLit(meta)) return;
        for (int[] wick : this.getWicks(meta)) {
            double wickX = x + wick[0] / 16.0D;
            double wickY = y + wick[1] / 16.0D;
            double wickZ = z + wick[2] / 16.0D;
            float chance = random.nextFloat();
            if (chance < 0.3F) world.spawnParticle("smoke", wickX, wickY, wickZ, 0, 0, 0);
            if (chance < 0.17F) world.playSound(
                wickX + 0.5D,
                wickY + 0.5D,
                wickZ + 0.5D,
                "retromcrenewed:block.candle.ambient",
                1 + random.nextFloat(),
                random.nextFloat() * 0.7F + 0.3F,
                false);
            NatureModule.get()
                .showSmallFlame(world, wickX, wickY, wickZ);
        }
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityCandle();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote && !this.canBlockStay(world, x, y, z)) world.func_147480_a(x, y, z, true);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }
}
