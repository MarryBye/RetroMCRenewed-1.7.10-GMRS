package com.marrybye.retromcrenewed.common.client.input;

import java.util.Locale;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;

/**
 * Keyboard modifier for key bindings (similar to Forge 1.12+/1.20+ KeyModifier), allowing combos such as
 * {@code CTRL + F}, {@code SHIFT + X}, or {@code ALT + R} in 1.7.10.
 */
public enum KeyModifier {

    NONE(""),
    CONTROL("CTRL"),
    SHIFT("SHIFT"),
    ALT("ALT");

    private static final String[] MOUSE_BUTTONS = { "left", "right", "middle" };

    private final String prefix;

    KeyModifier(String prefix) {
        this.prefix = prefix;
    }

    public String prefix() {
        return this.prefix;
    }

    /** Whether this modifier is currently held on the physical keyboard. */
    public boolean isActive() {
        switch (this) {
            case CONTROL:
                return isKeyDownSafe(Keyboard.KEY_LCONTROL) || isKeyDownSafe(Keyboard.KEY_RCONTROL);
            case SHIFT:
                return isKeyDownSafe(Keyboard.KEY_LSHIFT) || isKeyDownSafe(Keyboard.KEY_RSHIFT);
            case ALT:
                return isKeyDownSafe(Keyboard.KEY_LMENU) || isKeyDownSafe(Keyboard.KEY_RMENU);
            case NONE:
            default:
                return true;
        }
    }

    /** Whether {@code keyCode} itself is one of the modifier keys (Ctrl, Shift, Alt). */
    public static boolean isModifierKey(int keyCode) {
        return fromKeyCode(keyCode) != NONE;
    }

    /** Maps a modifier LWJGL key code to its {@link KeyModifier}, or {@link #NONE}. */
    public static KeyModifier fromKeyCode(int keyCode) {
        if (keyCode == Keyboard.KEY_LCONTROL || keyCode == Keyboard.KEY_RCONTROL) return CONTROL;
        if (keyCode == Keyboard.KEY_LSHIFT || keyCode == Keyboard.KEY_RSHIFT) return SHIFT;
        if (keyCode == Keyboard.KEY_LMENU || keyCode == Keyboard.KEY_RMENU) return ALT;
        return NONE;
    }

    /** Returns the highest-priority modifier currently held on the keyboard, or {@link #NONE}. */
    public static KeyModifier activeModifier() {
        if (CONTROL.isActive()) return CONTROL;
        if (ALT.isActive()) return ALT;
        if (SHIFT.isActive()) return SHIFT;
        return NONE;
    }

    /** Formats a modifier + LWJGL key code into a display label (e.g. {@code CTRL + F}). */
    public String format(int keyCode) {
        return formatWithLabel(getKeyName(keyCode));
    }

    /** The game only knows "Button 1" for the mouse, and "LMENU" for Alt. */
    public static String getKeyName(int keyCode) {
        if (keyCode == Keyboard.KEY_LMENU) return ALT.prefix;
        if (keyCode == Keyboard.KEY_LSHIFT) return SHIFT.prefix;
        if (keyCode == Keyboard.KEY_LCONTROL) return CONTROL.prefix;
        int button = keyCode + 100;
        return button >= 0 && button < MOUSE_BUTTONS.length
            ? StatCollector.translateToLocal("retromcrenewed.key.mouse." + MOUSE_BUTTONS[button])
            : GameSettings.getKeyDisplayString(keyCode);
    }

    /** Pure string formatter (usable in unit tests without LWJGL/Minecraft). */
    public String formatWithLabel(String keyLabel) {
        if (this == NONE || keyLabel == null || keyLabel.isEmpty()) return keyLabel == null ? "" : keyLabel;
        return this.prefix + " + " + keyLabel;
    }

    public static KeyModifier parse(String raw) {
        if (raw == null) return NONE;
        String norm = raw.trim()
            .toUpperCase(Locale.ROOT);
        for (KeyModifier m : values()) {
            if (m.name()
                .equals(norm) || m.prefix.equals(norm)) return m;
        }
        return NONE;
    }

    private static boolean isKeyDownSafe(int keyCode) {
        try {
            return Keyboard.isCreated() && Keyboard.isKeyDown(keyCode);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
