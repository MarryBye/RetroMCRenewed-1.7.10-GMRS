package com.marrybye.retromcrenewed.modules.spears.client;

import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.animation.Ease;
import com.marrybye.retromcrenewed.modules.spears.SpearStats;

/** SpearAnimations of 26.4: how a spear lies in the hand while it is used. */
final class SpearPose {

    private static final float RADIANS = (float) Math.PI / 180;
    private static final float FORWARD = 0.38F;
    private static final float DEPTH = 0.125F;

    private final float raise;
    private final float raiseStart;
    private final float raiseMiddle;
    private final float raiseEnd;
    private final float sway;
    private final float lower;
    private final float raiseBack;
    private final float swayIntensity;
    private final float swaySlow;
    private final float swayFast;

    /** UseParams.fromKineticWeapon. */
    SpearPose(SpearStats stats, float time) {
        int swayed = stats.dismountTime + stats.delay;
        int lowered = stats.knockbackTime + stats.delay;
        int raisedBack = stats.damageTime + stats.delay;
        this.raise = Ease.progress(time, 0, stats.delay);
        this.raiseStart = Ease.progress(this.raise, 0, 0.5F);
        this.raiseMiddle = Ease.progress(this.raise, 0.5F, 0.8F);
        this.raiseEnd = Ease.progress(this.raise, 0.8F, 1);
        this.sway = Ease.progress(time, swayed - 20, swayed);
        this.lower = Ease.outCubic(Ease.inOutElastic(Ease.progress(time - 20, lowered - 40, lowered)));
        this.raiseBack = Ease.progress(time, raisedBack - 5, raisedBack);
        this.swayIntensity = 2 * Ease.outCirc(this.sway) - 2 * Ease.inCirc(this.raiseBack);
        this.swaySlow = MathHelper.sin(time * 19 * RADIANS) * this.swayIntensity;
        this.swayFast = MathHelper.sin(time * 30 * RADIANS) * this.swayIntensity;
    }

    /** Turns of the right arm that are added to its pose: x, y and z in radians. */
    float[] getArm() {
        return new float[] {
            RADIANS * (-40 * this.raiseStart + 30 * this.raiseMiddle
                - 20 * this.raiseEnd
                + 20 * this.lower
                + 10 * this.raiseBack
                + 0.6F * this.swaySlow * this.swayIntensity),
            -RADIANS * this.swayFast * this.swayIntensity, -RADIANS * this.swaySlow * this.swayIntensity * 0.5F };
    }

    private static void rotateAround(float angle, float axisX, float axisY, float x, float y, float z) {
        GL11.glTranslatef(x, y, z);
        GL11.glRotatef(angle, axisX, axisY, 0);
        GL11.glTranslatef(-x, -y, -z);
    }

    private static float hitFeedback(float ticks) {
        return 0.4F * (Ease.outQuart(Ease.progress(ticks, 1, 3)) - Ease.inOutSine(Ease.progress(ticks, 3, 10)));
    }

    /** thirdPersonUseItem. */
    void applyThirdPerson(float swing, float ticksSinceHit) {
        float attack = Ease.inQuad(Ease.progress(swing, 0.05F, 0.2F));
        float retract = Ease.inOutExpo(Ease.progress(swing, 0.4F, 1));
        float raised = 1 - Ease.outBack(1 - this.raise);
        float hit = hitFeedback(ticksSinceHit);
        GL11.glTranslatef(0, -hit * 0.4F, -FORWARD * (raised - this.raiseBack) + hit);
        rotateAround(-70 * (this.raise - this.raiseBack) + 40 * (attack - retract), 1, 0, 0, -0.03125F, DEPTH);
        rotateAround(90 * (this.raise - this.sway + 3 * retract + attack), 0, 1, 0, 0, DEPTH);
    }

    /** firstPersonUse. */
    void applyFirstPerson(float ticksSinceHit) {
        GL11.glTranslatef(
            this.raise * 0.15F - this.raiseEnd * 0.05F - this.sway * 0.1F + this.swaySlow * 0.005F,
            this.raise * -0.075F + this.raiseMiddle * 0.075F + this.swayFast * 0.01F,
            this.raiseStart * 0.05F - this.raiseEnd * 0.05F + this.swaySlow * 0.005F);
        rotateAround(
            -65 * Ease.inOutBack(this.raise) - 35 * this.lower + 100 * this.raiseBack - 0.5F * this.swayFast,
            1,
            0,
            0,
            0.1F,
            0);
        rotateAround(
            90 * Ease.progress(this.raise, 0.5F, 0.55F) - 90 * this.sway - 2 * this.swaySlow,
            0,
            1,
            0.15F,
            0,
            0);
        GL11.glTranslatef(0, -hitFeedback(ticksSinceHit), 0);
    }

    /** thirdPersonAttackHand: what a stab adds to the arm. */
    static float getStab(float swing) {
        float prepare = Ease.inOutSine(Ease.progress(swing, 0, 0.05F));
        float attack = Ease.inQuad(Ease.progress(swing, 0.05F, 0.2F));
        float retract = Ease.inOutExpo(Ease.progress(swing, 0.4F, 1));
        return (90 * prepare - 120 * attack + 30 * retract) * RADIANS;
    }

    /** thirdPersonAttackItem. */
    static void applyThirdPersonStab(float swing) {
        if (swing <= 0) return;
        float share = Ease.inQuad(Ease.progress(swing, 0.05F, 0.2F)) - Ease.inOutExpo(Ease.progress(swing, 0.4F, 1));
        rotateAround(-70 * share, 1, 0, 0, -DEPTH, DEPTH);
        GL11.glTranslatef(0, FORWARD * share, 0);
    }

    /** firstPersonAttack. */
    static void applyFirstPersonStab(float swing) {
        float start = Ease.inOutSine(Ease.progress(swing, 0, 0.05F));
        float middle = Ease.outBack(Ease.progress(swing, 0.05F, 0.2F));
        float end = Ease.inOutExpo(Ease.progress(swing, 0.4F, 1));
        GL11.glTranslatef(0.1F * (start - middle), -0.075F * (start - end), 0.65F * (start - middle));
        GL11.glRotatef(-70 * (start - end), 1, 0, 0);
        GL11.glTranslatef(0, 0, -0.25F * (end - middle));
    }
}
