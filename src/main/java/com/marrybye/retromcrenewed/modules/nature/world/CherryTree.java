package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.animals.world.BeeNests;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.Soils;

/** CherryTrunkPlacer and CherryFoliagePlacer of 26.4 with the numbers of the feature cherry. */
public class CherryTree extends WorldGenAbstractTree {

    private static final float BEES = 0.05F;
    private static final int RADIUS = 4;
    private static final int FOLIAGE_HEIGHT = 5;
    private static final float WIDE_HOLE = 0.25F;
    private static final float CORNER_HOLE = 0.25F;
    private static final float HANGING = 0.16666667F;
    private static final float LONG_HANGING = 0.33333334F;
    private static final int MAX_LEAF_DISTANCE = 7;
    private static final int AXIS_X = 4;
    private static final int AXIS_Z = 8;
    private static final ForgeDirection[] SIDES = { ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH,
        ForgeDirection.WEST };

    private final int flags;
    private final boolean bees;
    private World world;
    private Random random;
    private Set<ChunkCoordinates> leaves;

    /** @param bees whether a nest may hang on it */
    public CherryTree(boolean notify, boolean bees) {
        super(notify);
        this.flags = notify ? 3 : 2;
        this.bees = bees;
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        this.world = world;
        this.random = random;
        this.leaves = new HashSet<>();
        int height = 7 + random.nextInt(2);
        if (y < 1 || y + height + FOLIAGE_HEIGHT >= world.getHeight()
            || !Soils.supportsPlants(world, x, y - 1, z, world.getBlock(x, y - 1, z))
            || !this.hasRoom(x, y, z, height)) return false;
        Block ground = world.getBlock(x, y - 1, z);
        ground.onPlantGrow(world, x, y - 1, z, x, y, z);

        int first = Math.max(0, height - 1 - 3 - random.nextInt(2));
        int second = Math.max(0, height - 1 - 4);
        if (second >= first) second++;
        int branches = 1 + random.nextInt(3);
        int trunk = branches == 3 ? height : branches == 2 ? Math.max(first, second) + 1 : first + 1;
        for (int i = 0; i < trunk; i++) this.placeLog(x, y + i, z, 0);
        ForgeDirection side = SIDES[random.nextInt(SIDES.length)];
        int[] end = this.growBranch(x, y, z, height, side, first, first < trunk - 1);
        int[] otherEnd = branches >= 2
            ? this.growBranch(x, y, z, height, side.getOpposite(), second, second < trunk - 1)
            : null;
        if (branches == 3) this.placeFoliage(x, y + trunk, z);
        this.placeFoliage(end[0], end[1], end[2]);
        if (otherEnd != null) this.placeFoliage(otherEnd[0], otherEnd[1], otherEnd[2]);
        if (this.bees && random.nextFloat() < BEES) {
            int lowest = this.leaves.stream()
                .mapToInt(leaf -> leaf.posY)
                .min()
                .orElse(y + 2);
            BeeNests.placeNest(world, random, x, Math.max(lowest - 1, y + 1), z);
        }
        return true;
    }

