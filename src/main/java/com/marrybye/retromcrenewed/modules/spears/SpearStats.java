package com.marrybye.retromcrenewed.modules.spears;

/**
 * Item.Properties.spear of 26.4. Times are given in seconds, as there, and kept in ticks; speeds are blocks a second.
 */
public final class SpearStats {

    private static final float TICKS = 20;

    public final float attackDuration;
    public final float damageMultiplier;
    /** Until the spear is lowered. The other times count from then on. */
    public final int delay;
    public final int dismountTime;
    public final float dismountSpeed;
    public final int knockbackTime;
    public final float knockbackSpeed;
    public final int damageTime;
    public final float damageSpeed;

    SpearStats(float attackDuration, float damageMultiplier, float delay, float dismountTime, float dismountSpeed,
        float knockbackTime, float knockbackSpeed, float damageTime, float damageSpeed) {
        this.attackDuration = attackDuration;
        this.damageMultiplier = damageMultiplier;
        this.delay = (int) (delay * TICKS);
        this.dismountTime = (int) (dismountTime * TICKS);
        this.dismountSpeed = dismountSpeed;
        this.knockbackTime = (int) (knockbackTime * TICKS);
        this.knockbackSpeed = knockbackSpeed;
        this.damageTime = (int) (damageTime * TICKS);
        this.damageSpeed = damageSpeed;
    }

    public int getSwingTicks() {
        return (int) (this.attackDuration * TICKS);
    }

    /** How long a charge can do damage. */
    public int getChargeTicks() {
        return this.delay + this.damageTime;
    }

    boolean dismounts(int ticks, double speed, double factor) {
        return ticks <= this.dismountTime && speed >= this.dismountSpeed * factor;
    }

    boolean knocksBack(int ticks, double speed, double factor) {
        return ticks <= this.knockbackTime && speed >= this.knockbackSpeed * factor;
    }

    boolean hurts(int ticks, double relativeSpeed, double factor) {
        return ticks <= this.damageTime && relativeSpeed >= this.damageSpeed * factor;
    }
}
