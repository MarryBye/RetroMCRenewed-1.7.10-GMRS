package com.marrybye.retromcrenewed.modules.carry.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.modules.carry.Carrier;

/** Both arms reach below the block. */
final class CarryPose implements BipedAnimation {

    private static final float FORWARD = -0.95F;
    /** With the bent body of a sneaking player. */
    private static final float SNEAKING = -0.55F;
    private static final float INWARD = 0.1F;

    /** While the arms of the first person are drawn, which are placed by themselves. */
    static boolean isOff;

    @Override
    public void before(BipedPose pose) {
        if (!isCarrying(pose)) return;
        pose.model.heldItemLeft = pose.model.heldItemRight = 0;
        pose.model.aimedBow = false;
    }

    @Override
    public void after(BipedPose pose) {
        if (!isCarrying(pose)) return;
        ModelBiped model = pose.model;
        pose(model.bipedRightArm, model.isSneak, -1);
        pose(model.bipedLeftArm, model.isSneak, 1);
        pose.armsBusy = true;
    }

    private static boolean isCarrying(BipedPose pose) {
        return !isOff && pose.entity instanceof EntityPlayer player && Carrier.isCarrying(player);
    }

    private static void pose(ModelRenderer arm, boolean isSneaking, int side) {
        arm.rotateAngleX = isSneaking ? SNEAKING : FORWARD;
        arm.rotateAngleY = side * INWARD;
        arm.rotateAngleZ = 0;
    }
}