    /** The minimum_size of the feature: a column of three blocks around everything but the foot. */
    private boolean hasRoom(int x, int y, int z, int height) {
        for (int i = 0; i <= height + 1; i++) {
            int radius = i == 0 ? 0 : 2;
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                Block block = this.world.getBlock(x + dx, y + i, z + dz);
                if (!this.isFree(x + dx, y + i, z + dz) && !block.isWood(this.world, x + dx, y + i, z + dz))
                    return false;
            }
        }
        return true;
    }

    private boolean isFree(int x, int y, int z) {
        Block block = this.world.getBlock(x, y, z);
        Material material = block.getMaterial();
        return block.isAir(this.world, x, y, z) || block.isLeaves(this.world, x, y, z)
            || material == Material.vine
            || material == Material.plants
            || material == Material.water
            || block == Blocks.snow_layer;
    }

    private void placeLog(int x, int y, int z, int axis) {
        if (this.isFree(x, y, z)) this.world.setBlock(x, y, z, NatureBlocks.findBlock("cherry_log"), axis, this.flags);
    }

    /** @return the place above its end */
    private int[] growBranch(int x, int y, int z, int height, ForgeDirection side, int start, boolean trunkGoesOn) {
        int endHeight = height - 1 - this.random.nextInt(2);
        boolean longer = trunkGoesOn || endHeight < start;
        int length = 2 + this.random.nextInt(3) + (longer ? 1 : 0);
        int axis = side.offsetX != 0 ? AXIS_X : AXIS_Z;
        int out = 0;
        int up = start;
        for (int i = longer ? 2 : 1; i > 0; i--) {
            out++;
            this.placeLog(x + side.offsetX * out, y + up, z + side.offsetZ * out, axis);
        }
        int step = endHeight > up ? 1 : -1;
        while (out != length || up != endHeight) {
            int vertical = Math.abs(endHeight - up);
            boolean grows = this.random.nextFloat() < (float) vertical / (vertical + Math.abs(length - out));
            if (grows) up += step;
            else out++;
            this.placeLog(x + side.offsetX * out, y + up, z + side.offsetZ * out, grows ? 0 : axis);
        }
        return new int[] { x + side.offsetX * length, y + endHeight + 1, z + side.offsetZ * length };
    }

    private void placeFoliage(int x, int y, int z) {
        int radius = RADIUS - 1;
        this.placeRow(x, y, z, radius - 2, FOLIAGE_HEIGHT - 3);
        this.placeRow(x, y, z, radius - 1, FOLIAGE_HEIGHT - 4);
        this.placeRow(x, y, z, radius, 0);
        this.placeRow(x, y, z, radius, -1);
        this.hangLeaves(x, y, z, radius, -1);
        this.placeRow(x, y, z, radius - 1, -2);
        this.hangLeaves(x, y, z, radius - 1, -2);
    }

    private void placeRow(int x, int y, int z, int radius, int row) {
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++)
            if (!this.isHole(Math.abs(dx), row, Math.abs(dz), radius)) this.placeLeaf(x + dx, y + row, z + dz);
    }

    private boolean isHole(int dx, int row, int dz, int radius) {
        if (row == -1 && (dx == radius || dz == radius) && this.random.nextFloat() < WIDE_HOLE) return true;
        boolean corner = dx == radius && dz == radius;
        if (radius > 2) return corner || dx + dz > radius * 2 - 2 && this.random.nextFloat() < CORNER_HOLE;
        return corner && this.random.nextFloat() < CORNER_HOLE;
    }

    private void hangLeaves(int x, int y, int z, int radius, int row) {
        for (int i = 0; i < SIDES.length; i++) {
            ForgeDirection along = SIDES[i];
            ForgeDirection out = SIDES[(i + 1) % SIDES.length];
            for (int step = -radius; step < radius; step++) {
                int leafX = x + out.offsetX * radius + along.offsetX * step;
                int leafZ = z + out.offsetZ * radius + along.offsetZ * step;
                int leafY = y + row - 1;
                if (this.leaves.contains(new ChunkCoordinates(leafX, leafY + 1, leafZ))
                    && this.hangLeaf(leafX, leafY, leafZ, HANGING, x, y - 1, z))
                    this.hangLeaf(leafX, leafY - 1, leafZ, LONG_HANGING, x, y - 1, z);
            }
        }
    }

    private boolean hangLeaf(int x, int y, int z, float chance, int logX, int logY, int logZ) {
        return Math.abs(x - logX) + Math.abs(y - logY) + Math.abs(z - logZ) < MAX_LEAF_DISTANCE
            && this.random.nextFloat() <= chance
            && this.placeLeaf(x, y, z);
    }

    private boolean placeLeaf(int x, int y, int z) {
        if (!this.isFree(x, y, z)) return false;
        this.leaves.add(new ChunkCoordinates(x, y, z));
        this.world.setBlock(x, y, z, NatureBlocks.cherryLeaves, 0, this.flags);
        return true;
    }
}
