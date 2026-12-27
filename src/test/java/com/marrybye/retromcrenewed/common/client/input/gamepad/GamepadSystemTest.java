package com.marrybye.retromcrenewed.common.client.input.gamepad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class GamepadSystemTest {

    @Before
    public void setUp() {
        InputModeManager.resetForTest();
        GamepadConfig.enabled = true;
        GamepadConfig.styleOverride = null;
        GamepadConfig.deadzone = 0.18F;
        GamepadConfig.resetBindingsToDefault();
    }

    @After
    public void tearDown() {
        InputModeManager.resetForTest();
    }

    @Test
    public void detectsXboxPlayStationAndSteamDeckStyles() {
        assertEquals(GamepadStyle.XBOX, GamepadStyle.detectFromName("Xbox Wireless Controller"));
        assertEquals(GamepadStyle.PLAYSTATION, GamepadStyle.detectFromName("DualSense Wireless Controller"));
        assertEquals(
            GamepadStyle.PLAYSTATION,
            GamepadStyle.detectFromName("Sony Interactive Entertainment Wireless Controller"));
        assertEquals(GamepadStyle.STEAM_DECK, GamepadStyle.detectFromName("Steam Deck Controller"));
        assertEquals(GamepadStyle.STEAM_DECK, GamepadStyle.detectFromName("Valve Software Neptune"));

        assertEquals("A", GamepadStyle.XBOX.label(GamepadButton.SOUTH));
        assertEquals("LB", GamepadStyle.XBOX.label(GamepadButton.LB));
        assertEquals("✕", GamepadStyle.PLAYSTATION.label(GamepadButton.SOUTH));
        assertEquals("L1", GamepadStyle.PLAYSTATION.label(GamepadButton.LB));
        assertEquals("A", GamepadStyle.STEAM_DECK.label(GamepadButton.SOUTH));
        assertEquals("L1", GamepadStyle.STEAM_DECK.label(GamepadButton.LB));
    }

    @Test
    public void autoSwitchesBetweenGamepadAndKeyboardMouse() {
        VirtualGamepadBackend pad = InputModeManager.virtualGamepad();
        pad.connect("Steam Deck Controller");
        InputModeManager.poll();
        assertEquals(InputModeManager.Mode.KEYBOARD_MOUSE, InputModeManager.mode());
        assertEquals(GamepadStyle.STEAM_DECK, InputModeManager.activeStyle());

        // Press a gamepad button -> switches immediately to GAMEPAD mode
        pad.setButton(GamepadButton.SOUTH, true);
        InputModeManager.poll();
        assertTrue(InputModeManager.isGamepadMode());
        assertTrue(
            InputModeManager.state()
                .justPressed(GamepadButton.SOUTH));

        // Release and move mouse -> switches immediately back to KEYBOARD_MOUSE
        pad.setButton(GamepadButton.SOUTH, false);
        InputModeManager.poll();
        InputModeManager.onMousePosition(100, 100);
        InputModeManager.onMousePosition(112, 100);
        assertFalse(InputModeManager.isGamepadMode());
        assertEquals(InputModeManager.Mode.KEYBOARD_MOUSE, InputModeManager.mode());

        // Move left stick beyond deadzone -> switches back to GAMEPAD
        pad.setLeftStick(0.8F, 0.0F);
        InputModeManager.poll();
        assertTrue(InputModeManager.isGamepadMode());

        // Press keyboard key -> switches to KEYBOARD_MOUSE
        InputModeManager.onKeyboardOrMouseAction();
        assertFalse(InputModeManager.isGamepadMode());

        // Disconnect -> never stays stuck in GAMEPAD mode
        pad.disconnect();
        InputModeManager.poll();
        assertFalse(InputModeManager.isGamepadMode());
    }

    @Test
    public void triggerChordsShadowPlainBindingsAndRoundTrip() {
        GamepadBinding chord = GamepadBinding.chord(GamepadModifier.LT, GamepadButton.BACK);
        assertEquals("LT+BACK", chord.serialize());
        assertEquals(chord, GamepadBinding.parse("LT+BACK"));
        assertEquals("LT + View", chord.format(GamepadStyle.XBOX));
        assertEquals("L2 + Share", chord.format(GamepadStyle.PLAYSTATION));
        assertEquals("L2 + View", chord.format(GamepadStyle.STEAM_DECK));

        VirtualGamepadBackend pad = InputModeManager.virtualGamepad();
        pad.connect("DualSense Wireless Controller");
        pad.setButton(GamepadButton.LT, true);
        pad.setButton(GamepadButton.BACK, true);
        InputModeManager.poll();

        GamepadState state = InputModeManager.state();
        assertTrue(GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.SCREENSHOT));
        // Plain BACK (PLAYER_LIST) must be shadowed while LT + BACK chord is active
        assertFalse(GamepadGameplayHandler.isActionDown(state, GamepadAction.PLAYER_LIST));
    }

    @Test
    public void radialDeadzoneFiltersDriftAndScalesSmoothly() {
        assertEquals(0.0F, GamepadState.applyDeadzone(0.10F, 0.18F), 0.0001F);
        assertEquals(0.0F, GamepadState.applyDeadzone(-0.18F, 0.18F), 0.0001F);
        assertEquals(1.0F, GamepadState.applyDeadzone(1.0F, 0.18F), 0.0001F);
        assertEquals(-1.0F, GamepadState.applyDeadzone(-1.0F, 0.18F), 0.0001F);
        float mid = GamepadState.applyDeadzone(0.59F, 0.18F);
        assertTrue("Mid stick should rescale smoothly: " + mid, mid > 0.49F && mid < 0.51F);
    }

    @Test
    public void spatialFocusNavigationReachesEveryControlInTwoColumnGrid() {
        FocusTarget a = new FocusTarget("a", 10, 10, 100, 20, null);
        FocusTarget b = new FocusTarget("b", 130, 10, 100, 20, null);
        FocusTarget c = new FocusTarget("c", 10, 40, 100, 20, null);
        FocusTarget d = new FocusTarget("d", 130, 40, 100, 20, null);
        FocusTarget done = new FocusTarget("done", 70, 80, 100, 20, null);
        List<FocusTarget> all = Arrays.asList(a, b, c, d, done);

        assertEquals(b, FocusTarget.findNext(a, 1, 0, all));
        assertEquals(c, FocusTarget.findNext(a, 0, 1, all));
        assertEquals(d, FocusTarget.findNext(b, 0, 1, all));
        assertEquals(done, FocusTarget.findNext(c, 0, 1, all));
        assertEquals(a, FocusTarget.findNext(c, 0, -1, all));
        assertEquals(c, FocusTarget.findNext(d, -1, 0, all));

        // Verify all 5 targets are mutually reachable via 4-way D-pad BFS from 'a'
        Set<String> visited = new HashSet<>();
        java.util.ArrayDeque<FocusTarget> queue = new java.util.ArrayDeque<>();
        queue.add(a);
        visited.add(a.id);
        int[][] dirs = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        while (!queue.isEmpty()) {
            FocusTarget cur = queue.poll();
            for (int[] dir : dirs) {
                FocusTarget next = FocusTarget.findNext(cur, dir[0], dir[1], all);
                assertNotNull(next);
                if (visited.add(next.id)) queue.add(next);
            }
        }
        assertEquals(all.size(), visited.size());
    }
}
