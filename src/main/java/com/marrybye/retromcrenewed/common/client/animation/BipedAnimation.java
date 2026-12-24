package com.marrybye.retromcrenewed.common.client.animation;

/**
 * A pose of players and other mobs with a {@code ModelBiped}, including their armour. It has to check itself whether it
 * applies to the entity. Everything it does not set keeps the vanilla pose.
 */
public interface BipedAnimation {

    /** Before the game poses the model: for the flags of the model, such as the held items. */
    default void before(BipedPose pose) {}

    /** The arms and legs follow the walk, but the swing of an attack is still to come. */
    default void beforeSwing(BipedPose pose) {}

    /** The vanilla pose is ready. */
    default void after(BipedPose pose) {}
}
