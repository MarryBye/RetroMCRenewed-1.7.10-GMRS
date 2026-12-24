package com.marrybye.retromcrenewed.modules.movement.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;

/**
 * Exact Minecraft 26.4 HumanoidModel.setupAnim crouch offsets. 1.7.10 only lowered the head by 1 pixel and raised
 * the legs by 3 pixels while leaving the body and arms standing; the modern model lowers the head by 4.2 pixels,
 * the body and arms by 3.2 pixels and keeps the legs attached at the standing height. Together with the -0.125
 * block render offset from AvatarRenderer#getRenderOffset this brings the crouched head under a 1.5 block gap.
 */
public final class CrouchAnimation implements BipedAnimation {

    @Override
    public void after(BipedPose pose) {
        if (!(pose.entity instanceof EntityPlayer)) return;
        ModelBiped model = pose.model;
        if (model.isSneak) {
            model.bipedHead.rotationPointY = 4.2F;
            if (model.bipedHeadwear != null) model.bipedHeadwear.rotationPointY = 4.2F;
            model.bipedBody.rotationPointY = 3.2F;
            model.bipedRightArm.rotationPointY = 5.2F;
            model.bipedLeftArm.rotationPointY = 5.2F;
            model.bipedRightLeg.rotationPointY = 12.0F;
            model.bipedLeftLeg.rotationPointY = 12.0F;
        } else {
            model.bipedHead.rotationPointY = 0.0F;
            if (model.bipedHeadwear != null) model.bipedHeadwear.rotationPointY = 0.0F;
            model.bipedBody.rotationPointY = 0.0F;
            model.bipedRightArm.rotationPointY = 2.0F;
            model.bipedLeftArm.rotationPointY = 2.0F;
            model.bipedRightLeg.rotationPointY = 12.0F;
            model.bipedLeftLeg.rotationPointY = 12.0F;
        }
    }
}
