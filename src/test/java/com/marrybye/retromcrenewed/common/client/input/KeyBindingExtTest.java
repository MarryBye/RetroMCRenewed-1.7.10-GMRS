package com.marrybye.retromcrenewed.common.client.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.lwjgl.input.Keyboard;

public class KeyBindingExtTest {

    @Test
    public void modifiersDoNotConflictWithPlainOrDifferentModifiers() {
        assertFalse(
            KeyBindingExt.conflicts(
                Keyboard.KEY_F,
                KeyModifier.NONE,
                KeyConflictContext.IN_GAME,
                Keyboard.KEY_F,
                KeyModifier.CONTROL,
                KeyConflictContext.IN_GAME));
        assertFalse(
            KeyBindingExt.conflicts(
                Keyboard.KEY_F,
                KeyModifier.CONTROL,
                KeyConflictContext.IN_GAME,
                Keyboard.KEY_F,
                KeyModifier.SHIFT,
                KeyConflictContext.IN_GAME));
        assertTrue(
            KeyBindingExt.conflicts(
                Keyboard.KEY_F,
                KeyModifier.CONTROL,
                KeyConflictContext.IN_GAME,
                Keyboard.KEY_F,
                KeyModifier.CONTROL,
                KeyConflictContext.IN_GAME));
    }

    @Test
    public void nonOverlappingContextsNeverConflict() {
        assertFalse(
            KeyBindingExt.conflicts(
                Keyboard.KEY_R,
                KeyModifier.NONE,
                KeyConflictContext.IN_GAME,
                Keyboard.KEY_R,
                KeyModifier.NONE,
                KeyConflictContext.GUI));
        assertTrue(
            KeyBindingExt.conflicts(
                Keyboard.KEY_R,
                KeyModifier.NONE,
                KeyConflictContext.UNIVERSAL,
                Keyboard.KEY_R,
                KeyModifier.NONE,
                KeyConflictContext.GUI));
        assertTrue(
            KeyBindingExt.conflicts(
                Keyboard.KEY_R,
                KeyModifier.NONE,
                KeyConflictContext.IN_GAME,
                Keyboard.KEY_R,
                KeyModifier.NONE,
                KeyConflictContext.UNIVERSAL));
    }

    @Test
    public void unboundKeysNeverConflict() {
        assertFalse(
            KeyBindingExt.conflicts(
                0,
                KeyModifier.NONE,
                KeyConflictContext.UNIVERSAL,
                0,
                KeyModifier.NONE,
                KeyConflictContext.UNIVERSAL));
    }

    @Test
    public void contextInferenceSeparatesGameplayAndGuiKeys() {
        assertEquals(KeyConflictContext.IN_GAME, KeyBindingExt.inferContext("key.forward", "key.categories.movement"));
        assertEquals(KeyConflictContext.IN_GAME, KeyBindingExt.inferContext("key.attack", "key.categories.gameplay"));
        assertEquals(
            KeyConflictContext.GUI,
            KeyBindingExt.inferContext("key.emi.view_recipes", "key.category.emi.emi"));
        assertEquals(
            KeyConflictContext.UNIVERSAL,
            KeyBindingExt.inferContext("key.inventory", "key.categories.inventory"));
    }

    @Test
    public void keyModifierFormattingAndParsingRoundTrip() {
        assertEquals("CTRL + F", KeyModifier.CONTROL.formatWithLabel("F"));
        assertEquals("SHIFT + X", KeyModifier.SHIFT.formatWithLabel("X"));
        assertEquals("ALT + R", KeyModifier.ALT.formatWithLabel("R"));
        assertEquals("F", KeyModifier.NONE.formatWithLabel("F"));

        assertEquals(KeyModifier.CONTROL, KeyModifier.parse("CTRL"));
        assertEquals(KeyModifier.CONTROL, KeyModifier.parse("control"));
        assertEquals(KeyModifier.SHIFT, KeyModifier.parse("shift"));
        assertEquals(KeyModifier.ALT, KeyModifier.parse("alt"));
        assertEquals(KeyModifier.NONE, KeyModifier.parse("unknown"));

        assertTrue(KeyModifier.isModifierKey(Keyboard.KEY_LCONTROL));
        assertTrue(KeyModifier.isModifierKey(Keyboard.KEY_RSHIFT));
        assertTrue(KeyModifier.isModifierKey(Keyboard.KEY_LMENU));
        assertFalse(KeyModifier.isModifierKey(Keyboard.KEY_F));
    }
}
