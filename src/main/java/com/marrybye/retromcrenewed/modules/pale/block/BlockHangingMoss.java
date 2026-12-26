package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernPlant;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;

/** HangingMossBlock of 26.4. */
public class BlockHangingMoss extends BlockModernPlant implements IGrowable, IShearable {

    private static final int SOUND_CHANCE = 500;

    public BlockHangingMoss() {
        super("pale_hanging_moss", new ModernSound("moss_carpet"), 14, 16, 0);
    }

    private boolean isTip(IBlockAccess world, int x, int y, int z) {
        return world == null || world.getBlock(x, y - 1, z) != this;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return this.isTip(world, x, y, z) ? "pale_hanging_moss_tip" : "pale_hanging_moss";
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        this.setPixelBounds(14, this.isTip(world, x, y, z) ? 2 : 0, 16);
    }

    /** It hangs on what is above. */
    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return world.getBlock(x, y + 1, z) == this || BlockPaleCarpet.isSupport(world, x, y, z, ForgeDirection.UP);
    }

    @Override
    protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
        return true;
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (random.nextInt(SOUND_CHANCE) != 0) return;
        Block above = world.getBlock(x, y + 1, z);
        if (above == PaleBlocks.log || above == PaleBlocks.leaves) world.playSound(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            RetroMCRenewed.MODID + ":block.pale_hanging_moss.idle",
            1,
            1,
            false);
    }

    /** The place below the lowest part. */
    private int getEnd(World world, int x, int y, int z) {
        while (world.getBlock(x, y, z) == this) y--;
        return y;
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        int end = this.getEnd(world, x, y, z);
        return end >= 0 && world.isAirBlock(x, end, z);
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        world.setBlock(x, this.getEnd(world, x, y, z), z, this, 0, 3);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return new ArrayList<>();
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this));
        return drops;
    }

    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        return player.getHeldItem() != null && player.getHeldItem()
            .getItem() == Items.shears || super.canHarvestBlock(player, meta);
    }
}
