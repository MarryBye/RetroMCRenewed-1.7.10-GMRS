package com.marrybye.retromcrenewed.modules.depths.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernBlocks.Variant;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.world.NormalNoise;
import com.marrybye.retromcrenewed.modules.depths.DepthsConfig;

/**
 * 26.4 {@code OreVeinRule} with the density functions {@code overworld/ore_vein}: copper in granite above the
 * deepslate,
 * iron in tuff within it.
 */
public final class LargeOreVeins {

    public interface IOres {

        /** Places the ore of this name in the rock that is there. */
        boolean place(World world, int x, int y, int z, String name);
    }

    private static IOres ores = (world, x, y, z, name) -> false;

    private static final int CELL = 4;
    private static final int CELL_HEIGHT = 8;
    private static final int SEA_LEVEL = 63;
    private static final double AMPLITUDE = 0.955388882960065D;

    private static final double VEININESS = 0.4D;
    private static final double RIDGE = 0.08D;
    private static final double EDGE = 20.0D;
    private static final float SOLIDNESS = 0.7F;
    private static final double GAP = -0.3D;

    /** Lowest and highest place of the veins in the heights of 26.4. */
    private static final double[] COPPER = { 0.0D, 50.0D };
    private static final double[] IRON = { -60.0D, -8.0D };
    private static final double DEPTH = 64.0D;

    private static long seed;
    private static NormalNoise[] noises;

    private LargeOreVeins() {}

    /** Veins of hundreds of blocks, far from each other. The numbers of the chart are those of the heights only. */
    public static List<OreDeposit> getDeposits() {
        if (!DepthsConfig.generateOreVeins) return Collections.emptyList();
        List<OreDeposit> deposits = new ArrayList<>();
        deposits.add(describe(Collections.singletonList(new ItemStack(Blocks.iron_ore)), IRON));
        // Which copper it is belongs to the module that places it.
        List<ItemStack> copper = OreDictionary.getOres("oreCopper");
        if (!copper.isEmpty()) deposits.add(describe(copper, COPPER));
        return deposits;
    }

    private static OreDeposit describe(List<ItemStack> ore, double[] heights) {
        return OreDeposit.of(ore, Math.max(1, toGameHeight(heights[0])), toGameHeight(heights[1]))
            .veins(0, 0)
            .note("ore.retromcrenewed.large_vein");
    }

    /** The other way round than {@link #toModernHeight}. */
    private static int toGameHeight(double height) {
        int deep = DepthsConfig.deepslateHeight;
        return deep
            + (int) Math.round(height < 0 ? height * deep / DEPTH : height * Math.max(1, SEA_LEVEL - deep) / SEA_LEVEL);
    }

    public static void setOres(IOres placer) {
        ores = placer;
    }

    public static void generate(World world, Random random, int chunkX, int chunkZ) {
        if (!DepthsConfig.generateOreVeins) return;
        if (noises == null || seed != world.getSeed()) {
            seed = world.getSeed();
            noises = new NormalNoise[] { new NormalNoise(seed, "ore_veininess", -8, AMPLITUDE, 1.0D),
                new NormalNoise(seed, "ore_vein_a", -7, AMPLITUDE, 1.0D),
                new NormalNoise(seed, "ore_vein_b", -7, AMPLITUDE, 1.0D),
                new NormalNoise(seed, "ore_gap", -5, AMPLITUDE, 1.0D) };
        }
        int startX = chunkX * 16 + 8;
        int startZ = chunkZ * 16 + 8;
        double[] veininess = sample(noises[0], 1.5D, startX, startZ);
        double strongest = 0.0D;
        for (double value : veininess) strongest = Math.max(strongest, Math.abs(value));
        if (strongest < VEININESS) return;

        double[] ridgeA = sample(noises[1], 4.0D, startX, startZ);
        double[] ridgeB = sample(noises[2], 4.0D, startX, startZ);
        Variant granite = ModernBlocks.find("granite");
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = 1; y < SEA_LEVEL; y++) {
            double toggle = lerp(veininess, x, y, z);
            boolean isCopper = toggle > 0.0D;
            double strength = Math.abs(toggle);
            double[] range = isCopper ? COPPER : IRON;
            double height = toModernHeight(y);
            double edge = Math.min(range[1] - height, height - range[0]);
            if (edge < 0.0D || strength - VEININESS + Math.min(edge, EDGE) * 0.01D - 0.2D < 0.0D) continue;
            if (Math.max(Math.abs(lerp(ridgeA, x, y, z)), Math.abs(lerp(ridgeB, x, y, z))) > RIDGE) continue;
            int px = startX + x;
            int pz = startZ + z;
            Block block = world.getBlock(px, y, pz);
            if (random.nextFloat() > SOLIDNESS || !block.isReplaceableOreGen(world, px, y, pz, Blocks.stone)) continue;
            // The ore looks for its rock here, so the filler comes first.
            world.setBlock(
                px,
                y,
                pz,
                isCopper ? granite.block : ModernItems.getBlock("tuff"),
                isCopper ? granite.meta : 0,
                2);
            double richness = Math.min(strength, 0.6D) - 0.3D;
            if (random.nextFloat() < richness && noises[3].get(px, y, pz) > GAP)
                ores.place(world, px, y, pz, isCopper ? "Copper" : "Iron");
        }
    }

    /** The end of the deepslate is 0 and the bottom -64, as in 26.4. */
    private static double toModernHeight(int y) {
        int above = y - DepthsConfig.deepslateHeight;
        return above < 0 ? above * DEPTH / DepthsConfig.deepslateHeight
            : (double) above * SEA_LEVEL / Math.max(1, SEA_LEVEL - DepthsConfig.deepslateHeight);
    }

    private static double[] sample(NormalNoise noise, double scale, int startX, int startZ) {
        int points = 16 / CELL + 1;
        int levels = SEA_LEVEL / CELL_HEIGHT + 2;
        double[] values = new double[points * points * levels];
        int index = 0;
        for (int x = 0; x < points; x++)
            for (int z = 0; z < points; z++) for (int y = 0; y < levels; y++) values[index++] = noise
                .get((startX + x * CELL) * scale, y * CELL_HEIGHT * scale, (startZ + z * CELL) * scale);
        return values;
    }

    private static double lerp(double[] values, int x, int y, int z) {
        int points = 16 / CELL + 1;
        int levels = SEA_LEVEL / CELL_HEIGHT + 2;
        double result = 0.0D;
        for (int corner = 0; corner < 8; corner++) {
            int cx = corner & 1;
            int cy = corner >> 1 & 1;
            int cz = corner >> 2;
            double dx = x % CELL / (double) CELL;
            double dy = y % CELL_HEIGHT / (double) CELL_HEIGHT;
            double dz = z % CELL / (double) CELL;
            double weight = (cx == 1 ? dx : 1 - dx) * (cy == 1 ? dy : 1 - dy) * (cz == 1 ? dz : 1 - dz);
            if (weight == 0.0D) continue;
            result += weight * values[((x / CELL + cx) * points + z / CELL + cz) * levels + y / CELL_HEIGHT + cy];
        }
        return result;
    }
}
