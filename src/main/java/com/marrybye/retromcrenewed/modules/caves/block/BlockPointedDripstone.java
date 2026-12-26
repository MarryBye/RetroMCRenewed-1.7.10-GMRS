package com.marrybye.retromcrenewed.modules.caves.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 26.4 {@code PointedDripstoneBlock}. Under a block with water it drips, grows and fills a cauldron; under lava it only
 * drips and fills one.
 */
public class BlockPointedDripstone extends BlockSpeleothem {

    private static final int SEARCH_LENGTH = 11;
    private static final float WATER_CHANCE = 0.17578125F;
    private static final float LAVA_CHANCE = 0.05859375F;
    private static final String[] NAMES = { "tip", "tip_merge", "frustum", "middle", "base" };

    private final boolean red;

    /** @param red the kind of the hot caves: it grows under lava and does not fill cauldrons */
    public BlockPointedDripstone(boolean red) {
        super(CaveMaterial.DRIPSTONE, name(red) + "_down_base", name(red));
        this.red = red;
        setHardness(1.5F);
        setResistance(5.0F);
        setHarvestLevel("pickaxe", 0);
        setStepSound(CaveSound.POINTED_DRIPSTONE);
    }

    private static String name(boolean red) {
        return red ? "pointed_red_dripstone" : "pointed_dripstone";
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return name(red) + "_" + (pointsUp(meta) ? "up_" : "down_") + NAMES[thickness(meta)];
    }

    @Override
    protected Block growsFrom() {
        return red ? CaveBlocks.redDripstoneBlock : CaveBlocks.dripstoneBlock;
    }

    @Override
    protected int maxGrowthLength() {
        return 7;
    }

    @Override
    protected boolean growsStalagmites() {
        return true;
    }

    @Override
    public String getLandingSound() {
        return "retromcrenewed:block.pointed_dripstone.land";
    }

    @Override
    protected boolean canGrow(World world, int x, int y, int z) {
        if (!super.canGrow(world, x, y, z)) return false;
        return red ? isLavaSource(world, x, y + 2, z) : isWaterSource(world, x, y + 2, z);
    }

    private static boolean isWaterSource(World world, int x, int y, int z) {
        return FluidlogManager.getEffectiveLiquidLevel(world, x, y, z) == 0;
    }

    /** @return Y of the block above the one the stalactite hangs from, or -1 */
    private int findSource(World world, int x, int y, int z) {
        for (int i = 1; i < SEARCH_LENGTH; i++) {
            if (world.getBlock(x, y + i, z) != this) return y + i + 1;
        }
        return -1;
    }

    @Override
    protected void randomTick(World world, int x, int y, int z, int meta, Random random) {
        float chance = random.nextFloat();
        if (!red && chance < WATER_CHANCE && isStalactiteRoot(world, x, y, z, meta)) {
            if (isLavaSource(world, x, y + 2, z)) {
                if (chance < LAVA_CHANCE)
                    fillCauldron(world, x, findTip(world, x, y, z, SEARCH_LENGTH), z, Cauldrons.LAVA);
            } else {
                drip(world, x, y, z);
            }
        }
        super.randomTick(world, x, y, z, meta, random);
    }

    private void drip(World world, int x, int y, int z) {
        if (world.provider.isHellWorld) return;
        boolean mud = world.getBlock(x, y + 2, z) == WetlandBlocks.mud;
        if (!mud && !isWaterSource(world, x, y + 2, z)) return;
        int tip = findTip(world, x, y, z, SEARCH_LENGTH);
        if (tip < 0) return;
        if (mud) {
            world.setBlock(x, y + 2, z, Blocks.clay, 0, 3);
            return;
        }
        fillCauldron(world, x, tip, z, Cauldrons.WATER);
    }

    private static boolean isLavaSource(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.lava && world.getBlockMetadata(x, y, z) == 0;
    }

    /** Lava fills only an empty cauldron, and at once. */
    private static void fillCauldron(World world, int x, int tip, int z, int content) {
        for (int y = tip - 1; y > tip - SEARCH_LENGTH && y >= 0; y--) {
            if (world.getBlock(x, y, z) instanceof BlockCauldron) {
                int meta = world.getBlockMetadata(x, y, z);
                boolean lava = content == Cauldrons.LAVA;
                if (!Cauldrons.canAdd(meta, content)) return;
                Cauldrons.set(world, x, y, z, content, lava ? Cauldrons.FULL : Cauldrons.getLevel(meta) + 1);
                world.playSoundEffect(
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    "retromcrenewed:block.pointed_dripstone.drip_" + (lava ? "lava" : "water") + "_into_cauldron",
                    2.0F,
                    world.rand.nextFloat() * 0.1F + 0.9F);
                return;
            }
            if (!canDripThrough(world, x, y, z)) return;
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if (pointsUp(meta) || thickness(meta) != TIP || FluidlogManager.getWaterLevel(world, x, y, z) >= 0) return;
        float chance = random.nextFloat();
        if (chance > 0.12F) return;
        int sourceY = findSource(world, x, y, z);
        if (sourceY < 0) return;
        Block above = world.getBlock(x, sourceY, z);
        boolean lava = above.getMaterial() == Material.lava;
        boolean source = lava ? world.getBlockMetadata(x, sourceY, z) == 0
            : above == WetlandBlocks.mud || isWaterSource(world, x, sourceY, z);
        if (chance >= 0.02F && !source) return;
        world.spawnParticle(
            lava || !source && (red || world.provider.isHellWorld) ? "dripLava" : "dripWater",
            x + 0.5D + getOffsetX(x, z),
            y + 0.25D,
            z + 0.5D + getOffsetZ(x, z),
            0.0D,
            0.0D,
            0.0D);
    }
}
