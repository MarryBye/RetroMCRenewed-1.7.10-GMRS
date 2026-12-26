package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.Keyframes;
import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityArmadillo;

/** ArmadilloModel of 26.4 and its children AdultArmadilloModel and BabyArmadilloModel. */
final class ArmadilloModel extends PartModel {

    private static final float RADIANS = (float) Math.PI / 180.0F;

    private final Keyframes walk;
    private final Keyframes rollOut;
    private final Keyframes rollUp;
    private final Keyframes peek;

    ArmadilloModel(boolean isBaby) {
        super(isBaby ? "armadillo_baby" : "armadillo");
        this.walk = isBaby ? ArmadilloAnimations.BABY_WALK : ArmadilloAnimations.WALK;
        this.rollOut = isBaby ? ArmadilloAnimations.BABY_ROLL_OUT : ArmadilloAnimations.ROLL_OUT;
        this.rollUp = isBaby ? ArmadilloAnimations.BABY_ROLL_UP : ArmadilloAnimations.ROLL_UP;
        this.peek = isBaby ? ArmadilloAnimations.BABY_PEEK : ArmadilloAnimations.PEEK;
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        EntityArmadillo armadillo = (EntityArmadillo) entity;
        float partial = getPartialTicks();
        boolean isInShell = armadillo.isInShell();
        this.part("body").skipDraw = isInShell;
        this.part("left_hind_leg").showModel = !isInShell;
        this.part("right_hind_leg").showModel = !isInShell;
        this.part("tail").showModel = !isInShell;
        this.part("cube").showModel = isInShell;
        if (!isInShell) {
            this.part("head").rotateAngleX = MathHelper.clamp_float(pitch, -22.5F * RADIANS, 25 * RADIANS);
            this.part("head").rotateAngleY = MathHelper.clamp_float(yaw, -32.5F * RADIANS, 32.5F * RADIANS);
            // KeyframeAnimation.applyWalk(swing, amount, 16.5, 2.5)
            this.walk.apply(this.parts, swing * 0.05F * 16.5F, Math.min(amount * 2.5F, 1));
        }
        switch (armadillo.getState()) {
            case ROLLING -> this.rollUp.apply(this.parts, armadillo.getStateTime(partial), 1);
            case SCARED -> this.peek.apply(this.parts, armadillo.getPeekTime(partial), 1);
            case UNROLLING -> this.rollOut.apply(this.parts, armadillo.getStateTime(partial), 1);
            default -> {}
        }
    }
}
