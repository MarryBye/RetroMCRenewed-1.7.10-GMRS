package com.marrybye.retromcrenewed.common.client.input.gamepad;

import org.lwjgl.input.Controller;
import org.lwjgl.input.Controllers;

/**
 * LWJGL 2 {@link Controllers} gamepad backend for clean Forge 1.7.10 + UniMixins environments.
 */
public final class Lwjgl2GamepadBackend implements GamepadBackend {

    private boolean initTried;
    private boolean available;

    private void init() {
        if (this.initTried) return;
        this.initTried = true;
        try {
            if (!Controllers.isCreated()) Controllers.create();
            this.available = true;
        } catch (Throwable ignored) {
            this.available = false;
        }
    }

    @Override
    public boolean poll(GamepadState out, float deadzone) {
        init();
        if (!this.available) return false;
        try {
            Controllers.poll();
            int count = Controllers.getControllerCount();
            for (int i = 0; i < count; i++) {
                Controller c = Controllers.getController(i);
                if (c == null || c.getButtonCount() < 6 || c.getAxisCount() < 2) continue;
                c.poll();
                out.connected = true;
                out.deviceName = c.getName() == null ? "Controller" : c.getName();
                out.detectedStyle = GamepadStyle.detectFromName(out.deviceName);

                out.leftX = GamepadState.applyDeadzone(c.getXAxisValue(), deadzone);
                out.leftY = GamepadState.applyDeadzone(c.getYAxisValue(), deadzone);
                out.rightX = GamepadState.applyDeadzone(c.getRXAxisValue(), deadzone);
                out.rightY = GamepadState.applyDeadzone(c.getRYAxisValue(), deadzone);

                float z = c.getZAxisValue();
                out.leftTrigger = z > 0.1F ? Math.min(1.0F, z) : 0.0F;
                out.rightTrigger = z < -0.1F ? Math.min(1.0F, -z) : 0.0F;

                out.setButton(GamepadButton.SOUTH, btn(c, 0));
                out.setButton(GamepadButton.EAST, btn(c, 1));
                out.setButton(GamepadButton.WEST, btn(c, 2));
                out.setButton(GamepadButton.NORTH, btn(c, 3));
                out.setButton(GamepadButton.LB, btn(c, 4));
                out.setButton(GamepadButton.RB, btn(c, 5));
                out.setButton(GamepadButton.BACK, btn(c, 6));
                out.setButton(GamepadButton.START, btn(c, 7));
                out.setButton(GamepadButton.LS, btn(c, 8));
                out.setButton(GamepadButton.RS, btn(c, 9));
                out.setButton(GamepadButton.LT, out.leftTrigger > 0.35F);
                out.setButton(GamepadButton.RT, out.rightTrigger > 0.35F);

                float povX = c.getPovX();
                float povY = c.getPovY();
                out.setButton(GamepadButton.DPAD_LEFT, povX < -0.5F);
                out.setButton(GamepadButton.DPAD_RIGHT, povX > 0.5F);
                out.setButton(GamepadButton.DPAD_UP, povY < -0.5F);
                out.setButton(GamepadButton.DPAD_DOWN, povY > 0.5F);
                return true;
            }
        } catch (Throwable ignored) {
            this.available = false;
        }
        return false;
    }

    private static boolean btn(Controller c, int index) {
        return index < c.getButtonCount() && c.isButtonPressed(index);
    }
}
