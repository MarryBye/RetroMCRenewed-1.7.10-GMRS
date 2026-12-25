package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.Random;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** AirRandomPos and HoverRandomPos of 26.4: places in the air for flying mobs. */
final class FlyingPositions {

    private static final int TRIES = 10;
    private static final int TOP = 255;

    private FlyingPositions() {}

    /** A random place in a direction. Places in the air are better than others. */
    static Vec3 find(EntityCreature mob, int flat, int high, int rise, double dirX, double dirZ, double spread) {
        return choose(mob, flat, high, rise, dirX, dirZ, spread, 0, 0);
    }

    /** One that is a few blocks above the ground. */
    static Vec3 findHovering(EntityCreature mob, int flat, int high, double dirX, double dirZ, double spread,
        int minHeight, int maxHeight) {
        return choose(mob, flat, high, 0, dirX, dirZ, spread, minHeight, maxHeight);
    }

    private static Vec3 choose(EntityCreature mob, int flat, int high, int rise, double dirX, double dirZ,
        double spread, int minHeight, int maxHeight) {
        World world = mob.worldObj;
        Random random = mob.getRNG();
        int[] found = null;
        for (int i = 0; i < TRIES; i++) {
            double angle = Math.atan2(dirZ, dirX) - Math.PI / 2 + (2 * random.nextFloat() - 1) * spread;
            double distance = Math.sqrt(random.nextDouble()) * flat * Math.sqrt(2);
            double dx = -distance * Math.sin(angle);
            double dz = distance * Math.cos(angle);
            if (Math.abs(dx) > flat || Math.abs(dz) > flat) continue;
            int x = MathHelper.floor_double(mob.posX + dx);
            int y = MathHelper.floor_double(mob.posY) + random.nextInt(2 * high + 1) - high + rise;
            int z = MathHelper.floor_double(mob.posZ + dz);
            if (y < 0 || y > TOP || !world.blockExists(x, y, z)) continue;
            boolean inside = isSolid(world, x, y, z);
            if (maxHeight > 0 && !inside && world.isAirBlock(x, y - 1, z)) continue;
            while (y < TOP && isSolid(world, x, y, z)) y++;
            if (inside && maxHeight > 0) {
                int left = random.nextInt(maxHeight - minHeight + 1) + minHeight;
                while (left-- > 0 && y < TOP && !isSolid(world, x, y + 1, z)) y++;
            }
            if (world.getBlock(x, y, z)
                .getMaterial()
                .isLiquid()) continue;
            if (world.isAirBlock(x, y, z)) return center(x, y, z);
            if (found == null) found = new int[] { x, y, z };
        }
        return found == null ? null : center(found[0], found[1], found[2]);
    }

    private static Vec3 center(int x, int y, int z) {
        return Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D);
    }

    private static boolean isSolid(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial()
            .isSolid();
    }
}
