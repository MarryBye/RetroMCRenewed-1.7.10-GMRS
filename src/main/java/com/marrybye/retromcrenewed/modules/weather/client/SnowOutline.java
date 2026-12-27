package com.marrybye.retromcrenewed.modules.weather.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockStairs;
import net.minecraft.world.IBlockAccess;

/**
 * The parts of a block, seen from above, that are free for snow. Snow over the step of a stair or over a door would lie
 * in the same planes as these, and both flicker.
 */
final class SnowOutline {

    static final class Area {

        final double minX;
        final double minZ;
        final double maxX;
        final double maxZ;

        Area(double minX, double minZ, double maxX, double maxZ) {
            this.minX = minX;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxZ = maxZ;
        }

        private boolean isEmpty() {
            return this.minX >= this.maxX || this.minZ >= this.maxZ;
        }
    }

    static final List<Area> WHOLE = Collections.singletonList(new Area(0, 0, 1, 1));

    private SnowOutline() {}

    static List<Area> of(IBlockAccess world, int x, int y, int z, Block block) {
        if (block instanceof BlockStairs stairs) {
            // The boxes of the upper half, asked for in the same way as RenderBlocks does.
            boolean mayHaveMore = stairs.func_150145_f(world, x, y, z);
            List<Area> free = without(WHOLE, bounds(stairs));
            return mayHaveMore && stairs.func_150144_g(world, x, y, z) ? without(free, bounds(stairs)) : free;
        }
        if (block instanceof BlockDoor) {
            block.setBlockBoundsBasedOnState(world, x, y, z);
            return without(WHOLE, bounds(block));
        }
        return WHOLE;
    }

    private static Area bounds(Block block) {
        return new Area(
            block.getBlockBoundsMinX(),
            block.getBlockBoundsMinZ(),
            block.getBlockBoundsMaxX(),
            block.getBlockBoundsMaxZ());
    }

    static List<Area> without(List<Area> areas, Area taken) {
        List<Area> free = new ArrayList<>();
        for (Area area : areas) {
            double minX = Math.max(area.minX, taken.minX);
            double maxX = Math.min(area.maxX, taken.maxX);
            double minZ = Math.max(area.minZ, taken.minZ);
            double maxZ = Math.min(area.maxZ, taken.maxZ);
            if (minX >= maxX || minZ >= maxZ) {
                free.add(area);
                continue;
            }
            add(free, new Area(area.minX, area.minZ, minX, area.maxZ));
            add(free, new Area(maxX, area.minZ, area.maxX, area.maxZ));
            add(free, new Area(minX, area.minZ, maxX, minZ));
            add(free, new Area(minX, maxZ, maxX, area.maxZ));
        }
        return free;
    }

    private static void add(List<Area> areas, Area area) {
        if (!area.isEmpty()) areas.add(area);
    }
}
