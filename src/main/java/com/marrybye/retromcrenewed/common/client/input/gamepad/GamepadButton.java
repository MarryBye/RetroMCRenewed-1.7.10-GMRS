package com.marrybye.retromcrenewed.common.client.input.gamepad;

/** Standard 16-button gamepad layout shared across Xbox, PlayStation and Steam Deck controllers. */
public enum GamepadButton {

    SOUTH,
    EAST,
    WEST,
    NORTH,
    LB,
    RB,
    LT,
    RT,
    BACK,
    START,
    LS,
    RS,
    DPAD_UP,
    DPAD_DOWN,
    DPAD_LEFT,
    DPAD_RIGHT;

    public static final int COUNT = values().length;
}
