package com.marrybye.retromcrenewed.common.client.input.gamepad;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Buttons for slots, which mean something else in the world. */
public class SlotActionsTest {

    @Before
    @After
    public void reset() {
        InputModeManager.resetForTest();
        GamepadConfig.enabled = true;
        GamepadConfig.resetBindingsToDefault();
    }

    @Test
    public void defaultsDoNotCollide() {
        for (GamepadAction action : GamepadAction.values()) {
            assertFalse(action.name(), GamepadConfig.hasConflict(action));
            assertFalse(
                action.name(),
                action.defaultBinding()
                    .isUnbound());
        }
    }

    @Test
    public void onlyActionsOfTheSamePlaceCollide() {
        assertEquals(
            GamepadConfig.binding(GamepadAction.SWAP_OFFHAND),
            GamepadConfig.binding(GamepadAction.QUICK_MOVE));
        assertFalse(GamepadAction.SWAP_OFFHAND.overlaps(GamepadAction.QUICK_MOVE));
        assertTrue(GamepadAction.SORT.overlaps(GamepadAction.QUICK_MOVE));
    }

    /** A combination takes the button from the plain action, but only in the same place. */
    @Test
    public void combinationsComeFirst() {
        VirtualGamepadBackend pad = InputModeManager.virtualGamepad();
        GamepadState state = InputModeManager.state();
        pad.connect("Xbox Wireless Controller");
        pad.setButton(GamepadButton.LT, true);
        pad.setButton(GamepadButton.WEST, true);
        InputModeManager.poll();
        assertTrue(GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.MOVE_PAST_BAGS));
        assertFalse(GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.QUICK_MOVE));
        assertTrue(GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.SWAP_OFFHAND));
    }

    @Test
    public void promptsShowEveryButtonOfACombination() {
        assertArrayEquals(
            new GamepadButton[] { GamepadButton.LT, GamepadButton.WEST },
            GamepadAction.MOVE_PAST_BAGS.defaultBinding()
                .buttons());
        assertEquals(0, GamepadBinding.UNBOUND.buttons().length);
    }
}
