package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;

/** {@code BabyFelineModel} of 26.4: kittens and small ocelots. */
public class BabyFelineModel extends QuadrupedModel {

    private static final float PI = (float) Math.PI;

    private final AnimatedPart body = part("body");
    private final AnimatedPart tail = part("tail1");

    public BabyFelineModel(String name) {
        super(name);
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        EntityOcelot cat = (EntityOcelot) entity;
        if (cat.isSneaking()) {
            this.body.rotationPointY += 0.5F;
            this.head.rotationPointY += 1.0F;
            this.tail.rotationPointY += 0.5F;
            this.tail.rotateAngleX = PI / 2.0F;
        } else if (cat.isSprinting()) {
            this.tail.rotateAngleX = PI / 2.0F;
        }
        this.head.rotateAngleX = pitch;
        this.head.rotateAngleY = yaw;
        if (cat.isSitting()) {
            this.body.rotateAngleX -= 0.43633232F;
            this.body.rotationPointY += 1.0F;
            this.head.rotationPointZ += 0.75F;
            this.tail.rotateAngleX += 0.5454154F;
            this.tail.rotationPointY += 4.0F;
            this.tail.rotationPointZ -= 0.9F;
            this.leftHindLeg.rotationPointZ -= 0.9F;
            this.rightHindLeg.rotationPointZ -= 0.9F;
            return;
        }
        boolean running = cat.isSprinting();
        float angle = swing * 0.6662F;
        this.leftHindLeg.rotateAngleX = MathHelper.cos(angle) * amount;
        this.rightHindLeg.rotateAngleX = MathHelper.cos(angle + (running ? 0.3F : PI)) * amount;
        this.leftFrontLeg.rotateAngleX = MathHelper.cos(angle + (running ? PI + 0.3F : PI)) * amount;
        this.rightFrontLeg.rotateAngleX = MathHelper.cos(angle + (running ? PI : 0.0F)) * amount;
    }
}
