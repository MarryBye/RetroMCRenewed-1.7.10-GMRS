package com.marrybye.retromcrenewed.modules.ocean.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.BabyHumanoidModel;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityDrowned;

/** {@code BabyDrownedModel} of 26.4 with the swimming of {@code DrownedModel}. */
public class BabyDrownedModel extends BabyHumanoidModel {

    private static final float ARMS_UP = (float) (-Math.PI * 4.0D / 5.0D);

    public BabyDrownedModel(String name) {
        super(name);
    }

    @Override
    protected boolean isAggressive(EntityLivingBase entity) {
        return ((EntityDrowned) entity).isAggressive();
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        super.pose(entity, swing, amount, age, yaw, pitch);
        float swim = ((EntityDrowned) entity).getSwimAmount(getPartialTicks());
        if (swim <= 0.0F) return;
        float wave = MathHelper.sin(0.1F * age) * swim;
        this.rightArm.rotateAngleX += swim * (ARMS_UP - this.rightArm.rotateAngleX) + 0.35F * wave;
        this.leftArm.rotateAngleX += swim * (ARMS_UP - this.leftArm.rotateAngleX) - 0.35F * wave;
        this.rightArm.rotateAngleZ += swim * (-0.15F - this.rightArm.rotateAngleZ);
        this.leftArm.rotateAngleZ += swim * (0.15F - this.leftArm.rotateAngleZ);
        this.leftLeg.rotateAngleX -= 0.55F * wave;
        this.rightLeg.rotateAngleX += 0.55F * wave;
        this.head.rotateAngleX = 0.0F;
    }
}
