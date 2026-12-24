package com.marrybye.retromcrenewed.modules.ocean.entity;

/** A kind of zombie that turns into an ordinary one under water instead of a {@link EntityDrowned}. */
public interface IDrowningZombie {

    boolean convertsInWater();

    String getConversionSound();
}
