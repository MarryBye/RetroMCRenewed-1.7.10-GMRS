package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.Locale;

/** One gamepad binding: optional trigger/bumper modifier + primary button. */
public final class GamepadBinding {

    public static final GamepadBinding UNBOUND = new GamepadBinding(GamepadModifier.NONE, null);

    private final GamepadModifier modifier;
    private final GamepadButton button;

    public GamepadBinding(GamepadModifier modifier, GamepadButton button) {
        this.modifier = modifier == null ? GamepadModifier.NONE : modifier;
        this.button = button;
    }

    public static GamepadBinding of(GamepadButton button) {
        return new GamepadBinding(GamepadModifier.NONE, button);
    }

    public static GamepadBinding chord(GamepadModifier modifier, GamepadButton button) {
        return new GamepadBinding(modifier, button);
    }

    public GamepadModifier modifier() {
        return this.modifier;
    }

    public GamepadButton button() {
        return this.button;
    }

    /** Everything that has to be pressed. */
    public GamepadButton[] buttons() {
        if (this.button == null) return new GamepadButton[0];
        return this.modifier == GamepadModifier.NONE ? new GamepadButton[] { this.button }
            : new GamepadButton[] { this.modifier.button(), this.button };
    }

    public boolean isUnbound() {
        return this.button == null;
    }

    public String format(GamepadStyle style) {
        if (this.button == null) return "—";
        GamepadStyle effective = style == null ? GamepadStyle.XBOX : style;
        if (this.modifier == GamepadModifier.NONE) return effective.label(this.button);
        return effective.label(this.modifier.button()) + " + " + effective.label(this.button);
    }

    public String serialize() {
        if (this.button == null) return "NONE";
        if (this.modifier == GamepadModifier.NONE) return this.button.name();
        return this.modifier.name() + "+" + this.button.name();
    }

    public static GamepadBinding parse(String raw) {
        if (raw == null) return UNBOUND;
        String norm = raw.trim()
            .toUpperCase(Locale.ROOT);
        if (norm.isEmpty() || norm.equals("NONE")) return UNBOUND;
        int plus = norm.indexOf('+');
        if (plus > 0) {
            GamepadModifier mod = GamepadModifier.parse(norm.substring(0, plus));
            GamepadButton btn = parseButton(norm.substring(plus + 1));
            return btn == null ? UNBOUND : new GamepadBinding(mod, btn);
        }
        GamepadButton btn = parseButton(norm);
        return btn == null ? UNBOUND : of(btn);
    }

    private static GamepadButton parseButton(String s) {
        try {
            return GamepadButton.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GamepadBinding other)) return false;
        return this.modifier == other.modifier && this.button == other.button;
    }

    @Override
    public int hashCode() {
        return 31 * this.modifier.hashCode() + (this.button == null ? 0 : this.button.hashCode());
    }
}
