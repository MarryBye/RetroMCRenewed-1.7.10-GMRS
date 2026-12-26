package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;

/** PoplarTrunkPlacer and PoplarFoliagePlacer of 26.4 with the numbers of the features red_poplar and the like. */
public class PoplarTree extends ModernTree {

    /** Five and six are five times as common as seven and eight. */
    private static final int[] RADII = { 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 7, 8 };
    private static final int TRUNK_ABOVE_BRANCHES = 4;
    private static final int MAX_BRANCHES = 4;
    private static final float SIDE_HOLE = 0.15F;
    private static final float MUSHROOMS = 0.4F;
    /** Branches inside of wide crowns end so far from the edge. */
    private static final int LEAVES_AROUND_BRANCH = 4;

    private final int color;
    private final boolean litter;
    private boolean flipped;

    /**
     * @param color  of {@code BlockPoplarLeaves}
     * @param litter whether leaves lie around it, as in the forest
     */
    public PoplarTree(boolean notify, int color, boolean litter) {
        super(notify, "poplar_log");
        this.color = color;
        this.litter = litter;
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        this.world = world;
        this.random = random;
        int height = 7 + random.nextInt(5);
        int crownHeight = 5 + random.nextInt(2);
        if (y < 1 || y + height + 2 >= world.getHeight()
            || !this.canGrowOn(x, y - 1, z)
            || !this.hasRoom(x, y, z, height)) return false;
        world.getBlock(x, y - 1, z)
            .onPlantGrow(world, x, y - 1, z, x, y, z);
        int crown = height - TRUNK_ABOVE_BRANCHES;
        List<ChunkCoordinates> logs = new ArrayList<>();
        for (int i = 0; i < height; i++) {
            this.addLog(logs, x, y + i, z, 0);
            if (i == crown - 1) this.growBranches(logs, x, y + i, z);
        }
        this.placeCrown(x, y + crown, z, RADII[random.nextInt(RADII.length)] - 1, crownHeight);
        if (random.nextFloat() < MUSHROOMS) ShelfMushrooms.growOnTree(world, random, logs, y, this.flags);
        if (this.litter && NatureConfig.generatePlants) {
            NaturePlants.coverGround(world, random, x, y, z, 96, 4, 3);
            NaturePlants.coverGround(world, random, x, y, z, 150, 2, 4);
        }
        return true;
    }

    private void addLog(List<ChunkCoordinates> logs, int x, int y, int z, int axis) {
        if (this.placeLog(x, y, z, axis)) logs.add(new ChunkCoordinates(x, y, z));
    }

    /** One to four on different sides, one block long. */
    private void growBranches(List<ChunkCoordinates> logs, int x, int y, int z) {
        List<ForgeDirection> sides = new ArrayList<>(java.util.Arrays.asList(SIDES));
        for (int i = 1 + this.random.nextInt(MAX_BRANCHES); i > 0; i--) {
            ForgeDirection side = sides.remove(this.random.nextInt(sides.size()));
            this.addLog(logs, x + side.offsetX, y, z + side.offsetZ, getAxis(side));
        }
    }

    private void placeCrown(int x, int y, int z, int radius, int height) {
        this.flipped = this.random.nextBoolean();
        this.placeRow(x, y, z, radius - 2, height - 1, true);
        this.placeRow(x, y, z, radius - 1, height - 2, true);
        this.placeRow(x, y, z, radius - 1, height - 3, false);
        for (int row = height - 4; row >= 1; row--) this.placeRow(x, y, z, radius, row, false);
        for (int i = 1; i <= radius - LEAVES_AROUND_BRANCH; i++) for (ForgeDirection side : SIDES) {
            int logX = x + side.offsetX * i;
            int logZ = z + side.offsetZ * i;
            if (this.world.getBlock(logX, y + height - 4, logZ) == NatureBlocks.poplarLeaves)
                this.placeLog(logX, y + height - 4, logZ, getAxis(side));
        }
        this.placeRow(x, y, z, radius - 1, 0, false);
        this.placeRow(x, y, z, Math.max(1, Math.min(radius - 2, 2)), -1, false);
    }

    /** @param narrow the two uppermost rows, which lack their edge */
    private void placeRow(int x, int y, int z, int radius, int row, boolean narrow) {
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (narrow && (Math.abs(dx) == radius || Math.abs(dz) == radius)) continue;
            int hole = this.random.nextFloat() <= SIDE_HOLE ? 1 : 0;
            if (Math.abs(dx) + Math.abs(dz) > radius * 2 - this.getCut(dx, dz, radius, narrow) - hole) continue;
            if (this.isFree(x + dx, y + row, z + dz))
                this.world.setBlock(x + dx, y + row, z + dz, NatureBlocks.poplarLeaves, this.color, this.flags);
        }
    }

    /** Two opposite corners of the rhombus are cut less than the others. */
    private int getCut(int dx, int dz, int radius, boolean narrow) {
        boolean wide = this.flipped ? dx * dz > 0 : dx * dz < 0;
        return wide ? radius - 1 : narrow ? radius + 1 : radius;
    }
}
