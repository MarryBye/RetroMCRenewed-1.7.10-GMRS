package com.marrybye.retromcrenewed.modules.movement.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.modules.movement.MovementConfig;

/** The hand of a player who eats or drinks goes to the mouth. */
public final class EatingAnimation implements BipedAnimation {

    @Override
    public void beforeSwing(BipedPose pose) {
        if (!MovementConfig.eatingAnimation || !(pose.entity instanceof EntityPlayer player)) return;
        if (player.getHeldItem() == null || player.getItemInUseCount() <= 0) return;
        ModelBiped model = pose.model;
        ItemStack stack = player.getHeldItem();
        if (stack != null
            && (stack.getItemUseAction() == EnumAction.eat || stack.getItemUseAction() == EnumAction.drink)) {
            float partialTicks = (float) (pose.age - Math.floor(pose.age));
            float animationCount = player.getItemInUseCount() - partialTicks + 1.0F;
            int useDuration = Math.max(1, stack.getMaxItemUseDuration());
            float useRatio = animationCount / (float) useDuration;
            float f = 1.0F - (float) Math.pow(useRatio, 27.0D);
            if (useRatio < 0.8F) {
                f += MathHelper.abs(MathHelper.cos(animationCount / 4.0F * (float) Math.PI) * 0.1F);
            }

            // Animate only the right (holding) arm like 1.13+ HumanoidModel.ArmPose.ITEM.
            model.bipedRightArm.rotateAngleX = f
                * (model.bipedRightArm.rotateAngleX * 0.5F - ((float) Math.PI * 4.0F / 10.0F));
            model.bipedRightArm.rotateAngleY = f * (float) Math.PI / 6F * (-1.0F);
        }
    }
}
