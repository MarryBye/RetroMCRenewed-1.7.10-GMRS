package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.Keyframes;
import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;

/** CamelModel of 26.4 and its children AdultCamelModel, BabyCamelModel and CamelSaddleModel. */
final class CamelModel extends PartModel {

    private static final float RADIANS = (float) Math.PI / 180.0F;

    private final Keyframes walk;
    private final Keyframes sit;
    private final Keyframes sitPose;
    private final Keyframes standUp;
    private final Keyframes idle;
    private final Keyframes dash;
    private final boolean isSaddle;

    CamelModel(String name) {
        super(name);
        boolean isBaby = name.endsWith("baby");
        this.isSaddle = name.endsWith("saddle");
        this.walk = isBaby ? CamelAnimations.BABY_WALK : CamelAnimations.WALK;
        this.sit = isBaby ? CamelAnimations.BABY_SIT : CamelAnimations.SIT;
        this.sitPose = isBaby ? CamelAnimations.BABY_SIT_POSE : CamelAnimations.SIT_POSE;
        this.standUp = isBaby ? CamelAnimations.BABY_STAND_UP : CamelAnimations.STAND_UP;
        this.idle = isBaby ? CamelAnimations.BABY_IDLE : CamelAnimations.IDLE;
        this.dash = isBaby ? CamelAnimations.BABY_DASH : CamelAnimations.DASH;
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        EntityCamel camel = (EntityCamel) entity;
        float partial = getPartialTicks();
        pitch = MathHelper.clamp_float(pitch, -25 * RADIANS, 45 * RADIANS);
        float cooldown = camel.getDashCooldown() - partial;
        if (cooldown > 0) pitch = MathHelper
            .clamp_float(pitch + 45 * RADIANS * cooldown / EntityCamel.DASH_COOLDOWN, -25 * RADIANS, 70 * RADIANS);
        this.part("head").rotateAngleY = MathHelper.clamp_float(yaw, -30 * RADIANS, 30 * RADIANS);
        this.part("head").rotateAngleX = pitch;
        // KeyframeAnimation.applyWalk(swing, amount, 2, 2.5)
        this.walk.apply(this.parts, swing * 0.1F, Math.min(amount * 2.5F, 1));
        this.play(this.sit, camel.getSitDownTime(partial));
        this.play(this.sitPose, camel.getSitTime(partial));
        this.play(this.standUp, camel.getStandUpTime(partial));
        this.play(this.idle, camel.getIdleTime(partial));
        this.play(this.dash, camel.getDashTime(partial));
        if (this.isSaddle) this.part("reins").showModel = camel.riddenByEntity != null;
    }

    private void play(Keyframes animation, float seconds) {
        if (seconds >= 0) animation.apply(this.parts, seconds, 1);
    }
}
