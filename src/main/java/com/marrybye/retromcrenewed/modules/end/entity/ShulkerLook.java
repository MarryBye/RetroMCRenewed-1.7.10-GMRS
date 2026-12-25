package com.marrybye.retromcrenewed.modules.end.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

/** ShulkerLookControl of 26.4: the head turns around the axis of the shell, whatever wall that is on. */
final class ShulkerLook extends EntityLookHelper {

    private static final float TURN_BACK = 10;

    private final EntityShulker shulker;
    private Vec3 target;
    private float speed;

    ShulkerLook(EntityShulker shulker) {
        super(shulker);
        this.shulker = shulker;
    }

    @Override
    public void setLookPositionWithEntity(Entity entity, float yawSpeed, float pitchSpeed) {
        this.setLookPosition(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, yawSpeed, pitchSpeed);
    }

    @Override
    public void setLookPosition(double x, double y, double z, float yawSpeed, float pitchSpeed) {
        this.target = Vec3.createVectorHelper(x, y, z);
        this.speed = yawSpeed;
    }

    @Override
    public void onUpdateLook() {
        this.shulker.rotationPitch = 0;
        if (this.target == null) {
            this.turn(0, TURN_BACK);
            return;
        }
        ForgeDirection up = this.shulker.getAttachFace()
            .getOpposite();
        Vec3 normal = Vec3.createVectorHelper(up.offsetX, up.offsetY, up.offsetZ);
        Vec3 forward = up.offsetY == 0 ? Vec3.createVectorHelper(0, -1, 0) : Vec3.createVectorHelper(0, 0, up.offsetY);
        Vec3 right = normal.crossProduct(forward);
        Vec3 way = Vec3.createVectorHelper(
            this.target.xCoord - this.shulker.posX,
            this.target.yCoord - this.shulker.posY - this.shulker.getEyeHeight(),
            this.target.zCoord - this.shulker.posZ);
        this.target = null;
        double x = right.dotProduct(way);
        double z = forward.dotProduct(way);
        if (Math.abs(x) > 1.0E-5D || Math.abs(z) > 1.0E-5D)
            this.turn((float) Math.toDegrees(Math.atan2(-x, z)), this.speed);
    }

    private void turn(float yaw, float speed) {
        float difference = MathHelper.wrapAngleTo180_float(yaw - this.shulker.rotationYawHead);
        this.shulker.rotationYawHead += MathHelper.clamp_float(difference, -speed, speed);
    }
}
