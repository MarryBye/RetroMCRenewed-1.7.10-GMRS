package com.marrybye.retromcrenewed.modules.spears.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;

/** The arm with a spear: it is always held up, as ArmPose.SPEAR of 26.4. */
public final class SpearAnimation implements BipedAnimation {

    private static final float RADIANS = (float) Math.PI / 180;
    private static final float HOLD = -(float) Math.PI / 2 + 0.8F;
    private static final float LYING = 0.9599311F;
    private static final float SNEAK = 0.4F;

    @Override
    public void after(BipedPose pose) {
        if (pose.entity instanceof EntityPlayer player && pose(pose.model, player, pose.age)) pose.armsBusy = true;
    }

    /** For models that pose their arms once more after {@link ModelBiped}. */
    public static void poseMob(ModelBiped model, Entity entity, float limbSwing, float limbSwingAmount, float age) {
        if (!(entity instanceof EntityLivingBase living) || !pose(model, living, age)) return;
        model.bipedLeftArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * limbSwingAmount
            - MathHelper.sin(age * 0.067F) * 0.05F;
        model.bipedLeftArm.rotateAngleY = 0;
        model.bipedLeftArm.rotateAngleZ = -MathHelper.cos(age * 0.09F) * 0.05F - 0.05F;
    }

    private static boolean pose(ModelBiped model, EntityLivingBase entity, float age) {
        ItemSpear spear = ItemSpear.of(entity.getHeldItem());
        if (spear == null) return false;
        float x = HOLD + model.bipedHead.rotateAngleX;
        float y = -0.1F + model.bipedHead.rotateAngleY;
        float z = 0;
        float partialTicks = age - entity.ticksExisted;
        if (entity instanceof IPlayerResizeable body && (body.isGliding() || body.getSwimAnimation(partialTicks) > 0))
            x -= LYING;
        x = MathHelper.clamp_float(x, -120 * RADIANS, 30 * RADIANS);
        y = MathHelper.clamp_float(y, -60 * RADIANS, 60 * RADIANS);
        float ticks = SpearUse.getTicks(entity, partialTicks);
        if (ticks > 0) {
            float[] used = new SpearPose(spear.stats, ticks).getArm();
            x += used[0];
            y += used[1];
            z += used[2];
        }
        float swing = model.onGround;
        if (swing > 0 && Offhand.isSwinging(entity) == isLeft(entity)) {
            x += SpearPose.getStab(swing);
            // Only the body turns, not the arms with it.
            model.bipedLeftArm.rotateAngleX -= model.bipedBody.rotateAngleY;
            model.bipedLeftArm.rotateAngleY -= model.bipedBody.rotateAngleY;
        }
        if (model.isSneak) x += SNEAK;
        model.bipedRightArm.rotateAngleX = x + MathHelper.sin(age * 0.067F) * 0.05F;
        model.bipedRightArm.rotateAngleY = y;
        model.bipedRightArm.rotateAngleZ = z + MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
        return true;
    }

    private static boolean isLeft(EntityLivingBase entity) {
        return entity instanceof EntityPlayer player && Offhand.isActive(player);
    }
}
