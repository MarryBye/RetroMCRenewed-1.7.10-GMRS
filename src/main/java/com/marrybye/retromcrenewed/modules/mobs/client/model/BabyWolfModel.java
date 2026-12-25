package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;

/** {@code BabyWolfModel} of 26.4. */
public class BabyWolfModel extends QuadrupedModel {

    private static final float PI = (float) Math.PI;

    private final AnimatedPart body = part("body");
    private final AnimatedPart tail = part("tail");

    public BabyWolfModel(String name) {
        super(name);
    }

    /** @param tailAngle the renderer of 1.7.10 passes it instead of the age */
    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float tailAngle, float yaw, float pitch) {
        super.pose(entity, swing, amount, tailAngle, yaw, pitch);
        EntityWolf wolf = (EntityWolf) entity;
        float partial = getPartialTicks();
        if (!wolf.isAngry()) this.tail.rotateAngleY = MathHelper.cos(swing * 0.6662F) * 1.4F * amount;
        if (wolf.isSitting()) sit();
        this.body.rotateAngleZ = wolf.getShakeAngle(partial, -0.16F);
        this.head.rotateAngleZ = wolf.getInterestedAngle(partial) + wolf.getShakeAngle(partial, 0.0F);
        this.tail.rotateAngleX = tailAngle;
        this.tail.rotateAngleZ = wolf.getShakeAngle(partial, -0.2F);
    }

    /** The numbers are those of a grown wolf, half as large. */
    private void sit() {
        this.body.move(0.0F, 2.0F, -1.0F);
        this.body.rotateAngleX = PI / 4.0F - 1.0F;
        this.tail.move(0.0F, 4.5F, -1.0F);
        this.rightHindLeg.move(0.0F, 3.35F, -2.5F);
        this.leftHindLeg.move(0.0F, 3.35F, -2.5F);
        this.rightHindLeg.rotateAngleX = this.leftHindLeg.rotateAngleX = PI * 1.5F;
        this.rightFrontLeg.move(0.005F, 0.5F, 0.0F);
        this.leftFrontLeg.move(-0.005F, 0.5F, 0.0F);
        this.rightFrontLeg.rotateAngleX = this.leftFrontLeg.rotateAngleX = 5.811947F;
    }
}
