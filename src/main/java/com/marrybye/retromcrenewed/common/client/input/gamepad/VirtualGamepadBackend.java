package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.Arrays;

/**
 * Programmatic virtual controller backend used to simulate Steam Deck, Xbox, and PlayStation gamepads in automated
 * JUnit tests and live in-game verification scenarios.
 */
public final class VirtualGamepadBackend implements GamepadBackend {

    private boolean connected;
    private String deviceName = "";
    private float leftX;
    private float leftY;
    private float rightX;
    private float rightY;
    private float leftTrigger;
    private float rightTrigger;
    private final boolean[] buttons = new boolean[GamepadButton.COUNT];

    public void connect(String deviceName) {
        this.connected = true;
        this.deviceName = deviceName == null ? "Xbox Wireless Controller" : deviceName;
    }

    public void disconnect() {
        this.connected = false;
        this.deviceName = "";
        clearInputs();
    }

    public void clearInputs() {
        this.leftX = 0;
        this.leftY = 0;
        this.rightX = 0;
        this.rightY = 0;
        this.leftTrigger = 0;
        this.rightTrigger = 0;
        Arrays.fill(this.buttons, false);
    }

    public void setButton(GamepadButton button, boolean down) {
        if (button == null) return;
        this.buttons[button.ordinal()] = down;
        if (button == GamepadButton.LT) this.leftTrigger = down ? 1.0F : 0.0F;
        if (button == GamepadButton.RT) this.rightTrigger = down ? 1.0F : 0.0F;
    }

    public void setLeftStick(float x, float y) {
        this.leftX = x;
        this.leftY = y;
    }

    public void setRightStick(float x, float y) {
        this.rightX = x;
        this.rightY = y;
    }

    public void setTriggers(float lt, float rt) {
        this.leftTrigger = Math.max(0.0F, Math.min(1.0F, lt));
        this.rightTrigger = Math.max(0.0F, Math.min(1.0F, rt));
        this.buttons[GamepadButton.LT.ordinal()] = this.leftTrigger > 0.35F;
        this.buttons[GamepadButton.RT.ordinal()] = this.rightTrigger > 0.35F;
    }

    public boolean isConnected() {
        return this.connected;
    }

    @Override
    public boolean poll(GamepadState out, float deadzone) {
        if (!this.connected) {
            out.connected = false;
            out.deviceName = "";
            return false;
        }
        out.connected = true;
        out.deviceName = this.deviceName;
        out.detectedStyle = GamepadStyle.detectFromName(this.deviceName);
        out.leftX = GamepadState.applyDeadzone(this.leftX, deadzone);
        out.leftY = GamepadState.applyDeadzone(this.leftY, deadzone);
        out.rightX = GamepadState.applyDeadzone(this.rightX, deadzone);
        out.rightY = GamepadState.applyDeadzone(this.rightY, deadzone);
        out.leftTrigger = this.leftTrigger;
        out.rightTrigger = this.rightTrigger;
        for (GamepadButton b : GamepadButton.values()) {
            out.setButton(b, this.buttons[b.ordinal()]);
        }
        return true;
    }
}
