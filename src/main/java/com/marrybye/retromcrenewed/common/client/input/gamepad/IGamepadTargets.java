package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.List;

/** A screen that is used with the mouse like those of the game, but whose elements are no buttons of the game. */
public interface IGamepadTargets {

    void addGamepadTargets(List<FocusTarget> targets);

    /** There is nothing more in this direction: scrolls, or moves what is shown. Returns false if it cannot. */
    default boolean gamepadMove(int dx, int dy) {
        return false;
    }

    /** Returns false if the screen has to be closed. */
    default boolean gamepadBack() {
        return false;
    }

    /** The key of the text for what the right mouse button does. Null if it does nothing. */
    default String getGamepadRightPrompt() {
        return null;
    }

    /** The key of the text for {@link #gamepadQuickAction}. Null if there is none. */
    default String getGamepadQuickPrompt() {
        return null;
    }

    /** What the button that moves items in other screens does here, at the mouse. */
    default void gamepadQuickAction(int x, int y) {}
}
