package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernPlant;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

/** Fungi, roots and sprouts of 26.4. */
public class BlockNetherPlant extends BlockModernPlant {

    public BlockNetherPlant(String name, String sound, double width, double height, double offset) {
        super(name, new ModernSound(sound), width, height, offset);
    }

    /** The tag supports_warped_fungus, which differs from the ones of the other plants only by mycelium. */
    @Override
    protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
        return ground == Blocks.grass || ground == Blocks.dirt
            || ground == Blocks.farmland
            || ground == NetherBlocks.soulSoil
            || BlockNylium.is(ground);
    }

    /** Grows into a huge fungus on its own nylium. */
    public static class Fungus extends BlockNetherPlant implements IGrowable {

        private static final float CHANCE = 0.4F;

        private final boolean crimson;

        public Fungus(String name, boolean crimson) {
            super(name, "fungus", 8, 9, 0);
            this.crimson = crimson;
        }

        @Override
        protected boolean canStayOn(World world, int x, int y, int z, Block ground) {
            return super.canStayOn(world, x, y, z, ground) || ground == Blocks.mycelium;
        }

        @Override
        public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
            return world.getBlock(x, y - 1, z)
                == (this.crimson ? NetherBlocks.crimsonNylium : NetherBlocks.warpedNylium);
        }

        @Override
        public boolean func_149852_a(World world, Random random, int x, int y, int z) {
            return random.nextFloat() < CHANCE;
        }

        @Override
        public void func_149853_b(World world, Random random, int x, int y, int z) {
            NetherBlocks.getHugeFungus(this.crimson, true)
                .generate(world, random, x, y, z);
        }
    }

    /** Only shears pick them up. */
    public static class Sprouts extends BlockNetherPlant implements IShearable {

        public Sprouts() {
            super("nether_sprouts", "nether_sprouts", 12, 3, 0.25D);
        }

        @Override
        public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
            return new ArrayList<>();
        }

        @Override
        public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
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
                .getItem() == Items.shears;
        }
    }
}
