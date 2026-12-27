package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.Locale;

/**
 * Controller glyph family used for prompts and bindings. Automatically detected from the connected device name, or
 * overridden manually in Gamepad Settings.
 */
public enum GamepadStyle {

    XBOX,
    PLAYSTATION,
    STEAM_DECK;

    /** Detects controller family from a GLFW / LWJGL / OS device name. */
    public static GamepadStyle detectFromName(String deviceName) {
        if (deviceName == null || deviceName.isEmpty()) return XBOX;
        String lower = deviceName.toLowerCase(Locale.ROOT);
        if (lower.contains("steam") || lower.contains("deck") || lower.contains("valve") || lower.contains("neptune")) {
            return STEAM_DECK;
        }
        if (lower.contains("xbox") || lower.contains("xinput") || lower.contains("microsoft")) {
            return XBOX;
        }
        if (lower.contains("playstation") || lower.contains("dualshock")
            || lower.contains("dualsense")
            || lower.contains("sony")
            || lower.contains("ps3")
            || lower.contains("ps4")
            || lower.contains("ps5")
            || lower.contains("wireless controller")) {
            return PLAYSTATION;
        }
        return XBOX;
    }

    /** Short glyph label for {@code button} in this controller family. */
    public String label(GamepadButton button) {
        if (button == null) return "";
        switch (button) {
            case SOUTH:
                return this == PLAYSTATION ? "✕" : "A";
            case EAST:
                return this == PLAYSTATION ? "○" : "B";
            case WEST:
                return this == PLAYSTATION ? "□" : "X";
            case NORTH:
                return this == PLAYSTATION ? "△" : "Y";
            case LB:
                return this == XBOX ? "LB" : "L1";
            case RB:
                return this == XBOX ? "RB" : "R1";
            case LT:
                return this == XBOX ? "LT" : "L2";
            case RT:
                return this == XBOX ? "RT" : "R2";
            case BACK:
                return this == PLAYSTATION ? "Share" : "View";
            case START:
                return this == PLAYSTATION ? "Options" : "Menu";
            case LS:
                return this == PLAYSTATION ? "L3" : "LS";
            case RS:
                return this == PLAYSTATION ? "R3" : "RS";
            case DPAD_UP:
                return "D-Up";
            case DPAD_DOWN:
                return "D-Down";
            case DPAD_LEFT:
                return "D-Left";
            case DPAD_RIGHT:
                return "D-Right";
            default:
                return button.name();
        }
    }

    /** Accent color (ARGB) for face buttons and shoulder prompts in this style. */
    public int accentColor(GamepadButton button) {
        if (button == null) return 0xFFE0E0E0;
        if (this == PLAYSTATION) {
            switch (button) {
                case SOUTH:
                    return 0xFF7AA7FF;
                case EAST:
                    return 0xFFFF7A7A;
                case WEST:
                    return 0xFFE88CE8;
                case NORTH:
                    return 0xFF6CE6B2;
                default:
                    return 0xFFD0D4DC;
            }
        }
        if (this == STEAM_DECK) {
            switch (button) {
                case SOUTH:
                case EAST:
                case WEST:
                case NORTH:
                    return 0xFF66C0F4;
                default:
                    return 0xFFD8DEE9;
            }
        }
        // Xbox classic colors
        switch (button) {
            case SOUTH:
                return 0xFF6BD96B;
            case EAST:
                return 0xFFE85D5D;
            case WEST:
                return 0xFF5D9CE8;
            case NORTH:
                return 0xFFF2C94C;
            default:
                return 0xFFDCDCDC;
        }
    }
}
