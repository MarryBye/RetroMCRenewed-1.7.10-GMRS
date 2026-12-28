package com.marrybye.retromcrenewed.common.ui.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class ChoiceAndKeyTest {

    private static final IKeyReader<String> READER = new IKeyReader<String>() {

        @Override
        public String readKey(int keyCode, int held) {
            return "key " + keyCode + " " + held;
        }

        @Override
        public String readMouse(int button, int held) {
            return "mouse " + button + " " + held;
        }

        @Override
        public String readNothing() {
            return "";
        }
    };

    private final String[] saved = { "b" };

    @Test
    public void choicesGoRoundAndAreOnlySavedWhenApplied() {
        MbChoiceEntry<String> entry = new MbChoiceEntry<>(
            "",
            "",
            () -> this.saved[0],
            value -> this.saved[0] = value,
            "a",
            Arrays.asList("a", "b", "c"),
            value -> "<" + value + ">");
        entry.toggle();
        assertEquals("<c>", entry.valueText());
        assertTrue(entry.isDirty());
        entry.toggle();
        assertEquals("<a>", entry.valueText());
        assertEquals("b", this.saved[0]);
        entry.apply();
        assertEquals("a", this.saved[0]);
        assertFalse(entry.isDirty());
    }

    @Test
    public void keysCanBeChangedClearedAndReverted() {
        MbKeyEntry<String> entry = new MbKeyEntry<>(
            "",
            "",
            () -> this.saved[0],
            value -> this.saved[0] = value,
            "a",
            READER,
            value -> value);
        entry.setKey(30, IKeyReader.CONTROL);
        assertEquals("key 30 1", entry.valueText());
        entry.setMouse(1, IKeyReader.SHIFT);
        assertEquals("mouse 1 4", entry.valueText());
        entry.clear();
        assertEquals("", entry.valueText());
        entry.revert();
        assertFalse(entry.isDirty());
        entry.resetToDefault();
        entry.apply();
        assertEquals("a", this.saved[0]);
    }
}
