package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterHelper;

/** The block of amethyst. */
public class BlockAmethyst extends Block {

    public BlockAmethyst(String name) {
        super(Material.rock);
        this.setHardness(1.5F);
        this.setResistance(2.5F);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(new ModernSound("amethyst_block"));
        ModernBlocks.setup(this, name, CreativeTabs.tabBlock);
    }

    /** The game calls it for arrows that hit the block. */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        chime(world, x, y, z, entity);
    }

    /** AmethystSoundUtils. */
    static void chime(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityArrow)) return;
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            RetroMCRenewed.MODID + ":block.amethyst_block.chime",
            1,
            0.5F + world.rand.nextFloat() * 1.2F);
    }

    /** Lets the crystals grow, and is lost when it is broken. */
    public static class Budding extends BlockAmethyst {

        private static final int GROWTH_CHANCE = 5;

        public Budding() {
            super("budding_amethyst");
            this.setTickRandomly(true);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote || random.nextInt(GROWTH_CHANCE) != 0) return;
            int side = random.nextInt(6);
            ForgeDirection out = ForgeDirection.getOrientation(side);
            int growX = x + out.offsetX;
            int growY = y + out.offsetY;
            int growZ = z + out.offsetZ;
            Block next = getNext(world, growX, growY, growZ, side);
            if (next != null) world.setBlock(growX, growY, growZ, next, side, 3);
        }

        private static Block getNext(World world, int x, int y, int z, int side) {
            if (canGrowIn(world, x, y, z)) return NatureBlocks.amethystCrystals[0];
            Block block = world.getBlock(x, y, z);
            if (world.getBlockMetadata(x, y, z) != side) return null;
            for (int size = 0; size < NatureBlocks.amethystCrystals.length - 1; size++) {
                if (block == NatureBlocks.amethystCrystals[size]) return NatureBlocks.amethystCrystals[size + 1];
            }
            return null;
        }

        public static boolean canGrowIn(World world, int x, int y, int z) {
            return world.isAirBlock(x, y, z) || world.getBlock(x, y, z)
                .getMaterial() == Material.water && WaterHelper.isRealWater(world, x, y, z)
                && world.getBlock(x, y, z) != Blocks.flowing_water
                && world.getBlockMetadata(x, y, z) == 0;
        }

        @Override
        public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
            return new ArrayList<>();
        }

        @Override
        protected boolean canSilkHarvest() {
            return false;
        }

        @Override
        public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
            return false;
        }

        /** Pistons destroy it. */
        @Override
        public int getMobilityFlag() {
            return 1;
        }
    }
}
