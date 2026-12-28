package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.world.NormalNoise;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;
import com.marrybye.retromcrenewed.modules.nature.block.BlockAmethyst;

/** GeodeFeature with the numbers of worldgen/feature/amethyst_geode.json. */
public final class AmethystGeode {

    private static final int RARITY = 24;
    /** 26.4: from 6 above the bottom to 30. */
    private static final int MIN_Y = 6;
    private static final int MAX_Y = 30;
    /** A geode reaches 10 blocks from its centre, which is 4 to 6 away: it has to stay in the chunks of its turn. */
    private static final int MARGIN = 6;
    private static final int RANGE = 10;
    private static final int REACH = 16;

    private static final double FILLING = 1.7D;
    private static final double INNER_LAYER = 2.2D;
    private static final double MIDDLE_LAYER = 3.2D;
    private static final double OUTER_LAYER = 4.2D;
    private static final int OUTER_WALL_MIN = 4;
    private static final int OUTER_WALL_MAX = 6;
    private static final double CRACK_SIZE = 2.0D;
    private static final int CRACK_POINT_OFFSET = 2;
    private static final float CRACK_CHANCE = 0.95F;
    private static final int[] CRACK_HEIGHTS = { 7, 5, 1 };
    private static final double BUDDING_CHANCE = 0.083D;
    private static final double CRYSTAL_CHANCE = 0.35D;
    private static final double NOISE = 0.05D;

    private AmethystGeode() {}

