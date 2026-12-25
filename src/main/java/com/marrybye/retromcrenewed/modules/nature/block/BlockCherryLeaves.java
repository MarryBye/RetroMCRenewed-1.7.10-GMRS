package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockCherryLeaves extends BlockLeaves {

    /** Leaves of 26.4 may be six blocks away from the wood, those of 1.7.10 only four. */
    private static final int MAX_DISTANCE = 6;
    private static final int SIZE = 2 * MAX_DISTANCE + 1;
    private static final int PERSISTENT = 4;
    private static final int CHECK = 8;
    private static final float[] STICKS = { 0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F };

    @SideOnly(Side.CLIENT)
    private IIcon fancy;
    @SideOnly(Side.CLIENT)
    private IIcon fast;

    public BlockCherryLeaves() {
        this.setHardness(0.2F);
        this.setStepSound(new ModernSound("cherry_leaves"));
        ModernBlocks.setup(this, "cherry_leaves", CreativeTabs.tabDecorations);
    }

    @Override
    public String[] func_150125_e() {
        return new String[] { "cherry" };
    }

    /** Leaves that somebody placed stay. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, PERSISTENT, 4);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & CHECK) == 0 || (meta & PERSISTENT) != 0) return;
        if (!world.checkChunksExist(
            x - MAX_DISTANCE - 1,
            y - MAX_DISTANCE - 1,
            z - MAX_DISTANCE - 1,
            x + MAX_DISTANCE + 1,
            y + MAX_DISTANCE + 1,
            z + MAX_DISTANCE + 1)) return;
        if (isNearWood(world, x, y, z)) world.setBlockMetadataWithNotify(x, y, z, meta & ~CHECK, 4);
        else {
            this.dropBlockAsItem(world, x, y, z, meta, 0);
            world.setBlockToAir(x, y, z);
        }
    }

    /** Goes from leaves to leaves until it finds wood. */
    private static boolean isNearWood(World world, int x, int y, int z) {
        boolean[] seen = new boolean[SIZE * SIZE * SIZE];
        Deque<int[]> open = new ArrayDeque<>();
        open.add(new int[] { 0, 0, 0, 0 });
        while (!open.isEmpty()) {
            int[] from = open.remove();
            for (int side = 0; side < 6; side++) {
                int dx = from[0] + (side == 4 ? -1 : side == 5 ? 1 : 0);
                int dy = from[1] + (side == 0 ? -1 : side == 1 ? 1 : 0);
                int dz = from[2] + (side == 2 ? -1 : side == 3 ? 1 : 0);
                Block block = world.getBlock(x + dx, y + dy, z + dz);
                if (block.canSustainLeaves(world, x + dx, y + dy, z + dz)) return true;
                if (from[3] + 1 >= MAX_DISTANCE || !block.isLeaves(world, x + dx, y + dy, z + dz)) continue;
                int index = ((dx + MAX_DISTANCE) * SIZE + dy + MAX_DISTANCE) * SIZE + dz + MAX_DISTANCE;
                if (seen[index]) continue;
                seen[index] = true;
                open.add(new int[] { dx, dy, dz, from[3] + 1 });
            }
        }
        return false;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(NatureBlocks.cherrySapling);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = super.getDrops(world, x, y, z, meta, fortune);
        if (world.rand.nextFloat() < STICKS[Math.min(fortune, STICKS.length - 1)])
            drops.add(new ItemStack(Items.stick, 1 + world.rand.nextInt(2)));
        return drops;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBlockColor() {
        return 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int meta) {
        return 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.field_150127_b == 0 ? this.fancy : this.fast;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.fancy = register.registerIcon("retromcrenewed:cherry_leaves");
        this.fast = register.registerIcon("retromcrenewed:cherry_leaves_opaque");
    }
}
