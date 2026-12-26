package com.marrybye.retromcrenewed.modules.pale.client;

import net.minecraft.entity.EntityLivingBase;

import com.marrybye.retromcrenewed.common.client.model.Keyframes;
import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.modules.pale.entity.EntityCreaking;

/** CreakingModel of 26.4. */
final class CreakingModel extends PartModel {

    CreakingModel() {
        super("creaking");
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        EntityCreaking creaking = (EntityCreaking) entity;
        float partial = getPartialTicks();
        this.part("head").rotateAngleX = pitch;
        this.part("head").rotateAngleY = yaw;
        // KeyframeAnimation.applyWalk(swing, amount, 1, 1)
        if (creaking.canMove()) CreakingAnimations.WALK.apply(this.parts, swing * 0.05F, Math.min(amount, 1));
        this.play(CreakingAnimations.ATTACK, creaking.getAttackTime(partial));
        this.play(CreakingAnimations.INVULNERABLE, creaking.getInvulnerableTime(partial));
        this.play(CreakingAnimations.DEATH, creaking.getTearingTime(partial));
    }

    private void play(Keyframes animation, float seconds) {
        if (seconds >= 0) animation.apply(this.parts, seconds, 1);
    }
}
