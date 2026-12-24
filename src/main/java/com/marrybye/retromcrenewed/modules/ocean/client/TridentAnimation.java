package com.marrybye.retromcrenewed.modules.ocean.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.modules.ocean.OceanItems;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityDrowned;

/** Exact Minecraft 26.4 HumanoidModel.ArmPose.THROW_TRIDENT: the right arm raises the trident over the shoulder. */
public final class TridentAnimation implements BipedAnimation {

    @Override
    public void after(BipedPose pose) {
        if (!isThrowing(pose.entity)) return;
        pose.armsBusy = true;
        ModelBiped model = pose.model;
        float walkArmX = MathHelper.cos(pose.limbSwing * 0.6662F + (float) Math.PI) * 2.0F
            * pose.limbSwingAmount
            * 0.5F;
        model.bipedRightArm.rotateAngleX = walkArmX * 0.5F - (float) Math.PI;
        model.bipedRightArm.rotateAngleY = 0.0F;
        model.bipedRightArm.rotateAngleZ = MathHelper.cos(pose.age * 0.09F) * 0.05F + 0.05F;
        model.bipedRightArm.rotateAngleX += MathHelper.sin(pose.age * 0.067F) * 0.05F;
        if (model.isSneak) {
            model.bipedRightArm.rotateAngleX += 0.4F;
        }
    }

    private static boolean isThrowing(Entity entity) {
        if (entity instanceof EntityPlayer player) {
            ItemStack held = player.getItemInUseCount() > 0 ? player.getHeldItem() : null;
            return held != null && held.getItem() == OceanItems.trident;
        }
        return entity instanceof EntityDrowned drowned && drowned.isChargingTrident();
    }
}
