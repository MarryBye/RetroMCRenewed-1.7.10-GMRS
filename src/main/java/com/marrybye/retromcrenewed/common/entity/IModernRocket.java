package com.marrybye.retromcrenewed.common.entity;

import net.minecraft.entity.EntityLivingBase;

/** What a firework rocket has learned since 1.7.10; every {@code EntityFireworkRocket} is one. */
public interface IModernRocket {

    void rocket$setOwner(EntityLivingBase owner);

    /** Flies along with someone and pushes them while they glide. */
    void rocket$attachTo(EntityLivingBase target);

    /** Flies straight on instead of rising. */
    void rocket$shoot(double x, double y, double z, float power, float inaccuracy);

    /** Attached ones are not seen. */
    boolean rocket$isAttached();
}
