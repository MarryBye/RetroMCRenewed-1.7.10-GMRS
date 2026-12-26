package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The red, orange and yellow leaves of poplars, which 26.4 has as three blocks. */
public class BlockPoplarLeaves extends BlockModernLeaves implements IVariantNames {

    public static final int RED = 0;
    public static final int ORANGE = 1;
    public static final int YELLOW = 2;
    public static final String[] NAMES = { "red_poplar_leaves", "orange_poplar_leaves", "yellow_poplar_leaves" };

    /** AmbientLeavesBlockSoundPlayer. */
    private static final int SOUND_CHANCE = 300;
    private static final int LEAVES_FOR_SOUND = 3;
    private static final int[][] SIDES = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };

    public BlockPoplarLeaves() {
        super("poplar_leaves", NAMES);
    }

    /** @return one of the three colours */
    public static int getColor(int meta) {
        return Math.min(meta & KIND, YELLOW);
    }

    @Override
    public String getVariantName(int meta) {
        return NAMES[getColor(meta)];
    }

    @Override
    protected Block getSapling() {
        return NatureBlocks.poplarSapling;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this, 1, getColor(meta));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int color = RED; color <= YELLOW; color++) list.add(new ItemStack(item, 1, color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        super.randomDisplayTick(world, x, y, z, random);
        if (random.nextInt(SOUND_CHANCE) != 0) return;
        int color = getColor(world.getBlockMetadata(x, y, z));
        boolean wood = false;
        int leaves = 0;
        for (int[] side : SIDES) {
            Block block = world.getBlock(x + side[0], y, z + side[1]);
            if (block == this && getColor(world.getBlockMetadata(x + side[0], y, z + side[1])) == color) leaves++;
            else if (block.isWood(world, x + side[0], y, z + side[1])) wood = true;
        }
        if (wood && leaves == LEAVES_FOR_SOUND)
            world.playSound(x, y, z, RetroMCRenewed.MODID + ":block.poplar_leaves.ambient", 1, 1, false);
    }
}
