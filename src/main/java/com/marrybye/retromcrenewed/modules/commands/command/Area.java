package com.marrybye.retromcrenewed.modules.commands.command;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

/** A box of blocks between two corners. */
final class Area {

    /** Value of the game rule max_block_modifications. */
    static final int MAX_BLOCKS = 32768;

    final int minX;
    final int minY;
    final int minZ;
    final int maxX;
    final int maxY;
    final int maxZ;

    Area(ChunkCoordinates a, ChunkCoordinates b) {
        this.minX = Math.min(a.posX, b.posX);
        this.minY = Math.min(a.posY, b.posY);
        this.minZ = Math.min(a.posZ, b.posZ);
        this.maxX = Math.max(a.posX, b.posX);
        this.maxY = Math.max(a.posY, b.posY);
        this.maxZ = Math.max(a.posZ, b.posZ);
    }

    Area movedTo(ChunkCoordinates corner) {
        return new Area(
            corner,
            new ChunkCoordinates(
                corner.posX + this.maxX - this.minX,
                corner.posY + this.maxY - this.minY,
                corner.posZ + this.maxZ - this.minZ));
    }

    long size() {
        return (this.maxX - this.minX + 1L) * (this.maxY - this.minY + 1L) * (this.maxZ - this.minZ + 1L);
    }

    boolean intersects(Area other) {
        return this.maxX >= other.minX && this.minX <= other.maxX
            && this.maxY >= other.minY
            && this.minY <= other.maxY
            && this.maxZ >= other.minZ
            && this.minZ <= other.maxZ;
    }

    boolean isEdge(int x, int y, int z) {
        return x == this.minX || x == this.maxX || y == this.minY || y == this.maxY || z == this.minZ || z == this.maxZ;
    }

    boolean isLoaded(World world) {
        return world.checkChunksExist(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
}
