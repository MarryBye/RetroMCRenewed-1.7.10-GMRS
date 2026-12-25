package com.marrybye.retromcrenewed.modules.combat.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** 26.4 HumanoidModel.poseBlockingArm: the arm with the shield turns inwards and follows the head within limits. */
public final class ShieldAnimation implements BipedAnimation {

    /** Arm pitch of a blocking arm without the head part. */
    private static final int BLOCKING = 3;
    private static final int HOLDING = 1;

    /** 1 for the right hand, 2 for the left one and 0 for a lowered shield. */
    private static int getShieldHand(BipedPose pose) {
        if (!(pose.entity instanceof EntityPlayer player)) return 0;
        int hand = ClientShieldRenderHandler.getRaisedShieldHand(player);
        // The pose of the second hand is that of the right one, which is mirrored afterwards.
        return hand == 2 && Offhand.isActive(player) ? 1 : hand;
    }

    @Override
    public void before(BipedPose pose) {
        ModelBiped model = pose.model;
        int hand = getShieldHand(pose);
        if (hand == 1) {
            model.heldItemRight = BLOCKING;
            model.heldItemLeft = Math.min(model.heldItemLeft, HOLDING);
        } else if (hand == 2) {
            model.heldItemLeft = BLOCKING;
            model.heldItemRight = Math.min(model.heldItemRight, HOLDING);
        }
    }

    @Override
    public void after(BipedPose pose) {
        ModelBiped model = pose.model;
        int hand = getShieldHand(pose);
        if (hand == 0 || model.aimedBow) return;
        ModelRenderer arm = hand == 1 ? model.bipedRightArm : model.bipedLeftArm;
        arm.rotateAngleX += MathHelper.clamp_float(model.bipedHead.rotateAngleX, -1.3962634F, 0.43633232F);
        arm.rotateAngleY += (hand == 1 ? -0.5235988F : 0.5235988F)
            + MathHelper.clamp_float(model.bipedHead.rotateAngleY, -0.5235988F, 0.5235988F);
    }
}
