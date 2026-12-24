package com.marrybye.retromcrenewed.modules.movement.client.model;

public interface IModelBipedSwimming {

    void setSwimAnimation(float swimAnimation);

    /** From 0 for an upright player to 1 for one that lies in the water. */
    float getSwimAnimation();

}
