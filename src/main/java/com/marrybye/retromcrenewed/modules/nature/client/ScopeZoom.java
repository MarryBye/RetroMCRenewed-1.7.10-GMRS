package com.marrybye.retromcrenewed.modules.nature.client;

import net.minecraft.util.MathHelper;

/** How near things come behind a spyglass. 26.4 only knows the first value; here the wheel changes it. */
final class ScopeZoom {

    /** Part of the usual field of view. */
    static final float NORMAL = 0.1F;
    static final float NEAREST = 0.04F;
    static final float WIDEST = 0.5F;
    private static final float STEP = 1.25F;
    /** MouseHandler.turnPlayer: the view turns with this in place of 8, here the slower the nearer. */
    private static final float NORMAL_TURNING = 1;

    private float fieldOfView = NORMAL;

    float getFieldOfView() {
        return this.fieldOfView;
    }

    float getTurning() {
        return NORMAL_TURNING * this.fieldOfView / NORMAL;
    }

    /** What is shown to the player: 10 as at first is ten times as near. */
    int getFactor() {
        return Math.round(1 / this.fieldOfView);
    }

    /** @param steps above 0 for nearer */
    void change(int steps) {
        this.fieldOfView = MathHelper.clamp_float(this.fieldOfView * (float) Math.pow(STEP, -steps), NEAREST, WIDEST);
    }

    void reset() {
        this.fieldOfView = NORMAL;
    }
}
