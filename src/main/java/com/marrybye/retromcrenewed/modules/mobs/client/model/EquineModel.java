package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.PartModel;

/**
 * {@code AbstractEquineModel}, {@code DonkeyModel} and {@code EquineSaddleModel} of 26.4, also for armour and saddles.
 */
public class EquineModel extends PartModel {

    private static final float PI = (float) Math.PI;
    private static final float MAX_YAW = PI / 9.0F;

    protected final AnimatedPart headParts = part("head_parts");
    protected final AnimatedPart body = part("body");
    protected final AnimatedPart leftHindLeg = part("left_hind_leg");
    protected final AnimatedPart rightHindLeg = part("right_hind_leg");
    protected final AnimatedPart leftFrontLeg = part("left_front_leg");
    protected final AnimatedPart rightFrontLeg = part("right_front_leg");
    protected final AnimatedPart tail = part("tail");

    /** How a rearing horse holds its front legs. */
    protected float standingY = 12.0F;
    protected float standingZ = 4.0F;
    protected float standingAngle = -PI / 3.0F;
    protected float hindStandingAngle = PI / 12.0F;
    protected float tailAngle;

    public EquineModel(String name) {
        super(name);
    }

    protected void moveHead(float eating, float standing) {
        this.headParts.rotationPointY += lerp(eating, lerp(standing, 0.0F, -8.0F), 7.0F);
        this.headParts.rotationPointZ = lerp(standing, this.headParts.rotationPointZ, -4.0F);
    }

    protected static float lerp(float part, float from, float to) {
        return from + part * (to - from);
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        EntityHorse horse = (EntityHorse) entity;
        float partial = getPartialTicks();
        float eating = horse.getGrassEatingAmount(partial);
        float standing = horse.getRearingAmount(partial);
        float falling = 1.0F - standing;
        float turn = MathHelper.clamp_float(yaw, -MAX_YAW, MAX_YAW);
        float nod = amount > 0.2F ? pitch + MathHelper.cos(swing * 0.8F) * 0.15F * amount : pitch;
        this.headParts.rotateAngleX = getHeadAngle(horse, nod, age, eating, standing, 2.1816616F);
        this.headParts.rotateAngleY = (standing + 1.0F - Math.max(standing, eating)) * turn;
        moveHead(eating, standing);
        this.body.rotateAngleX = lerp(standing, this.body.rotateAngleX, -PI / 4.0F);

        float step = MathHelper.cos((horse.isInWater() ? 0.2F : 1.0F) * swing * 0.6662F + PI);
        float frontStep = step * 0.8F * amount * falling;
        float hindStep = step * 0.5F * amount * falling;
        float kick = MathHelper.cos(age * 0.6F + PI);
        this.leftFrontLeg.rotationPointY -= this.standingY * standing;
        this.leftFrontLeg.rotationPointZ += this.standingZ * standing;
        this.rightFrontLeg.rotationPointY = this.leftFrontLeg.rotationPointY;
        this.rightFrontLeg.rotationPointZ = this.leftFrontLeg.rotationPointZ;
        this.leftHindLeg.rotateAngleX = this.hindStandingAngle * standing - hindStep;
        this.rightHindLeg.rotateAngleX = this.hindStandingAngle * standing + hindStep;
        this.leftFrontLeg.rotateAngleX = (this.standingAngle + kick) * standing + frontStep;
        this.rightFrontLeg.rotateAngleX = (this.standingAngle - kick) * standing - frontStep;

        float size = horse.isChild() ? 0.5F : 1.0F;
        this.tail.rotateAngleX = this.tailAngle + PI / 6.0F + amount * 0.75F;
        this.tail.rotationPointY += amount * size;
        this.tail.rotationPointZ += amount * 2.0F * size;
        this.tail.rotateAngleY = horse.field_110278_bp > 0 ? MathHelper.cos(age * 0.7F) : 0.0F;
        show("left_chest", horse.isChested());
        show("right_chest", horse.isChested());
        show("left_saddle_line", horse.riddenByEntity != null);
        show("right_saddle_line", horse.riddenByEntity != null);
    }

    protected static float getHeadAngle(EntityHorse horse, float pitch, float age, float eating, float standing,
        float eatingAngle) {
        float chewing = MathHelper.sin(age) * 0.05F;
        return standing * (PI / 12.0F + pitch) + eating * (eatingAngle + chewing)
            + (1.0F - Math.max(standing, eating))
                * (PI / 6.0F + pitch + horse.func_110201_q(getPartialTicks()) * chewing);
    }

    private void show(String name, boolean visible) {
        AnimatedPart part = this.parts.get(name);
        if (part != null) part.showModel = visible;
    }

    /** {@code BabyHorseModel}. */
    public static class Foal extends EquineModel {

        public Foal(String name) {
            super(name);
            this.standingY = 4.0F;
            this.standingZ = 0.0F;
            this.tailAngle = -PI / 2.0F;
        }

        @Override
        protected void moveHead(float eating, float standing) {
            this.headParts.rotationPointY += lerp(eating, lerp(standing, 0.0F, -2.0F), 2.0F);
            this.headParts.rotationPointZ = lerp(standing, this.headParts.rotationPointZ, -4.0F);
        }
    }

    /** {@code BabyDonkeyModel}. */
    public static class DonkeyFoal extends EquineModel {

        public DonkeyFoal(String name) {
            super(name);
            this.standingY = 1.0F;
            this.standingZ = 0.5F;
            this.standingAngle = 0.0F;
            this.hindStandingAngle = PI / 3.0F;
            this.tailAngle = -PI / 4.0F;
        }

        @Override
        protected void moveHead(float eating, float standing) {
            this.headParts.rotationPointY = lerp(eating, this.headParts.rotationPointY, -1.2F);
            this.headParts.rotationPointZ = lerp(standing, this.headParts.rotationPointZ, -3.6F);
        }

        /** It always looks ahead. */
        @Override
        protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
            super.pose(entity, swing, amount, age, yaw, pitch);
            EntityHorse horse = (EntityHorse) entity;
            float eating = horse.getGrassEatingAmount(getPartialTicks());
            float standing = horse.getRearingAmount(getPartialTicks());
            this.headParts.rotateAngleX = getHeadAngle(horse, -PI / 6.0F, age, eating, standing, PI / 2.0F);
            this.leftHindLeg.rotationPointY = lerp(standing, this.leftHindLeg.rotationPointY, -0.3F);
            this.rightHindLeg.rotationPointY = lerp(standing, this.leftHindLeg.rotationPointY, -0.3F);
        }
    }
}
