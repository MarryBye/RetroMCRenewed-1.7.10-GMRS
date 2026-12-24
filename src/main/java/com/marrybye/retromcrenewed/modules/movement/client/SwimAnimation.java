package com.marrybye.retromcrenewed.modules.movement.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.common.util.MathHelperNew;
import com.marrybye.retromcrenewed.modules.movement.client.model.IModelBipedSwimming;

/** The strokes of a swimming or crawling player. */
public final class SwimAnimation implements BipedAnimation {

    @Override
    public void after(BipedPose pose) {
        ModelBiped model = pose.model;
        float swim = ((IModelBipedSwimming) model).getSwimAnimation();
        if (swim <= 0.0F) return;
        boolean armsBusy = pose.armsBusy
            || pose.entity instanceof EntityPlayer player && player.getItemInUseCount() > 0;
        // Exact 26.4 HumanoidModel.setupSwimAnimation: only animate swimming arms when not using an item.
        if (!armsBusy) {
            float f1 = pose.limbSwing % 26.0F;
            float f2 = model.onGround > 0.0F ? 0.0F : swim;
            float f3 = model.onGround > 0.0F ? 0.0F : swim;
            if (f1 < 14.0F) {
                model.bipedLeftArm.rotateAngleX = rotLerpRad(f3, model.bipedLeftArm.rotateAngleX, 0.0F);
                model.bipedRightArm.rotateAngleX = MathHelperNew.lerp(f2, model.bipedRightArm.rotateAngleX, 0.0F);
                model.bipedLeftArm.rotateAngleY = rotLerpRad(f3, model.bipedLeftArm.rotateAngleY, (float) Math.PI);
                model.bipedRightArm.rotateAngleY = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleY, (float) Math.PI);
                model.bipedLeftArm.rotateAngleZ = rotLerpRad(
                    f3,
                    model.bipedLeftArm.rotateAngleZ,
                    (float) Math.PI + 1.8707964F * armAngleSq(f1) / armAngleSq(14.0F));
                model.bipedRightArm.rotateAngleZ = MathHelperNew.lerp(
                    f2,
                    model.bipedRightArm.rotateAngleZ,
                    (float) Math.PI - 1.8707964F * armAngleSq(f1) / armAngleSq(14.0F));
            } else if (f1 >= 14.0F && f1 < 22.0F) {
                float f10 = (f1 - 14.0F) / 8.0F;
                model.bipedLeftArm.rotateAngleX = rotLerpRad(
                    f3,
                    model.bipedLeftArm.rotateAngleX,
                    ((float) Math.PI / 2F) * f10);
                model.bipedRightArm.rotateAngleX = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleX, ((float) Math.PI / 2F) * f10);
                model.bipedLeftArm.rotateAngleY = rotLerpRad(f3, model.bipedLeftArm.rotateAngleY, (float) Math.PI);
                model.bipedRightArm.rotateAngleY = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleY, (float) Math.PI);
                model.bipedLeftArm.rotateAngleZ = rotLerpRad(
                    f3,
                    model.bipedLeftArm.rotateAngleZ,
                    5.012389F - 1.8707964F * f10);
                model.bipedRightArm.rotateAngleZ = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleZ, 1.2707963F + 1.8707964F * f10);
            } else if (f1 >= 22.0F && f1 < 26.0F) {
                float f9 = (f1 - 22.0F) / 4.0F;
                model.bipedLeftArm.rotateAngleX = rotLerpRad(
                    f3,
                    model.bipedLeftArm.rotateAngleX,
                    ((float) Math.PI / 2F) - ((float) Math.PI / 2F) * f9);
                model.bipedRightArm.rotateAngleX = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleX, ((float) Math.PI / 2F) - ((float) Math.PI / 2F) * f9);
                model.bipedLeftArm.rotateAngleY = rotLerpRad(f3, model.bipedLeftArm.rotateAngleY, (float) Math.PI);
                model.bipedRightArm.rotateAngleY = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleY, (float) Math.PI);
                model.bipedLeftArm.rotateAngleZ = rotLerpRad(f3, model.bipedLeftArm.rotateAngleZ, (float) Math.PI);
                model.bipedRightArm.rotateAngleZ = MathHelperNew
                    .lerp(f2, model.bipedRightArm.rotateAngleZ, (float) Math.PI);
            }
        }

        model.bipedLeftLeg.rotateAngleX = MathHelperNew.lerp(
            swim,
            model.bipedLeftLeg.rotateAngleX,
            0.3F * MathHelper.cos(pose.limbSwing * 0.33333334F + (float) Math.PI));
        model.bipedRightLeg.rotateAngleX = MathHelperNew
            .lerp(swim, model.bipedRightLeg.rotateAngleX, 0.3F * MathHelper.cos(pose.limbSwing * 0.33333334F));
    }

    private static float armAngleSq(float limbSwing) {
        return -65.0F * limbSwing + limbSwing * limbSwing;
    }

    /** Turns from one angle to another the short way. */
    public static float rotLerpRad(float share, float from, float to) {
        float turn = (to - from) % ((float) Math.PI * 2F);
        if (turn < -(float) Math.PI) turn += (float) Math.PI * 2F;
        if (turn >= (float) Math.PI) turn -= (float) Math.PI * 2F;
        return from + share * turn;
    }
}
