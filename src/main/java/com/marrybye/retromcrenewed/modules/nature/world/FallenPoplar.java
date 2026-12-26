package com.marrybye.retromcrenewed.modules.nature.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** FallenTreeFeature of 26.4 with the numbers of the feature fallen_poplar_tree: a stump and the trunk beside it. */
class FallenPoplar extends ModernTree {

    private static final int MAX_FALL = 5;
    private static final int MAX_GAP = 2;
    private static final float BROWN_MUSHROOM = 0.1F;
    private static final float SHELF_MUSHROOMS = 0.8F;

    FallenPoplar() {
        super(false, "poplar_log");
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        this.world = world;
        this.random = random;
        // 26.4 also leaves stumps on stone and in the air; there the trees of this forest do not stand.
        if (y < 1 || y + 2 >= world.getHeight() || !this.canGrowOn(x, y - 1, z) || !this.placeLog(x, y, z, 0))
            return false;
        ForgeDirection side = SIDES[random.nextInt(SIDES.length)];
        int length = 4 + random.nextInt(4) - 2;
        int distance = 2 + random.nextInt(2);
        int logX = x + side.offsetX * distance;
        int logZ = z + side.offsetZ * distance;
        int logY = y + 1;
        for (int i = 0; i <= MAX_FALL && !(this.isFree(logX, logY, logZ) && this.isOverGround(logX, logY, logZ)); i++)
            logY--;
        if (this.hasRoomForLog(logX, logY, logZ, side, length)) this.placeTrunk(logX, logY, logZ, side, length);
        return true;
    }

    private boolean isOverGround(int x, int y, int z) {
        return this.world.isSideSolid(x, y - 1, z, ForgeDirection.UP);
    }

    private boolean hasRoomForLog(int x, int y, int z, ForgeDirection side, int length) {
        int gap = 0;
        for (int i = 0; i < length; i++) {
            int logX = x + side.offsetX * i;
            int logZ = z + side.offsetZ * i;
            if (!this.isFree(logX, y, logZ)) return false;
            gap = this.isOverGround(logX, y, logZ) ? 0 : gap + 1;
            if (gap > MAX_GAP) return false;
        }
        return true;
    }

    private void placeTrunk(int x, int y, int z, ForgeDirection side, int length) {
        List<ChunkCoordinates> logs = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            int logX = x + side.offsetX * i;
            int logZ = z + side.offsetZ * i;
            this.placeLog(logX, y, logZ, getAxis(side));
            logs.add(new ChunkCoordinates(logX, y, logZ));
            if (this.random.nextFloat() <= BROWN_MUSHROOM && this.world.isAirBlock(logX, y + 1, logZ))
                this.world.setBlock(logX, y + 1, logZ, Blocks.brown_mushroom, 0, this.flags);
        }
        if (this.random.nextFloat() < SHELF_MUSHROOMS)
            ShelfMushrooms.growOnFallenLog(this.world, this.random, logs, side, this.flags);
    }
}