    public static List<OreDeposit> getDeposits() {
        if (!NatureConfig.generateGeodes) return Collections.emptyList();
        List<OreDeposit> deposits = new ArrayList<>();
        for (Block block : new Block[] { NatureBlocks.amethystBlock, NatureBlocks.buddingAmethyst, CaveBlocks.calcite,
            ModernItems.getBlock("smooth_basalt") })
            deposits.add(
                OreDeposit.of(block, MIN_Y, MAX_Y)
                    .veins(1.0D / RARITY, 0)
                    .note("ore.retromcrenewed.geode"));
        return deposits;
    }

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (!NatureConfig.generateGeodes || random.nextInt(RARITY) != 0) return;
        int x = chunkX * 16 + MARGIN + random.nextInt(RANGE);
        int z = chunkZ * 16 + MARGIN + random.nextInt(RANGE);
        place(world, random, x, MIN_Y + random.nextInt(MAX_Y - MIN_Y + 1), z);
    }

    public static boolean place(World world, Random random, int x, int y, int z) {
        int count = 3 + random.nextInt(2);
        double adjustment = (double) count / OUTER_WALL_MAX;
        double air = 1 / Math.sqrt(FILLING);
        double inner = 1 / Math.sqrt(INNER_LAYER + adjustment);
        double middle = 1 / Math.sqrt(MIDDLE_LAYER + adjustment);
        double outer = 1 / Math.sqrt(OUTER_LAYER + adjustment);
        double crack = 1 / Math.sqrt(CRACK_SIZE + random.nextDouble() / 2 + (count > 3 ? adjustment : 0));
        boolean isCracked = random.nextFloat() < CRACK_CHANCE;

        int[][] points = new int[count][];
        int invalid = 0;
        for (int i = 0; i < count; i++) {
            points[i] = new int[] { x + wall(random), y + wall(random), z + wall(random), 1 + random.nextInt(2) };
            if (isInvalid(world.getBlock(points[i][0], points[i][1], points[i][2])) && ++invalid > 1) return false;
        }
        int[][] cracks = new int[0][];
        if (isCracked) {
            int side = random.nextInt(4);
            int offset = count * 2 + 1;
            cracks = new int[CRACK_HEIGHTS.length][];
            for (int i = 0; i < cracks.length; i++) {
                cracks[i] = new int[] { side == 0 || side == 2 ? x + offset : x, y + CRACK_HEIGHTS[i],
                    side == 1 || side == 2 ? z + offset : z, CRACK_POINT_OFFSET };
            }
        }

        NormalNoise noise = new NormalNoise(world.getSeed(), "geode", -4, 1, 1);
        List<int[]> crystals = new ArrayList<>();
        for (int px = x - REACH; px <= x + REACH; px++) {
            for (int py = Math.max(1, y - REACH); py <= y + REACH; py++) {
                for (int pz = z - REACH; pz <= z + REACH; pz++) {
                    // Without the noise the value is lower than this, which most places are too far away for.
                    if (sum(points, px, py, pz, NOISE) < outer) continue;
                    double shift = noise.get(px, py, pz) * NOISE;
                    double value = sum(points, px, py, pz, shift);
                    if (value < outer) continue;
                    if (value >= air) {
                        set(world, px, py, pz, Blocks.air, 0);
                    } else if (isCracked && sum(cracks, px, py, pz, shift) >= crack) {
                        set(world, px, py, pz, Blocks.air, 0);
                        wakeLiquids(world, px, py, pz);
                    } else if (value >= inner) {
                        boolean isBudding = random.nextFloat() < BUDDING_CHANCE;
                        set(
                            world,
                            px,
                            py,
                            pz,
                            isBudding ? NatureBlocks.buddingAmethyst : NatureBlocks.amethystBlock,
                            0);
                        if (isBudding && random.nextFloat() < CRYSTAL_CHANCE) crystals.add(new int[] { px, py, pz });
                    } else {
                        set(
                            world,
                            px,
                            py,
                            pz,
                            value >= middle ? CaveBlocks.calcite : ModernItems.getBlock("smooth_basalt"),
                            0);
                    }
                }
            }
        }
        for (int[] place : crystals) grow(world, random, place);
        return true;
    }

    private static void grow(World world, Random random, int[] place) {
        Block crystal = NatureBlocks.amethystCrystals[random.nextInt(NatureBlocks.amethystCrystals.length)];
        for (int side = 0; side < 6; side++) {
            ForgeDirection out = ForgeDirection.getOrientation(side);
            int x = place[0] + out.offsetX;
            int y = place[1] + out.offsetY;
            int z = place[2] + out.offsetZ;
            if (!BlockAmethyst.Budding.canGrowIn(world, x, y, z)) continue;
            set(world, x, y, z, crystal, side);
            return;
        }
    }

    private static int wall(Random random) {
        return OUTER_WALL_MIN + random.nextInt(OUTER_WALL_MAX - OUTER_WALL_MIN + 1);
    }

    private static double sum(int[][] points, int x, int y, int z, double shift) {
        double sum = 0;
        for (int[] point : points) {
            int dx = x - point[0];
            int dy = y - point[1];
            int dz = z - point[2];
            sum += 1 / Math.sqrt(dx * dx + dy * dy + dz * dz + point[3]) + shift;
        }
        return sum;
    }

    /** Tag geode_invalid_blocks. */
    private static boolean isInvalid(Block block) {
        Material material = block.getMaterial();
        return material == Material.air || material.isLiquid()
            || material == Material.ice
            || material == Material.packedIce
            || block == Blocks.bedrock;
    }

    /** Tag features_cannot_replace. */
    private static void set(World world, int x, int y, int z, Block block, int meta) {
        Block old = world.getBlock(x, y, z);
        if (old == Blocks.bedrock || old == Blocks.mob_spawner
            || old == Blocks.chest
            || old == Blocks.end_portal_frame
            || old == Blocks.end_portal) return;
        world.setBlock(x, y, z, block, meta, 2);
    }

    private static void wakeLiquids(World world, int x, int y, int z) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int sideX = x + side.offsetX;
            int sideY = y + side.offsetY;
            int sideZ = z + side.offsetZ;
            Block block = world.getBlock(sideX, sideY, sideZ);
            if (block.getMaterial()
                .isLiquid()) world.scheduleBlockUpdate(sideX, sideY, sideZ, block, 1);
        }
    }
}
