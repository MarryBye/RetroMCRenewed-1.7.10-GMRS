package com.marrybye.retromcrenewed.modules.end;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.end.entity.EntityShulker;

/** The block that a shulker or its box takes up, and how far the lid sticks out of it. */
public final class ShulkerShape {

    private static final double EPSILON = 1.0E-6D;

    private ShulkerShape() {}

    /** Shulker.getProgressAabb of 26.4. The lid goes to the direction. */
    public static AxisAlignedBB getBox(int x, int y, int z, ForgeDirection direction, double open) {
        return AxisAlignedBB.getBoundingBox(
            x + Math.min(0, direction.offsetX * open),
            y + Math.min(0, direction.offsetY * open),
            z + Math.min(0, direction.offsetZ * open),
            x + 1 + Math.max(0, direction.offsetX * open),
            y + 1 + Math.max(0, direction.offsetY * open),
            z + 1 + Math.max(0, direction.offsetZ * open));
    }

    /** Shulker.getProgressDeltaAabb of 26.4: only what the lid passes on its way. */
    public static AxisAlignedBB getLidPath(int x, int y, int z, ForgeDirection direction, double from, double to) {
        double near = Math.min(from, to);
        double far = Math.max(from, to);
        double start = direction.offsetX + direction.offsetY + direction.offsetZ > 0 ? 1 + near : -far;
        double end = start + far - near;
        return AxisAlignedBB.getBoundingBox(
            x + (direction.offsetX != 0 ? start : 0),
            y + (direction.offsetY != 0 ? start : 0),
            z + (direction.offsetZ != 0 ? start : 0),
            x + (direction.offsetX != 0 ? end : 1),
            y + (direction.offsetY != 0 ? end : 1),
            z + (direction.offsetZ != 0 ? end : 1));
    }

    /** Whether no block is where the lid goes. */
    public static boolean isFree(World world, AxisAlignedBB box) {
        return world.func_147461_a(box.contract(EPSILON, EPSILON, EPSILON))
            .isEmpty();
    }

    /** Whether neither a block nor something as solid as a boat is there. */
    public static boolean isFree(World world, Entity entity, AxisAlignedBB box) {
        return world.getCollidingBoundingBoxes(entity, box.contract(EPSILON, EPSILON, EPSILON))
            .isEmpty();
    }

    /** Pushes away what is in the way of the lid. */
    public static void push(World world, Entity self, AxisAlignedBB path, ForgeDirection direction, double distance) {
        List<?> entities = world.getEntitiesWithinAABBExcludingEntity(self, path);
        for (Object object : entities) {
            Entity entity = (Entity) object;
            if (self instanceof EntityShulker && entity instanceof EntityShulker || entity.noClip) continue;
            entity.moveEntity(direction.offsetX * distance, direction.offsetY * distance, direction.offsetZ * distance);
        }
    }
}
