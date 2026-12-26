package com.marrybye.retromcrenewed.modules.nature.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;

/** HumanoidModel.ArmPose.SPYGLASS. */
final class SpyglassAnimation implements BipedAnimation {

    private static final float ARM_X = 1.9198622F;
    private static final float ANGLE = (float) (Math.PI / 12);

    @Override
    public void after(BipedPose pose) {
        if (!(pose.entity instanceof EntityPlayer player) || !ItemSpyglass.isScoping(player)) return;
        ModelBiped model = pose.model;
        // The pose of the second hand is that of the main one, seen in a mirror.
        boolean isLeft = ItemSpyglass.isInLeftHand(player) != Offhand.isActive(player);
        ModelRenderer arm = isLeft ? model.bipedLeftArm : model.bipedRightArm;
        float head = model.bipedHead.rotateAngleX;
        arm.rotateAngleX = MathHelper.clamp_float(head - ARM_X - (model.isSneak ? ANGLE : 0), -2.4F, 3.3F);
        arm.rotateAngleY = model.bipedHead.rotateAngleY + (isLeft ? ANGLE : -ANGLE);
        arm.rotateAngleZ = 0;
        pose.armsBusy = true;
    }
}
