package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** {@code QuadrupedModel} of 26.4: cows and pigs of every age and climate. */
public class QuadrupedModel extends PartModel {

    public final AnimatedPart head = part("head");
    protected final AnimatedPart rightHindLeg = part("right_hind_leg");
    protected final AnimatedPart leftHindLeg = part("left_hind_leg");
    protected final AnimatedPart rightFrontLeg = part("right_front_leg");
    protected final AnimatedPart leftFrontLeg = part("left_front_leg");

    public QuadrupedModel(String name) {
        super(name);
    }

    protected final void walk(float swing, float amount) {
        float step = MathHelper.cos(swing * 0.6662F) * 1.4F * amount;
        float other = MathHelper.cos(swing * 0.6662F + (float) Math.PI) * 1.4F * amount;
        this.rightHindLeg.rotateAngleX = step;
        this.leftHindLeg.rotateAngleX = other;
        this.rightFrontLeg.rotateAngleX = other;
        this.leftFrontLeg.rotateAngleX = step;
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        this.head.rotateAngleX = pitch;
        this.head.rotateAngleY = yaw;
        walk(swing, amount);
    }
}
