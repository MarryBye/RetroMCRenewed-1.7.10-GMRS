package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.modules.movement.Gliding;
import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;
import com.marrybye.retromcrenewed.modules.movement.Pose;

/** The wings of one player opening and closing: ElytraAnimationState of 26.4. */
final class WingsState {

    private static final float PI = (float) Math.PI;
    private static final float SPEED = 0.3F;

    private final float[] angles = new float[3];
    private final float[] previous = new float[3];

    /** Once per tick. */
    void tick(EntityPlayer player) {
        System.arraycopy(this.angles, 0, this.previous, 0, this.angles.length);
        if (Gliding.isGliding(player)) {
            double x = player.posX - player.prevPosX;
            double y = player.posY - player.prevPosY;
            double z = player.posZ - player.prevPosZ;
            float open = y < 0 ? 1 - (float) Math.pow(-y / Math.sqrt(x * x + y * y + z * z), 1.5D) : 1;
            this.approach(PI / 12 + open * (PI / 9 - PI / 12), 0, -PI / 12 + open * (PI / 12 - PI / 2));
        } else if (((IPlayerResizeable) player).getPose() == Pose.CROUCHING) {
            this.approach(PI * 2 / 9, PI / 36, -PI / 4);
        } else {
            this.approach(PI / 12, 0, -PI / 12);
        }
    }

    private void approach(float x, float y, float z) {
        this.angles[0] += (x - this.angles[0]) * SPEED;
        this.angles[1] += (y - this.angles[1]) * SPEED;
        this.angles[2] += (z - this.angles[2]) * SPEED;
    }

    float getAngle(int axis, float partialTicks) {
        return this.previous[axis] + (this.angles[axis] - this.previous[axis]) * partialTicks;
    }
}
