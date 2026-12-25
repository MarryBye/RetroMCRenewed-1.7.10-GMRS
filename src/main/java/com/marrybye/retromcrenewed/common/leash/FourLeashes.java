package com.marrybye.retromcrenewed.common.leash;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

/** createQuadLeashOffsets of 26.4: four leashes at the corners of a rectangle, in parts of the size of the entity. */
public final class FourLeashes {

    private final double front;
    private final double length;
    private final double side;
    private final double height;

    public FourLeashes(double front, double length, double side, double height) {
        this.front = front;
        this.length = length;
        this.side = side;
        this.height = height;
    }

    public Vec3[] getOffsets(Entity entity) {
        double x = this.side * entity.width;
        double y = this.height * entity.height;
        double near = (this.front - this.length) * entity.width;
        double far = (this.front + this.length) * entity.width;
        return new Vec3[] { Vec3.createVectorHelper(-x, y, far), Vec3.createVectorHelper(-x, y, near),
            Vec3.createVectorHelper(x, y, near), Vec3.createVectorHelper(x, y, far) };
    }
}
