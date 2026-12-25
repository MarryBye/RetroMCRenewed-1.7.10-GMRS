package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** {@code BatModel} of 26.4. */
public class BatModel extends PartModel {

    private static final float TICKS = 20.0F;
    /** {@code RenderBat} of 1.7.10 lets a bat bob by itself and hangs it lower, in pixels. */
    private static final float OLD_BOB = 1.6F;

    private final AnimatedPart root = part("root");
    private final AnimatedPart head = part("head");

    public BatModel() {
        super("bat");
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        boolean resting = ((EntityBat) entity).getIsBatHanging();
        this.root.rotationPointY += resting ? -OLD_BOB : MathHelper.cos(age * 0.3F) * OLD_BOB;
        if (resting) this.head.rotateAngleY = yaw;
        (resting ? BatAnimations.RESTING : BatAnimations.FLYING).apply(this.parts, age / TICKS, 1.0F);
    }
}
