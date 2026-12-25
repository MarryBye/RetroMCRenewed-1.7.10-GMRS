package com.marrybye.retromcrenewed.modules.nether.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherVines;

/** HugeFungusFeature of 26.4. */
public class HugeFungus extends WorldGenerator {

    private static final float HUGE_CHANCE = 0.06F;

    private final Block base;
    private final Block stem;
    private final Block hat;
    private final boolean vines;
    private final boolean planted;

    public HugeFungus(Block base, Block stem, Block hat, boolean vines, boolean planted) {
        super(planted);
        this.base = base;
        this.stem = stem;
        this.hat = hat;
        this.vines = vines;
        this.planted = planted;
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        if (world.getBlock(x, y - 1, z) != this.base) return false;
        int height = 4 + random.nextInt(10);
        if (random.nextInt(12) == 0) height *= 2;
        if (!this.planted && y + height + 1 >= world.provider.getActualHeight()) return false;
        boolean huge = !this.planted && random.nextFloat() < HUGE_CHANCE;
        world.setBlock(x, y, z, Blocks.air, 0, 4);
        this.placeStem(world, random, x, y, z, height, huge);
        this.placeHat(world, random, x, y, z, height, huge);
        return true;
    }

    private static boolean isReplaceable(World world, int x, int y, int z, boolean plants) {
        Block block = world.getBlock(x, y, z);
        return world.isAirBlock(x, y, z) || block.isReplaceable(world, x, y, z)
            || plants && block.getMaterial() == Material.plants;
    }

    private void put(World world, int x, int y, int z, Block block) {
        if (this.planted && !world.isAirBlock(x, y, z)) world.func_147480_a(x, y, z, true);
        this.setBlockAndNotifyAdequately(world, x, y, z, block, 0);
    }

    private void placeStem(World world, Random random, int x, int y, int z, int height, boolean huge) {
        int radius = huge ? 1 : 0;
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                boolean corner = huge && dx != 0 && dz != 0;
                for (int dy = 0; dy < height; ++dy) {
                    if (isReplaceable(world, x + dx, y + dy, z + dz, true) && (!corner || random.nextFloat() < 0.1F))
                        this.put(world, x + dx, y + dy, z + dz, this.stem);
                }
            }
        }
    }

    private void placeHat(World world, Random random, int x, int y, int z, int height, boolean huge) {
        int hatHeight = Math.min(random.nextInt(1 + height / 3) + 5, height);
        int start = height - hatHeight;
        for (int dy = start; dy <= height; ++dy) {
            int radius = dy < height - random.nextInt(3) ? 2 : 1;
            if (hatHeight > 8 && dy < start + 4) radius = 3;
            if (huge) ++radius;
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (!isReplaceable(world, x + dx, y + dy, z + dz, false)) continue;
                    boolean edgeX = Math.abs(dx) == radius;
                    boolean edgeZ = Math.abs(dz) == radius;
                    boolean inside = !edgeX && !edgeZ && dy != height;
                    if (dy < start + 3) {
                        if (!inside) this.placeLowHat(world, random, x + dx, y + dy, z + dz);
                    } else if (inside) this.placeHat(world, random, x + dx, y + dy, z + dz, 0.1F, 0.2F, 0.1F);
                    else if (edgeX && edgeZ) this.placeHat(world, random, x + dx, y + dy, z + dz, 0.01F, 0.7F, 0.083F);
                    else this.placeHat(world, random, x + dx, y + dy, z + dz, 5.0E-4F, 0.98F, 0.07F);
                }
            }
        }
    }

    private void placeHat(World world, Random random, int x, int y, int z, float light, float hat, float vines) {
        if (random.nextFloat() < light) this.put(world, x, y, z, NetherBlocks.shroomlight);
        else if (random.nextFloat() < hat) {
            this.put(world, x, y, z, this.hat);
            if (random.nextFloat() < (this.vines ? vines : 0)) this.hangVines(world, random, x, y, z);
        }
    }

    private void placeLowHat(World world, Random random, int x, int y, int z) {
        if (world.getBlock(x, y - 1, z) == this.hat) this.put(world, x, y, z, this.hat);
        else if (random.nextFloat() < 0.15F) {
            this.put(world, x, y, z, this.hat);
            if (this.vines && random.nextInt(11) == 0) this.hangVines(world, random, x, y, z);
        }
    }

    private void hangVines(World world, Random random, int x, int y, int z) {
        if (!world.isAirBlock(x, y - 1, z)) return;
        int length = 1 + random.nextInt(5);
        if (random.nextInt(7) == 0) length *= 2;
        placeVines(world, random, x, y - 1, z, length, 23, 25);
    }

    /** placeWeepingVinesColumn: from a block downwards, with an old tip. */
    static void placeVines(World world, Random random, int x, int y, int z, int length, int minAge, int maxAge) {
        for (int i = 0; i <= length; ++i, --y) {
            if (!world.isAirBlock(x, y, z)) continue;
            if (i == length || !world.isAirBlock(x, y - 1, z)) {
                int age = minAge + random.nextInt(maxAge - minAge + 1);
                world.setBlock(x, y, z, NetherBlocks.weepingVines, BlockNetherVines.getMeta(age), 2);
                return;
            }
            world.setBlock(x, y, z, NetherBlocks.weepingVinesPlant, 0, 2);
        }
    }
}
