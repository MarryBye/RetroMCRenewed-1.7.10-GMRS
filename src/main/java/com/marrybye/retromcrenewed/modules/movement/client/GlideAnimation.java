package com.marrybye.retromcrenewed.modules.movement.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.modules.movement.Gliding;

/** HumanoidModel of 26.4 for a gliding player: the head looks ahead and the limbs trail behind. */
final class GlideAnimation implements BipedAnimation {

    private static final float HEAD = -(float) Math.PI / 4;

    @Override
    public void beforeSwing(BipedPose pose) {
        if (!isGliding(pose)) return;
        Entity entity = pose.entity;
        double x = entity.posX - entity.prevPosX;
        double y = entity.posY - entity.prevPosY;
        double z = entity.posZ - entity.prevPosZ;
        float speed = (float) (x * x + y * y + z * z) / 0.2F;
        speed = Math.max(1, speed * speed * speed);
        ModelBiped model = pose.model;
        model.bipedRightArm.rotateAngleX /= speed;
        model.bipedLeftArm.rotateAngleX /= speed;
        model.bipedRightLeg.rotateAngleX /= speed;
        model.bipedLeftLeg.rotateAngleX /= speed;
    }

    @Override
    public void after(BipedPose pose) {
        if (!isGliding(pose)) return;
        pose.model.bipedHead.rotateAngleX = HEAD;
        pose.model.bipedHeadwear.rotateAngleX = HEAD;
    }

    private static boolean isGliding(BipedPose pose) {
        return pose.entity instanceof EntityPlayer player && Gliding.isGliding(player);
    }
}
