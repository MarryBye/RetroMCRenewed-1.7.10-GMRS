package com.marrybye.retromcrenewed.common.client.input.gamepad;

/** Polls a physical or virtual gamepad into a {@link GamepadState} snapshot. */
public interface GamepadBackend {

    /** Polls the controller into {@code out}. Returns true if a controller is connected. */
    boolean poll(GamepadState out, float deadzone);
}
