package com.marrybye.retromcrenewed.common.client.input;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * NonConflictKeys + KeyModifier runtime registry and persistence.
 * <ul>
 * <li>Replaces vanilla's single-entry {@code KeyBinding.hash} lookup with a multi-map so multiple bindings can share
 * one physical key (different modifiers, different {@link KeyConflictContext}, or compatible same-context
 * actions).</li>
 * <li>When a modified combo like {@code CTRL + F} matches, it takes priority over unmodified {@code F}.</li>
 * <li>Persists modifiers in {@code config/retromcrenewed/controls.cfg} without touching vanilla
 * {@code options.txt}.</li>
 * </ul>
 */
public final class KeyBindingExt {

    /** Implemented by {@code KeyBindingMixin} so we can update press state cleanly without reflection. */
    public interface Access {

        void common$setPressed(boolean pressed);

        void common$incrementPressTime();
    }

    private static final Map<String, KeyModifier> MODIFIERS = new HashMap<>();
    private static final Map<String, KeyConflictContext> CONTEXTS = new HashMap<>();
    private static final Map<Integer, List<KeyBinding>> BY_KEY = new HashMap<>();
    private static final Map<String, KeyBinding> BY_NAME = new HashMap<>();
    private static File configFile;

    private KeyBindingExt() {}

