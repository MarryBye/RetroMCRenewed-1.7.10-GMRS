package com.marrybye.retromcrenewed.modules.village.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.modules.village.client.render.illager.ModelIllager;
import com.marrybye.retromcrenewed.modules.village.item.CrossbowShooting;
import com.marrybye.retromcrenewed.modules.village.item.ItemCrossbow;

/** Arms of a player who draws or holds a loaded crossbow. */
public final class CrossbowAnimation implements BipedAnimation {

    @Override
    public void after(BipedPose pose) {
        if (!(pose.entity instanceof EntityPlayer player)) return;
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemCrossbow)) return;
        ModelBiped model = pose.model;
        if (CrossbowShooting.isCharged(held)) {
            ModelIllager.poseCrossbowHold(model.bipedRightArm, model.bipedLeftArm, model.bipedHead);
        } else if (player.isUsingItem()) {
            float progress = (float) player.getItemInUseDuration() / CrossbowShooting.getChargeDuration(held);
            ModelIllager.poseCrossbowCharge(model.bipedRightArm, model.bipedLeftArm, progress);
        }
    }
}
