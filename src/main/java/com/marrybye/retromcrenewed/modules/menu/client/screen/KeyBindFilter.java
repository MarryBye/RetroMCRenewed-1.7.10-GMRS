package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;

/**
 * Controlling-style filtering and conflict reporting for key bindings. Supports plain text (matches name, category or
 * key), {@code ^category} to match only the category, and {@code @key} to match only the bound key display name.
 */
public final class KeyBindFilter {

    public enum Mode {
        ALL,
        CONFLICTS,
        UNBOUND
    }

    private KeyBindFilter() {}

    /** Pure string matcher for unit tests and live UI filtering. */
    public static boolean matches(String query, Mode mode, String name, String category, String keyName, int keyCode,
        boolean hasConflict) {
        if (mode == Mode.CONFLICTS && !hasConflict) return false;
        if (mode == Mode.UNBOUND && keyCode != 0) return false;
        if (query == null) return true;
        String trimmed = query.trim()
            .toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) return true;
        if (trimmed.startsWith("^")) {
            String wanted = trimmed.substring(1)
                .trim();
            return wanted.isEmpty() || contains(category, wanted);
        }
        if (trimmed.startsWith("@")) {
            String wanted = trimmed.substring(1)
                .trim();
            return wanted.isEmpty() || contains(keyName, wanted);
        }
        return contains(name, trimmed) || contains(category, trimmed) || contains(keyName, trimmed);
    }

    public static boolean matches(String query, Mode mode, KeyBinding key, KeyBinding[] all) {
        String name = I18n.format(key.getKeyDescription());
        String category = I18n.format(key.getKeyCategory());
        String keyName = KeyBindingExt.displayName(key);
        return matches(query, mode, name, category, keyName, key.getKeyCode(), hasConflict(key, all));
    }

    /** True when another key binding genuinely conflicts (same key, same modifier, overlapping context). */
    public static boolean hasConflict(KeyBinding key, KeyBinding[] all) {
        if (key == null || key.getKeyCode() == 0 || all == null) return false;
        for (KeyBinding other : all) {
            if (KeyBindingExt.conflicts(key, other)) return true;
        }
        return false;
    }

    /** All other key bindings that genuinely conflict with {@code key}. */
    public static List<KeyBinding> conflictsOf(KeyBinding key, KeyBinding[] all) {
        List<KeyBinding> result = new ArrayList<>();
        if (key == null || key.getKeyCode() == 0 || all == null) return result;
        for (KeyBinding other : all) {
            if (KeyBindingExt.conflicts(key, other)) result.add(other);
        }
        return result;
    }

    /** Localized tooltip listing every conflicting key binding and its category, or null if there are no conflicts. */
    public static String conflictTooltip(KeyBinding key, KeyBinding[] all) {
        List<KeyBinding> conflicts = conflictsOf(key, all);
        if (conflicts.isEmpty()) return null;
        StringBuilder out = new StringBuilder();
        out.append(EnumChatFormatting.RED)
            .append(ScreenAddon.text("controls.conflictsWith"));
        for (KeyBinding other : conflicts) {
            out.append('\n')
                .append(EnumChatFormatting.WHITE)
                .append("• ")
                .append(I18n.format(other.getKeyDescription()))
                .append(EnumChatFormatting.GRAY)
                .append(" (")
                .append(I18n.format(other.getKeyCategory()))
                .append(')');
        }
        return out.toString();
    }

    private static boolean contains(String haystack, String needle) {
        return haystack != null && haystack.toLowerCase(Locale.ROOT)
            .contains(needle);
    }
}
