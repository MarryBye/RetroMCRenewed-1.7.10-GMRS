package com.marrybye.retromcrenewed.modules.commands;

/** A rotation (x: pitch, y: yaw) or a place on the ground (x, z). */
public final class Vec2 {

    public static final Vec2 ZERO = new Vec2(0.0F, 0.0F);

    public final float x;
    public final float y;

    public Vec2(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
