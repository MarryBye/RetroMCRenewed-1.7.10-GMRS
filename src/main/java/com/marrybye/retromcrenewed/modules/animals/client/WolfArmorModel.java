package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** The layer wolf_armor of 26.4 in the poses of the wolf of 1.7.10, which are those of AdultWolfModel. */
final class WolfArmorModel extends PartModel {

    private static final float PI = (float) Math.PI;

    private final AnimatedPart head = this.part("head");
    private final AnimatedPart body = this.part("body");
    private final AnimatedPart upperBody = this.part("upper_body");
    private final AnimatedPart tail = this.part("tail");
    private final AnimatedPart rightHindLeg = this.part("right_hind_leg");
    private final AnimatedPart leftHindLeg = this.part("left_hind_leg");
    private final AnimatedPart rightFrontLeg = this.part("right_front_leg");
    private final AnimatedPart leftFrontLeg = this.part("left_front_leg");

    WolfArmorModel() {
        super("wolf_armor");
    }

    /** @param tailAngle the renderer of 1.7.10 passes it instead of the age */
    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float tailAngle, float yaw, float pitch) {
        EntityWolf wolf = (EntityWolf) entity;
        float partial = getPartialTicks();
        float step = MathHelper.cos(swing * 0.6662F) * 1.4F * amount;
        float other = MathHelper.cos(swing * 0.6662F + PI) * 1.4F * amount;
        this.tail.rotateAngleY = wolf.isAngry() ? 0 : step;
        if (wolf.isSitting()) this.sit();
        else {
            this.rightHindLeg.rotateAngleX = step;
            this.leftHindLeg.rotateAngleX = other;
            this.rightFrontLeg.rotateAngleX = other;
            this.leftFrontLeg.rotateAngleX = step;
        }
        this.head.rotateAngleX = pitch;
        this.head.rotateAngleY = yaw;
        this.tail.rotateAngleX = tailAngle;
        this.part("real_head").rotateAngleZ = wolf.getInterestedAngle(partial) + wolf.getShakeAngle(partial, 0);
        this.upperBody.rotateAngleZ = wolf.getShakeAngle(partial, -0.08F);
        this.body.rotateAngleZ = wolf.getShakeAngle(partial, -0.16F);
        this.part("real_tail").rotateAngleZ = wolf.getShakeAngle(partial, -0.2F);
    }

    private void sit() {
        this.upperBody.setRotationPoint(-1, 16, -3);
        this.upperBody.rotateAngleX = PI * 2 / 5;
        this.body.setRotationPoint(0, 18, 0);
        this.body.rotateAngleX = PI / 4;
        this.tail.setRotationPoint(-1, 21, 6);
        this.rightHindLeg.setRotationPoint(-2.5F, 22, 2);
        this.leftHindLeg.setRotationPoint(0.5F, 22, 2);
        this.rightHindLeg.rotateAngleX = this.leftHindLeg.rotateAngleX = PI * 1.5F;
        this.rightFrontLeg.setRotationPoint(-2.49F, 17, -4);
        this.leftFrontLeg.setRotationPoint(0.51F, 17, -4);
        this.rightFrontLeg.rotateAngleX = this.leftFrontLeg.rotateAngleX = 5.811947F;
    }
}
