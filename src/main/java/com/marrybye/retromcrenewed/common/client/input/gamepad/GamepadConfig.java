package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Persistent configuration and rebindable action map for gamepad support ({@code config/retromcrenewed/gamepad.cfg}).
 */
public final class GamepadConfig {

    public static boolean enabled = true;
    /** Null = Auto-detect from device name; otherwise forces XBOX / PLAYSTATION / STEAM_DECK glyphs. */
    public static GamepadStyle styleOverride;
    public static float deadzone = 0.18F;
    public static float cameraSensitivity = 1.0F;
    public static float cursorSpeed = 1.0F;
    public static boolean invertY = false;
    public static boolean showPrompts = true;

    private static final Map<GamepadAction, GamepadBinding> BINDINGS = new EnumMap<>(GamepadAction.class);
    private static File configFile;

    static {
        resetBindingsToDefault();
    }

    private GamepadConfig() {}

    public static void resetBindingsToDefault() {
        for (GamepadAction action : GamepadAction.values()) {
            BINDINGS.put(action, action.defaultBinding());
        }
    }

    public static GamepadBinding binding(GamepadAction action) {
        return BINDINGS.getOrDefault(action, action.defaultBinding());
    }

    public static void setBinding(GamepadAction action, GamepadBinding binding) {
        if (action == null) return;
        BINDINGS.put(action, binding == null ? GamepadBinding.UNBOUND : binding);
        save();
    }

    public static boolean hasConflict(GamepadAction action) {
        GamepadBinding target = binding(action);
        if (target == null || target.isUnbound()) return false;
        for (GamepadAction other : GamepadAction.values()) {
            if (other != action && action.overlaps(other) && target.equals(binding(other))) return true;
        }
        return false;
    }

    public static void load(File configDir) {
        if (configDir == null) return;
        configFile = new File(new File(configDir, "retromcrenewed"), "gamepad.cfg");
        if (!configFile.isFile()) return;
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq)
                    .trim();
                String val = line.substring(eq + 1)
                    .trim();
                applyEntry(key, val);
            }
        } catch (IOException ignored) {
            // Keep defaults.
        }
    }

    private static void applyEntry(String key, String val) {
        if (key.equals("enabled")) enabled = Boolean.parseBoolean(val);
        else if (key.equals("invertY")) invertY = Boolean.parseBoolean(val);
        else if (key.equals("showPrompts")) showPrompts = Boolean.parseBoolean(val);
        else if (key.equals("deadzone")) deadzone = clamp(parseFloat(val, 0.18F), 0.05F, 0.5F);
        else if (key.equals("cameraSensitivity")) cameraSensitivity = clamp(parseFloat(val, 1.0F), 0.2F, 3.0F);
        else if (key.equals("cursorSpeed")) cursorSpeed = clamp(parseFloat(val, 1.0F), 0.3F, 2.5F);
        else if (key.equals("styleOverride")) {
            if (val.equalsIgnoreCase("AUTO") || val.isEmpty()) styleOverride = null;
            else {
                try {
                    styleOverride = GamepadStyle.valueOf(val.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException ignored) {
                    styleOverride = null;
                }
            }
        } else if (key.startsWith("bind.")) {
            try {
                GamepadAction action = GamepadAction.valueOf(key.substring(5));
                BINDINGS.put(action, GamepadBinding.parse(val));
            } catch (IllegalArgumentException ignored) {
                // Unknown action from another version.
            }
        }
    }

    public static void save() {
        if (configFile == null) return;
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        try (BufferedWriter w = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8))) {
            w.write("# RetroMC Renewed Gamepad Settings");
            w.newLine();
            w.write("enabled=" + enabled);
            w.newLine();
            w.write("styleOverride=" + (styleOverride == null ? "AUTO" : styleOverride.name()));
            w.newLine();
            w.write("deadzone=" + deadzone);
            w.newLine();
            w.write("cameraSensitivity=" + cameraSensitivity);
            w.newLine();
            w.write("cursorSpeed=" + cursorSpeed);
            w.newLine();
            w.write("invertY=" + invertY);
            w.newLine();
            w.write("showPrompts=" + showPrompts);
            w.newLine();
            for (GamepadAction action : GamepadAction.values()) {
                w.write("bind." + action.name() + "=" + binding(action).serialize());
                w.newLine();
            }
        } catch (IOException ignored) {
            // Ignore write errors.
        }
    }

    private static float parseFloat(String s, float fallback) {
        try {
            return Float.parseFloat(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
