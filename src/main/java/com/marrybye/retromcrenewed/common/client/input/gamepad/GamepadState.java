package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.Arrays;

/**
 * Current and previous frame state of the active controller, with radial deadzone filtering and edge detection.
 */
public final class GamepadState {

    /** A smaller change of a stick is no movement of the player. */
    private static final float MOVEMENT = 0.1F;
    /** No stick rests so far away from its middle. */
    private static final float HELD = 0.5F;

    public boolean connected;
    public String deviceName = "";
    public GamepadStyle detectedStyle = GamepadStyle.XBOX;

    public float leftX;
    public float leftY;
    public float rightX;
    public float rightY;
    public float leftTrigger;
    public float rightTrigger;

    private final boolean[] current = new boolean[GamepadButton.COUNT];
    private final boolean[] previous = new boolean[GamepadButton.COUNT];
    private final float[] previousSticks = new float[4];

    /** Copies current buttons to previous before polling a new frame. */
    public void beginFrame() {
        System.arraycopy(this.current, 0, this.previous, 0, GamepadButton.COUNT);
        float[] sticks = getSticks();
        System.arraycopy(sticks, 0, this.previousSticks, 0, sticks.length);
        Arrays.fill(this.current, false);
        this.leftX = 0;
        this.leftY = 0;
        this.rightX = 0;
        this.rightY = 0;
        this.leftTrigger = 0;
        this.rightTrigger = 0;
    }

    public void setButton(GamepadButton button, boolean down) {
        if (button != null) this.current[button.ordinal()] = down;
    }

    public boolean isDown(GamepadButton button) {
        return button != null && this.current[button.ordinal()];
    }

    public boolean justPressed(GamepadButton button) {
        return button != null && this.current[button.ordinal()] && !this.previous[button.ordinal()];
    }

    public boolean justReleased(GamepadButton button) {
        return button != null && !this.current[button.ordinal()] && this.previous[button.ordinal()];
    }

    private float[] getSticks() {
        return new float[] { this.leftX, this.leftY, this.rightX, this.rightY };
    }

    /** Whether the player does something with it. A stick that rests beside its middle does not count. */
    public boolean isUsed() {
        if (!this.connected) return false;
        for (GamepadButton button : GamepadButton.values()) if (justPressed(button)) return true;
        float[] sticks = getSticks();
        for (int i = 0; i < sticks.length; i++) {
            if (Math.abs(sticks[i]) > HELD || Math.abs(sticks[i] - this.previousSticks[i]) > MOVEMENT) return true;
        }
        return false;
    }

    /**
     * What the player has pressed for a new binding, or null. A trigger or bumper counts once it is released, because
     * it
     * may be held for another button.
     */
    GamepadBinding findNewBinding() {
        for (GamepadButton button : GamepadButton.values()) {
            boolean isModifier = GamepadModifier.isModifierButton(button);
            if (isModifier ? justReleased(button) : justPressed(button))
                return GamepadBinding.chord(GamepadModifier.activeModifier(this), button);
        }
        return null;
    }

    /** Applies radial deadzone and rescales remaining travel smoothly to [0..1]. */
    public static float applyDeadzone(float value, float deadzone) {
        float abs = Math.abs(value);
        if (abs <= deadzone) return 0.0F;
        float scaled = (abs - deadzone) / Math.max(0.001F, 1.0F - deadzone);
        return Math.copySign(Math.min(1.0F, scaled), value);
    }

    /** Evaluates whether {@code binding} is currently held, honoring its trigger/bumper modifier. */
    public boolean isBindingDown(GamepadBinding binding) {
        if (binding == null || binding.isUnbound()) return false;
        return binding.modifier()
            .isActive(this) && isDown(binding.button());
    }

    /** Evaluates whether {@code binding} was pressed on this frame, honoring its trigger/bumper modifier. */
    public boolean isBindingJustPressed(GamepadBinding binding) {
        if (binding == null || binding.isUnbound()) return false;
        return binding.modifier()
            .isActive(this) && justPressed(binding.button());
    }
}
