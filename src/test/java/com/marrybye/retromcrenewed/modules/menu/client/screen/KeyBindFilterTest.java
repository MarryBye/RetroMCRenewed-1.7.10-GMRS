package com.marrybye.retromcrenewed.modules.menu.client.screen;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import net.minecraft.client.settings.KeyBinding;

import org.junit.Test;

public class KeyBindFilterTest {

    @Test
    public void plainQueryMatchesNameCategoryOrKey() {
        assertTrue(KeyBindFilter.matches("jump", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
        assertTrue(KeyBindFilter.matches("move", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
        assertTrue(KeyBindFilter.matches("space", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
        assertFalse(KeyBindFilter.matches("attack", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
    }

    @Test
    public void categoryPrefixMatchesOnlyCategory() {
        assertTrue(KeyBindFilter.matches("^move", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
        assertFalse(KeyBindFilter.matches("^jump", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
    }

    @Test
    public void keyPrefixMatchesOnlyBoundKey() {
        assertTrue(KeyBindFilter.matches("@space", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
        assertFalse(KeyBindFilter.matches("@jump", KeyBindFilter.Mode.ALL, "Jump", "Movement", "SPACE", 57, false));
    }

    @Test
    public void modeFiltersConflictsAndUnbound() {
        assertTrue(KeyBindFilter.matches("", KeyBindFilter.Mode.CONFLICTS, "Jump", "Movement", "SPACE", 57, true));
        assertFalse(KeyBindFilter.matches("", KeyBindFilter.Mode.CONFLICTS, "Jump", "Movement", "SPACE", 57, false));
        assertTrue(KeyBindFilter.matches("", KeyBindFilter.Mode.UNBOUND, "Drop", "Inventory", "NONE", 0, false));
        assertFalse(KeyBindFilter.matches("", KeyBindFilter.Mode.UNBOUND, "Jump", "Movement", "SPACE", 57, false));
    }

    @Test
    public void conflictsOfFindsAllSharedNonZeroKeyCodes() {
        KeyBinding a = new KeyBinding("key.a", 19, "cat.one");
        KeyBinding b = new KeyBinding("key.b", 19, "cat.two");
        KeyBinding c = new KeyBinding("key.c", 20, "cat.one");
        KeyBinding d = new KeyBinding("key.d", 0, "cat.one");
        KeyBinding e = new KeyBinding("key.e", 0, "cat.two");
        KeyBinding[] all = { a, b, c, d, e };

        assertTrue(KeyBindFilter.hasConflict(a, all));
        List<KeyBinding> conflicts = KeyBindFilter.conflictsOf(a, all);
        assertEquals(1, conflicts.size());
        assertEquals(b, conflicts.get(0));

        assertFalse(KeyBindFilter.hasConflict(c, all));
        assertFalse("Unbound keys must not conflict", KeyBindFilter.hasConflict(d, all));
    }
}
