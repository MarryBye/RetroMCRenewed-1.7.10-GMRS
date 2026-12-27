package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.Locale;

/**
 * Trigger / bumper chord modifier for gamepad bindings (e.g. {@code LT + A}, {@code L1 + ✕}, {@code RT + Y}).
 */
public enum GamepadModifier {

    NONE(null),
    LT(GamepadButton.LT),
    RT(GamepadButton.RT),
    LB(GamepadButton.LB),
    RB(GamepadButton.RB);

    private final GamepadButton button;

    GamepadModifier(GamepadButton button) {
        this.button = button;
    }

    public GamepadButton button() {
        return this.button;
    }

    public boolean isActive(GamepadState state) {
        if (this == NONE) return true;
        return state != null && state.isDown(this.button);
    }

    public static boolean isModifierButton(GamepadButton button) {
        return fromButton(button) != NONE;
    }

    public static GamepadModifier fromButton(GamepadButton button) {
        if (button == null) return NONE;
        for (GamepadModifier m : values()) {
            if (m.button == button) return m;
        }
        return NONE;
    }

    public static GamepadModifier activeModifier(GamepadState state) {
        if (state == null) return NONE;
        if (state.isDown(GamepadButton.LT)) return LT;
        if (state.isDown(GamepadButton.RT)) return RT;
        if (state.isDown(GamepadButton.LB)) return LB;
        if (state.isDown(GamepadButton.RB)) return RB;
        return NONE;
    }

    public static GamepadModifier parse(String raw) {
        if (raw == null) return NONE;
        String norm = raw.trim()
            .toUpperCase(Locale.ROOT);
        for (GamepadModifier m : values()) {
            if (m.name()
                .equals(norm)) return m;
        }
        return NONE;
    }
}
