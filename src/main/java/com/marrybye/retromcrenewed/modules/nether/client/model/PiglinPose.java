package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.modules.nether.entity.EntityAbstractPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.village.client.render.illager.ModelIllager;
import com.marrybye.retromcrenewed.modules.village.item.CrossbowShooting;

/** PiglinModel.setupAnim of 26.4, for the mob and its armour. */
public final class PiglinPose {

    private static final float PI = (float) Math.PI;

    private PiglinPose() {}

    static void apply(ModelBiped model, Entity entity, float age) {
        // The dance moves parts that nothing else puts back.
        model.bipedHead.rotationPointX = 0;
        model.bipedHead.rotationPointY = 0;
        model.bipedBody.rotationPointY = 0;
        model.bipedRightArm.rotationPointY = 2;
        model.bipedLeftArm.rotationPointY = 2;
        if (entity instanceof EntityPigZombie) {
            poseZombie(model, age);
            return;
        }
        if (!(entity instanceof EntityAbstractPiglin piglin)) return;
        switch (piglin.getArmPose()) {
            case DANCING:
                dance(model, age / 60);
                break;
            case ATTACKING:
                if (model.onGround > 0) swingDown(model, age);
                else model.bipedRightArm.rotateAngleX = -1.8F;
                break;
            case CROSSBOW_HOLD:
                ModelIllager.poseCrossbowHold(model.bipedRightArm, model.bipedLeftArm, model.bipedHead);
                break;
            case CROSSBOW_CHARGE:
                float partial = age - piglin.ticksExisted;
                float duration = CrossbowShooting.getChargeDuration(piglin.getHeldItem());
                ModelIllager.poseCrossbowCharge(
                    model.bipedRightArm,
                    model.bipedLeftArm,
                    (((EntityPiglin) piglin).getChargeTicks() + partial) / duration);
                break;
            case ADMIRING:
                model.bipedHead.rotateAngleX = 0.5F;
                model.bipedHead.rotateAngleY = 0;
                model.bipedLeftArm.rotateAngleY = 0.5F;
                model.bipedLeftArm.rotateAngleX = -0.9F;
                break;
            default:
                break;
        }
    }

    private static void dance(ModelBiped model, float time) {
        float fast = MathHelper.sin(time * 40);
        model.bipedHead.rotationPointX = MathHelper.sin(time * 10);
        model.bipedHead.rotationPointY = fast + 0.4F;
        model.bipedRightArm.rotateAngleZ = PI / 180 * (70 + MathHelper.cos(time * 40) * 10);
        model.bipedLeftArm.rotateAngleZ = -model.bipedRightArm.rotateAngleZ;
        model.bipedRightArm.rotationPointY += fast * 0.5F - 0.5F;
        model.bipedLeftArm.rotationPointY += fast * 0.5F + 0.5F;
        model.bipedBody.rotationPointY = fast * 0.35F;
    }

    /** AnimationUtils.swingWeaponDown. */
    private static void swingDown(ModelBiped model, float age) {
        float progress = model.onGround;
        float swing = MathHelper.sin(progress * PI);
        float ease = MathHelper.sin((1 - (1 - progress) * (1 - progress)) * PI);
        model.bipedRightArm.rotateAngleX = -1.8849558F + MathHelper.cos(age * 0.09F) * 0.15F
            + swing * 2.2F
            - ease * 0.4F;
        model.bipedLeftArm.rotateAngleX = MathHelper.cos(age * 0.19F) * 0.5F + swing * 1.2F - ease * 0.4F;
        model.bipedRightArm.rotateAngleY = PI / 20;
        model.bipedLeftArm.rotateAngleY = -PI / 20;
        model.bipedRightArm.rotateAngleZ = 0;
        model.bipedLeftArm.rotateAngleZ = 0;
        bob(model, age);
    }

    private static void bob(ModelBiped model, float age) {
        float z = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
        float x = MathHelper.sin(age * 0.067F) * 0.05F;
        model.bipedRightArm.rotateAngleZ += z;
        model.bipedLeftArm.rotateAngleZ -= z;
        model.bipedRightArm.rotateAngleX += x;
        model.bipedLeftArm.rotateAngleX -= x;
    }

    /** AnimationUtils.animateZombieArms. */
    private static void poseZombie(ModelBiped model, float age) {
        float progress = Math.max(model.onGround, 0);
        float swing = MathHelper.sin(progress * PI);
        float ease = MathHelper.sin((1 - (1 - progress) * (1 - progress)) * PI);
        float x = -PI / 2.25F + swing * 1.2F - ease * 0.4F;
        float y = 0.1F - swing * 0.6F;
        model.bipedRightArm.rotateAngleX = model.bipedLeftArm.rotateAngleX = x;
        model.bipedRightArm.rotateAngleY = -y;
        model.bipedLeftArm.rotateAngleY = y;
        model.bipedRightArm.rotateAngleZ = model.bipedLeftArm.rotateAngleZ = 0;
        bob(model, age);
    }

    static void moveEars(ModelRenderer right, ModelRenderer left, Entity entity, float age) {
        if (!(entity instanceof EntityAbstractPiglin piglin)
            || piglin.getArmPose() != EntityAbstractPiglin.ArmPose.DANCING) return;
        float time = age / 60;
        right.rotateAngleZ = PI / 6 + PI / 180 * MathHelper.sin(time * 30) * 10;
        left.rotateAngleZ = -PI / 6 - PI / 180 * MathHelper.cos(time * 30) * 10;
    }

    /** The armour of 1.7.10 in the pose of the mob. */
    public static final class Armor extends ModelBiped {

        public Armor(float size) {
            super(size);
        }

        @Override
        public void setRotationAngles(float swing, float amount, float age, float yaw, float pitch, float scale,
            Entity entity) {
            super.setRotationAngles(swing, amount, age, yaw, pitch, scale, entity);
            apply(this, entity, age);
        }
    }
}
