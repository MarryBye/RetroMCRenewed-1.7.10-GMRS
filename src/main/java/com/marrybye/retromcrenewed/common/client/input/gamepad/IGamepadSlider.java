package com.marrybye.retromcrenewed.common.client.input.gamepad;

/** A button that left and right move while it has the focus. */
public interface IGamepadSlider {

    /**
     * @param direction -1 or 1
     * @param repeats   how often it has moved since the direction is held
     */
    void gamepadStep(int direction, int repeats);

    /** The button that presses others. */
    void gamepadPress();
}
