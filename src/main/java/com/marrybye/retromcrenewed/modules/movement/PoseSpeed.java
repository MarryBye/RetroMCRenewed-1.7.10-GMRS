package com.marrybye.retromcrenewed.modules.movement;

/** How fast players change their poses. Lying down and crouching take less time than in 26.4. */
public final class PoseSpeed {

    /** Share of the way that the camera moves in a tick, 0.5 in 26.4. */
    public static final float CAMERA = 0.8F;
    /** As in 26.4, where it is the one for crawling as well. */
    private static final float SWIMMING = 0.09F;
    private static final float CRAWLING = 0.3F;

    private PoseSpeed() {}

    /** The next tick of the turn between standing, 0, and lying, 1. */
    public static float turn(float now, boolean lies, boolean inWater) {
        float step = inWater ? SWIMMING : CRAWLING;
        return lies ? Math.min(1, now + step) : Math.max(0, now - step);
    }
}
