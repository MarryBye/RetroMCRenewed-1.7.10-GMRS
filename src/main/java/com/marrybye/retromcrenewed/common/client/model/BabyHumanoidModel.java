package com.marrybye.retromcrenewed.common.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * Children of zombies: {@code HumanoidModel} and {@code ZombieModel} of 26.4 with the parts of {@code BabyZombieModel}
 * and its
 * relatives. Their armour has the same parts.
 */
public class BabyHumanoidModel extends PartModel {

    private static final float PI = (float) Math.PI;
    /** Half the distance of the shoulders of a grown one. */
    private static final float SHOULDER = 2.5F;

    protected final AnimatedPart head = part("head");
    protected final AnimatedPart body = part("body");
    public final AnimatedPart rightArm = part("right_arm");
    protected final AnimatedPart leftArm = part("left_arm");
    protected final AnimatedPart rightLeg = part("right_leg");
    protected final AnimatedPart leftLeg = part("left_leg");

    public BabyHumanoidModel(String name) {
        super(name);
    }

    protected boolean isAggressive(EntityLivingBase entity) {
        return false;
    }

    /** The clothes of some villagers have a hat of their own, the ones below are drawn without the head then. */
    public void setHeadVisible(boolean visible) {
        this.head.showModel = visible;
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        this.head.rotateAngleX = pitch;
        this.head.rotateAngleY = yaw;
        this.rightLeg.rotateAngleX = MathHelper.cos(swing * 0.6662F) * 1.4F * amount;
        this.leftLeg.rotateAngleX = MathHelper.cos(swing * 0.6662F + PI) * 1.4F * amount;
        this.rightLeg.rotateAngleY = this.rightLeg.rotateAngleZ = 0.005F;
        this.leftLeg.rotateAngleY = this.leftLeg.rotateAngleZ = -0.005F;
        if (this.isRiding) {
            this.rightLeg.rotateAngleX = this.leftLeg.rotateAngleX = -1.4137167F;
            this.rightLeg.rotateAngleY = PI / 10.0F;
            this.leftLeg.rotateAngleY = -PI / 10.0F;
            this.rightLeg.rotateAngleZ = 0.07853982F;
            this.leftLeg.rotateAngleZ = -0.07853982F;
        }
        if (this.onGround > 0.0F) {
            float turn = MathHelper.sin(MathHelper.sqrt_float(this.onGround) * PI * 2.0F) * 0.2F;
            this.body.rotateAngleY = turn;
            this.rightArm.rotationPointZ = MathHelper.sin(turn) * SHOULDER;
            this.rightArm.rotationPointX = -MathHelper.cos(turn) * SHOULDER;
            this.leftArm.rotationPointZ = -MathHelper.sin(turn) * SHOULDER;
            this.leftArm.rotationPointX = MathHelper.cos(turn) * SHOULDER;
        }
        poseArms(entity, age);
    }

    /** {@code AnimationUtils.animateZombieArms}: a child lets its arms hang when it carries something. */
    private void poseArms(EntityLivingBase entity, float age) {
        boolean raised = entity.getHeldItem() == null;
        float drop = raised ? -PI / (isAggressive(entity) ? 1.5F : 2.25F) : 0.0F;
        float hit = (raised ? 1.0F : -1.0F) * MathHelper.sin(this.onGround * PI);
        float rest = 1.0F - this.onGround;
        float angleX = drop + hit * 1.2F - MathHelper.sin((1.0F - rest * rest) * PI) * 0.4F;
        float angleY = 0.1F - hit * 0.6F;
        float roll = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
        float nod = MathHelper.sin(age * 0.067F) * 0.05F;
        this.rightArm.rotateAngleX = angleX + nod;
        this.leftArm.rotateAngleX = angleX - nod;
        this.rightArm.rotateAngleY = raised ? -angleY : angleY;
        this.leftArm.rotateAngleY = raised ? angleY : -angleY;
        this.rightArm.rotateAngleZ = roll;
        this.leftArm.rotateAngleZ = -roll;
    }
}
