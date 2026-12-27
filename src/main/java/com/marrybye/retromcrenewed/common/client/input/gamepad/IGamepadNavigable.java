package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.List;

/**
 * Implemented by custom screens (such as {@code MbConfigScreen} and {@code GamepadSettingsScreen}) to provide native
 * gamepad focus targets, section switching ({@code LB/RB}), scrolling, and back handling.
 */
public interface IGamepadNavigable {

    /** Returns all currently visible, reachable focusable elements on this screen. */
    List<FocusTarget> gamepadFocusTargets();

    /** Switches panel/section (e.g. {@code -1} = LB, {@code +1} = RB). Returns true if handled. */
    default boolean gamepadSwitchSection(int direction) {
        return false;
    }

    /** Whether LB and RB do something here. */
    default boolean gamepadHasSections() {
        return false;
    }

    /** Scrolls the list one step, up if delta is above 0. Returns false if it is at its end. */
    default boolean gamepadScroll(int delta) {
        return false;
    }

    /** Handles {@code B / ○} back action. Returns true if handled. */
    default boolean gamepadBack() {
        return false;
    }
}
