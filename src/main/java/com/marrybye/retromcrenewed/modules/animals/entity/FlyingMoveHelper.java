package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;

/** FlyingMoveControl of 26.4 for a mob that hovers when it has nowhere to go. */
final class FlyingMoveHelper extends EntityMoveHelper {

    private static final float MAX_TURN = 90;

    private final EntityLiving mob;
    private final float flyingSpeed;
    private final float maxPitchTurn;
    private double x;
    private double y;
    private double z;
    private double speed;
    private boolean wanted;
    private float up;

    FlyingMoveHelper(EntityLiving mob, float flyingSpeed, float maxPitchTurn) {
        super(mob);
        this.mob = mob;
        this.flyingSpeed = flyingSpeed;
        this.maxPitchTurn = maxPitchTurn;
    }

    /** What moveForward is for the other direction. */
    float getUp() {
        return this.up;
    }

    @Override
    public void setMoveTo(double x, double y, double z, double speed) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.speed = speed;
        this.wanted = true;
    }

    @Override
    public boolean isUpdating() {
        return this.wanted;
    }

    @Override
    public double getSpeed() {
        return this.speed;
    }

    @Override
    public void onUpdateMoveHelper() {
        this.up = 0;
        this.mob.setMoveForward(0);
        if (!this.wanted) return;
        this.wanted = false;
        double dx = this.x - this.mob.posX;
        double dy = this.y - this.mob.boundingBox.minY;
        double dz = this.z - this.mob.posZ;
        if (dx * dx + dy * dy + dz * dz < 2.5E-7D) return;
        this.mob.rotationYaw = turn(this.mob.rotationYaw, (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90, MAX_TURN);
        float speed = (float) (this.speed
            * (this.mob.onGround ? this.mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .getAttributeValue() : this.flyingSpeed));
        this.mob.setAIMoveSpeed(speed);
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (Math.abs(dy) <= 1.0E-5D && flat <= 1.0E-5D) return;
        this.mob.rotationPitch = turn(
            this.mob.rotationPitch,
            (float) -(Math.atan2(dy, flat) * 180 / Math.PI),
            this.maxPitchTurn);
        this.up = dy > 0 ? speed : -speed;
    }

    private static float turn(float from, float to, float max) {
        return from + MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(to - from), -max, max);
    }
}
