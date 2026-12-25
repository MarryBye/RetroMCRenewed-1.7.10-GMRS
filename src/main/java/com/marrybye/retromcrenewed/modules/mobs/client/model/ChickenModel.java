package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** {@code ChickenModel} of 26.4: chicks and the fluffy chicken of cold places. */
public class ChickenModel extends PartModel {

    private final AnimatedPart rightLeg = part("right_leg");
    private final AnimatedPart leftLeg = part("left_leg");
    private final AnimatedPart rightWing = part("right_wing");
    private final AnimatedPart leftWing = part("left_wing");
    /** Chicks have no neck. */
    private final AnimatedPart head = this.parts.get("head");

    public ChickenModel(String name) {
        super(name);
    }

    /** @param flap the renderer of 1.7.10 passes the angle of the wings instead of the age */
    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float flap, float yaw, float pitch) {
        if (this.head != null) {
            this.head.rotateAngleX = pitch;
            this.head.rotateAngleY = yaw;
        }
        this.rightLeg.rotateAngleX = MathHelper.cos(swing * 0.6662F) * 1.4F * amount;
        this.leftLeg.rotateAngleX = MathHelper.cos(swing * 0.6662F + (float) Math.PI) * 1.4F * amount;
        this.rightWing.rotateAngleZ = flap;
        this.leftWing.rotateAngleZ = -flap;
    }
}
