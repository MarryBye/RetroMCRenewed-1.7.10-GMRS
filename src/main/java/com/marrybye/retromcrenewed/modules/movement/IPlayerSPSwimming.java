package com.marrybye.retromcrenewed.modules.movement;

public interface IPlayerSPSwimming {

    boolean isActuallySneaking();

    boolean isForcedDown();

    boolean isUsingSwimmingAnimation();

    boolean isUsingSwimmingAnimation(float moveForward, float moveStrafe);

    boolean canSwim();

    boolean isMovingForward(float moveForward, float moveStrafe);

}
