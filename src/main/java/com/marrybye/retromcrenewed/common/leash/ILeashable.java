package com.marrybye.retromcrenewed.common.leash;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

/**
 * What is special about the leash of one of our own mobs. Those without this interface are leashed like a cow, those of
 * 1.7.10 are in {@link Leashes}.
 */
public interface ILeashable {

    default boolean canBeLeashed() {
        return true;
    }

    /** From this distance on the leash pulls. */
    default double getElasticDistance() {
        return 6;
    }

    /** At this distance the leash breaks. */
    default double getSnapDistance() {
        return 12;
    }

    default boolean staysNearHolder() {
        return true;
    }

    default void onLeashPull() {}

    /** Something is on a leash that this holds. Called every tick. */
    default void onHolding(Entity leashed) {}

    /** Where the leash is tied, in the direction in which the mob looks, or null for the neck. */
    default Vec3 getLeashOffset(float partialTicks) {
        return null;
    }

    /** The places of four leashes, or null if there is only one. A holder needs them as well. */
    default FourLeashes getFourLeashes() {
        return null;
    }

    default FourLeashes getFourLeashesAsHolder() {
        return null;
    }
}
