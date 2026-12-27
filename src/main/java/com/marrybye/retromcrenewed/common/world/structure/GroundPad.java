package com.marrybye.retromcrenewed.common.world.structure;

import net.minecraft.world.gen.structure.StructureBoundingBox;

/** Part of a village where the ground is leveled for a building. */
public final class GroundPad {

    private final int minX;
    private final int minZ;
    private final int maxX;
    private final int maxZ;
    /** Lowest free layer above the ground. */
    public final int groundY;

    public GroundPad(StructureBoundingBox box, int groundY) {
        this.minX = box.minX;
        this.minZ = box.minZ;
        this.maxX = box.maxX;
        this.maxZ = box.maxZ;
        this.groundY = groundY;
    }

    public GroundPad(int[] data) {
        this.minX = data[0];
        this.minZ = data[1];
        this.maxX = data[2];
        this.maxZ = data[3];
        this.groundY = data[4];
    }

    public int[] save() {
        return new int[] { this.minX, this.minZ, this.maxX, this.maxZ, this.groundY };
    }

    /** Blocks between a column and the pad, rounded up; 0 on the pad. */
    public int getDistance(int x, int z) {
        int distanceX = Math.max(0, Math.max(this.minX - x, x - this.maxX));
        int distanceZ = Math.max(0, Math.max(this.minZ - z, z - this.maxZ));
        return (int) Math.ceil(Math.sqrt(distanceX * distanceX + distanceZ * distanceZ));
    }
}
