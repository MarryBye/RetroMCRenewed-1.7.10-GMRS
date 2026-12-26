package com.marrybye.retromcrenewed.modules.movement;

import java.util.List;
import java.util.TreeSet;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;

/** Entity.collectCandidateStepUpHeights of 26.4: how high something has to step to get over what stops it. */
public final class StepHeight {

    private static final double EPSILON = 1.0E-7D;

    private StepHeight() {}

    /**
     * @param start box of the entity before it moved
     * @return the lowest step that leads further than none, or the full height
     */
    @SuppressWarnings("unchecked")
    public static float find(Entity entity, AxisAlignedBB start, double x, double z, float stepHeight) {
        List<AxisAlignedBB> obstacles = entity.worldObj
            .getCollidingBoundingBoxes(entity, start.addCoord(x, stepHeight, z));
        TreeSet<Float> heights = new TreeSet<>();
        for (AxisAlignedBB obstacle : obstacles) {
            float height = roundUp(obstacle.maxY - start.minY);
            if (height > 0 && height < stepHeight) heights.add(height);
        }
        if (heights.isEmpty()) return stepHeight;
        double without = getDistance(start, obstacles, x, 0, z);
        for (float height : heights) if (getDistance(start, obstacles, x, height, z) > without + EPSILON) return height;
        return stepHeight;
    }

    /** The game computes with doubles, and a step that is too low by a rounding error is none. */
    private static float roundUp(double height) {
        float rounded = (float) height;
        return rounded < height ? Math.nextUp(rounded) : rounded;
    }

    /** Square of the way at a height, along the axes one after the other as in Entity.moveEntity. */
    static double getDistance(AxisAlignedBB start, List<AxisAlignedBB> obstacles, double x, double y, double z) {
        AxisAlignedBB box = start.copy();
        for (AxisAlignedBB obstacle : obstacles) y = obstacle.calculateYOffset(box, y);
        box.offset(0, y, 0);
        for (AxisAlignedBB obstacle : obstacles) x = obstacle.calculateXOffset(box, x);
        box.offset(x, 0, 0);
        for (AxisAlignedBB obstacle : obstacles) z = obstacle.calculateZOffset(box, z);
        return x * x + z * z;
    }
}