    /** Loads persisted key modifiers from {@code <configDir>/retromcrenewed/controls.cfg}. */
    public static void load(File configDir) {
        if (configDir == null) return;
        File dir = new File(configDir, "retromcrenewed");
        configFile = new File(dir, "controls.cfg");
        if (!configFile.isFile()) return;
        MODIFIERS.clear();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String keyDesc = line.substring(0, eq)
                    .trim();
                KeyModifier mod = KeyModifier.parse(line.substring(eq + 1));
                if (mod != KeyModifier.NONE) MODIFIERS.put(keyDesc, mod);
            }
        } catch (IOException ignored) {
            // Keep defaults if unreadable.
        }
    }

    /** Saves all non-NONE key modifiers to {@code controls.cfg}. */
    public static void save() {
        if (configFile == null) return;
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        try (BufferedWriter writer = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8))) {
            writer.write("# RetroMC Renewed key binding modifiers (CONTROL, SHIFT, ALT)");
            writer.newLine();
            List<String> keys = new ArrayList<>(MODIFIERS.keySet());
            Collections.sort(keys);
            for (String key : keys) {
                KeyModifier mod = MODIFIERS.get(key);
                if (mod != null && mod != KeyModifier.NONE) {
                    writer.write(key + "=" + mod.name());
                    writer.newLine();
                }
            }
        } catch (IOException ignored) {
            // Ignore write errors on read-only FS.
        }
    }

    public static KeyModifier getModifier(KeyBinding key) {
        if (key == null) return KeyModifier.NONE;
        return MODIFIERS.getOrDefault(key.getKeyDescription(), KeyModifier.NONE);
    }

    public static void setModifier(KeyBinding key, KeyModifier modifier) {
        if (key == null) return;
        if (modifier == null || modifier == KeyModifier.NONE) {
            MODIFIERS.remove(key.getKeyDescription());
        } else {
            MODIFIERS.put(key.getKeyDescription(), modifier);
        }
        save();
    }

    public static void clearAllModifiers() {
        MODIFIERS.clear();
        save();
    }

    public static void setContext(String keyDescription, KeyConflictContext context) {
        if (keyDescription == null || context == null) return;
        CONTEXTS.put(keyDescription, context);
    }

    /** Returns the conflict context for a key binding, inferring sensible defaults for vanilla and mod keys. */
    public static KeyConflictContext getContext(KeyBinding key) {
        if (key == null) return KeyConflictContext.UNIVERSAL;
        KeyConflictContext explicit = CONTEXTS.get(key.getKeyDescription());
        if (explicit != null) return explicit;
        return inferContext(key.getKeyDescription(), key.getKeyCategory());
    }

    /** Pure context inference for vanilla and common modded key bindings. */
    public static KeyConflictContext inferContext(String description, String category) {
        String desc = description == null ? "" : description.toLowerCase(Locale.ROOT);
        String cat = category == null ? "" : category.toLowerCase(Locale.ROOT);
        if (desc.equals("key.inventory") || desc.equals("key.fullscreen")
            || desc.equals("key.screenshot")
            || desc.equals("key.smoothcamera")
            || desc.equals("key.streamstartstop")) {
            return KeyConflictContext.UNIVERSAL;
        }
        if (cat.contains("gui") || cat.contains("nei")
            || cat.contains("jei")
            || desc.contains(".gui.")
            || desc.contains("sort")) {
            return KeyConflictContext.GUI;
        }
        if (cat.equals("key.categories.movement") || cat.equals("key.categories.gameplay")
            || cat.equals("key.categories.multiplayer")
            || cat.equals("key.categories.inventory")) {
            return KeyConflictContext.IN_GAME;
        }
        return KeyConflictContext.UNIVERSAL;
    }

    /** True if two key bindings genuinely conflict (same non-zero key, same modifier, overlapping context). */
    public static boolean conflicts(KeyBinding a, KeyBinding b) {
        if (a == null || b == null || a == b) return false;
        return conflicts(a.getKeyCode(), getModifier(a), getContext(a), b.getKeyCode(), getModifier(b), getContext(b));
    }

    /** Pure conflict check for unit tests and filter logic. */
    public static boolean conflicts(int keyA, KeyModifier modA, KeyConflictContext ctxA, int keyB, KeyModifier modB,
        KeyConflictContext ctxB) {
        if (keyA == 0 || keyA != keyB) return false;
        KeyModifier mA = modA == null ? KeyModifier.NONE : modA;
        KeyModifier mB = modB == null ? KeyModifier.NONE : modB;
        if (mA != mB) return false;
        KeyConflictContext cA = ctxA == null ? KeyConflictContext.UNIVERSAL : ctxA;
        KeyConflictContext cB = ctxB == null ? KeyConflictContext.UNIVERSAL : ctxB;
        return cA.conflicts(cB);
    }

    /** Display label including modifier prefix if present (e.g. {@code CTRL + F}). */
    public static String displayName(KeyBinding key) {
        if (key == null) return "";
        return getModifier(key).format(key.getKeyCode());
    }

    /** Rebuilds the multi-binding keyCode lookup map whenever {@link KeyBinding#resetKeyBindingArrayAndHash} runs. */
    public static void rebuildLookup(List<KeyBinding> all) {
        BY_KEY.clear();
        if (all == null) return;
        for (KeyBinding key : all) add(key);
    }

    /** A new one, which works before the game sorts all of them again. */
    public static void add(KeyBinding key) {
        BY_NAME.put(key.getKeyDescription(), key);
        if (key.getKeyCode() != 0) BY_KEY.computeIfAbsent(key.getKeyCode(), code -> new ArrayList<>())
            .add(key);
    }

    /** The binding of this name, or null. */
    public static KeyBinding find(String name) {
        return BY_NAME.get(name);
    }

    /** Whether this key of a screen is meant, with what has to be held for it. */
    public static boolean matches(KeyBinding key, int code) {
        return code != 0 && code == key.getKeyCode() && getModifier(key).isActive();
    }

    /** Whether it is held now, also in screens, where the game does not follow its keys. */
    public static boolean isHeld(KeyBinding key) {
        int code = key.getKeyCode();
        if (code == 0 || !getModifier(key).isActive()) return false;
        // Both keys of a pair do the same.
        KeyModifier itself = KeyModifier.fromKeyCode(code);
        if (itself != KeyModifier.NONE) return itself.isActive();
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    /** Presses it once, whatever key it has. */
    public static void click(KeyBinding key) {
        ((Access) key).common$incrementPressTime();
    }

    public static void hold(KeyBinding key, boolean isDown) {
        ((Access) key).common$setPressed(isDown);
    }

    /** Selects which bindings on {@code keyCode} should activate, prioritizing exact active modifiers. */
    public static List<KeyBinding> selectTargets(List<KeyBinding> candidates, boolean inGui,
        KeyModifier activeModifier) {
        if (candidates == null || candidates.isEmpty()) return Collections.emptyList();
        List<KeyBinding> modified = new ArrayList<>();
        List<KeyBinding> plain = new ArrayList<>();
        for (KeyBinding kb : candidates) {
            if (!getContext(kb).isActive(inGui)) continue;
            KeyModifier mod = getModifier(kb);
            if (mod != KeyModifier.NONE) {
                if (mod == activeModifier) modified.add(kb);
            } else {
                plain.add(kb);
            }
        }
        return !modified.isEmpty() ? modified : plain;
    }

    /** NonConflictKeys replacement for {@link KeyBinding#onTick(int)}. */
    public static boolean dispatchTick(int keyCode) {
        if (keyCode == 0) return false;
        List<KeyBinding> list = BY_KEY.get(keyCode);
        if (list == null || list.isEmpty()) return false;
        Minecraft mc = Minecraft.getMinecraft();
        boolean inGui = mc != null && mc.currentScreen != null;
        for (KeyBinding kb : selectTargets(list, inGui, KeyModifier.activeModifier())) {
            if (kb instanceof Access access) access.common$incrementPressTime();
        }
        return true;
    }

    /** NonConflictKeys replacement for {@link KeyBinding#setKeyBindState(int, boolean)}. */
    public static boolean dispatchState(int keyCode, boolean pressed) {
        if (keyCode == 0) return false;
        List<KeyBinding> list = BY_KEY.get(keyCode);
        if (list == null || list.isEmpty()) return false;
        if (!pressed) {
            for (KeyBinding kb : list) {
                if (kb instanceof Access access) access.common$setPressed(false);
            }
            return true;
        }
        Minecraft mc = Minecraft.getMinecraft();
        boolean inGui = mc != null && mc.currentScreen != null;
        for (KeyBinding kb : selectTargets(list, inGui, KeyModifier.activeModifier())) {
            if (kb instanceof Access access) access.common$setPressed(true);
        }
        return true;
    }
}
