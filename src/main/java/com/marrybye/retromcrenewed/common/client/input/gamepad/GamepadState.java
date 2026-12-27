package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.Arrays;

/**
 * Current and previous frame state of the active controller, with radial deadzone filtering and edge detection.
 */
public final class GamepadState {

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

    /** Copies current buttons to previous before polling a new frame. */
    public void beginFrame() {
        System.arraycopy(this.current, 0, this.previous, 0, GamepadButton.COUNT);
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

    /** True if any button, trigger or stick exceeded the active deadzone this frame. */
    public boolean hasAnyActivity(float deadzone) {
        if (!this.connected) return false;
        for (boolean b : this.current) {
            if (b) return true;
        }
        return Math.abs(this.leftX) > deadzone || Math.abs(this.leftY) > deadzone
            || Math.abs(this.rightX) > deadzone
            || Math.abs(this.rightY) > deadzone
            || this.leftTrigger > 0.25F
            || this.rightTrigger > 0.25F;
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
