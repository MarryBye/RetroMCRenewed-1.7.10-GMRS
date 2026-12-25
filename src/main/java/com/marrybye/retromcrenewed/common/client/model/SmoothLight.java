package com.marrybye.retromcrenewed.common.client.model;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Light and shade in the four corners of one side of a block, as {@code RenderBlocks} works them out for full blocks.
 */
final class SmoothLight {

    private final int[] light = new int[4];
    private final float[] shade = new float[4];
    /** The axis of the first direction in the side: 0 for x, 1 for y. The second one is the last axis that is left. */
    private final int first;
    private final int second;

    SmoothLight(IBlockAccess world, Block block, int x, int y, int z, ForgeDirection side) {
        this.first = side.offsetX != 0 ? 1 : 0;
        this.second = side.offsetZ != 0 ? 1 : 2;
        int nx = x + side.offsetX;
        int ny = y + side.offsetY;
        int nz = z + side.offsetZ;
        int ux = this.first == 0 ? 1 : 0;
        int uy = 1 - ux;
        int vy = this.second == 1 ? 1 : 0;
        int vz = 1 - vy;
        int centerLight = block.getMixedBrightnessForBlock(world, nx, ny, nz);
        float centerShade = getShade(world, nx, ny, nz);
        for (int corner = 0; corner < 4; corner++) {
            int u = (corner & 1) * 2 - 1;
            int v = (corner & 2) - 1;
            int ax = nx + ux * u;
            int ay = ny + uy * u;
            int by = ny + vy * v;
            int bz = nz + vz * v;
            boolean hidden = world.getBlock(ax, ay, nz)
                .isOpaqueCube()
                && world.getBlock(nx, by, bz)
                    .isOpaqueCube();
            int cy = hidden ? ay : ay + vy * v;
            int cz = hidden ? nz : bz;
            this.light[corner] = average(
                centerLight,
                block.getMixedBrightnessForBlock(world, ax, ay, nz),
                block.getMixedBrightnessForBlock(world, nx, by, bz),
                block.getMixedBrightnessForBlock(world, ax, cy, cz));
            this.shade[corner] = (centerShade + getShade(world, ax, ay, nz)
                + getShade(world, nx, by, bz)
                + getShade(world, ax, cy, cz)) / 4;
        }
    }

    private static float getShade(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getAmbientOcclusionLightValue();
    }

    /** Dark places are inside of blocks and take the light of the middle. */
    private static int average(int center, int one, int other, int corner) {
        if (one == 0) one = center;
        if (other == 0) other = center;
        if (corner == 0) corner = center;
        return center + one + other + corner >> 2 & 0xFF00FF;
    }

    private static double pick(int axis, double x, double y, double z) {
        return Math.max(0, Math.min(1, axis == 0 ? x : axis == 1 ? y : z));
    }

    int getLight(double x, double y, double z) {
        double u = pick(this.first, x, y, z);
        double v = pick(this.second, x, y, z);
        int sky = 0;
        int blocks = 0;
        for (int corner = 0; corner < 4; corner++) {
            double weight = getWeight(corner, u, v);
            sky += (int) ((this.light[corner] >> 16 & 255) * weight);
            blocks += (int) ((this.light[corner] & 255) * weight);
        }
        return sky << 16 | blocks;
    }

    float getShade(double x, double y, double z) {
        double u = pick(this.first, x, y, z);
        double v = pick(this.second, x, y, z);
        double result = 0;
        for (int corner = 0; corner < 4; corner++) result += this.shade[corner] * getWeight(corner, u, v);
        return (float) result;
    }

    private static double getWeight(int corner, double u, double v) {
        return ((corner & 1) != 0 ? u : 1 - u) * ((corner & 2) != 0 ? v : 1 - v);
    }
}
