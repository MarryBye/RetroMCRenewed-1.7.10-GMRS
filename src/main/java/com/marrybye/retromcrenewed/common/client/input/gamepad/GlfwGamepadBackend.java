package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

/**
 * Reflection-only GLFW gamepad backend for lwjgl3ify / Steam Deck / modern Java environments. Zero compile-time or
 * runtime dependency on LWJGL 3; silently disables itself on pure LWJGL 2 Forge 1.7.10.
 */
public final class GlfwGamepadBackend implements GamepadBackend {

    private static final int MAX_JOYSTICKS = 16;

    private boolean initialized;
    private boolean available;
    private Method joystickPresent;
    private Method joystickIsGamepad;
    private Method getGamepadName;
    private Method getJoystickName;
    private Method getGamepadState;
    private Method stateButtons;
    private Method stateAxes;
    private Object stateBuffer;

    private void init() {
        if (this.initialized) return;
        this.initialized = true;
        try {
            Class<?> glfw = Class.forName("org.lwjgl.glfw.GLFW");
            Class<?> stateClass = Class.forName("org.lwjgl.glfw.GLFWGamepadState");
            this.joystickPresent = glfw.getMethod("glfwJoystickPresent", int.class);
            this.joystickIsGamepad = glfw.getMethod("glfwJoystickIsGamepad", int.class);
            this.getGamepadName = glfw.getMethod("glfwGetGamepadName", int.class);
            this.getJoystickName = glfw.getMethod("glfwGetJoystickName", int.class);
            this.getGamepadState = glfw.getMethod("glfwGetGamepadState", int.class, stateClass);
            this.stateButtons = stateClass.getMethod("buttons");
            this.stateAxes = stateClass.getMethod("axes");
            this.stateBuffer = stateClass.getMethod("create")
                .invoke(null);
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
            for (int jid = 0; jid < MAX_JOYSTICKS; jid++) {
                if (!(Boolean) this.joystickPresent.invoke(null, jid)) continue;
                if (!(Boolean) this.joystickIsGamepad.invoke(null, jid)) continue;
                if (!(Boolean) this.getGamepadState.invoke(null, jid, this.stateBuffer)) continue;

                String name = (String) this.getGamepadName.invoke(null, jid);
                if (name == null || name.isEmpty()) name = (String) this.getJoystickName.invoke(null, jid);
                out.connected = true;
                out.deviceName = name == null ? "Gamepad" : name;
                out.detectedStyle = GamepadStyle.detectFromName(out.deviceName);

                ByteBuffer btns = (ByteBuffer) this.stateButtons.invoke(this.stateBuffer);
                FloatBuffer axes = (FloatBuffer) this.stateAxes.invoke(this.stateBuffer);

                out.leftX = GamepadState.applyDeadzone(axes.get(0), deadzone);
                out.leftY = GamepadState.applyDeadzone(axes.get(1), deadzone);
                out.rightX = GamepadState.applyDeadzone(axes.get(2), deadzone);
                out.rightY = GamepadState.applyDeadzone(axes.get(3), deadzone);
                out.leftTrigger = Math.max(0.0F, (axes.get(4) + 1.0F) * 0.5F);
                out.rightTrigger = Math.max(0.0F, (axes.get(5) + 1.0F) * 0.5F);

                out.setButton(GamepadButton.SOUTH, btns.get(0) != 0);
                out.setButton(GamepadButton.EAST, btns.get(1) != 0);
                out.setButton(GamepadButton.WEST, btns.get(2) != 0);
                out.setButton(GamepadButton.NORTH, btns.get(3) != 0);
                out.setButton(GamepadButton.LB, btns.get(4) != 0);
                out.setButton(GamepadButton.RB, btns.get(5) != 0);
                out.setButton(GamepadButton.BACK, btns.get(6) != 0);
                out.setButton(GamepadButton.START, btns.get(7) != 0);
                out.setButton(GamepadButton.LS, btns.get(9) != 0);
                out.setButton(GamepadButton.RS, btns.get(10) != 0);
                out.setButton(GamepadButton.DPAD_UP, btns.get(11) != 0);
                out.setButton(GamepadButton.DPAD_RIGHT, btns.get(12) != 0);
                out.setButton(GamepadButton.DPAD_DOWN, btns.get(13) != 0);
                out.setButton(GamepadButton.DPAD_LEFT, btns.get(14) != 0);
                out.setButton(GamepadButton.LT, out.leftTrigger > 0.35F);
                out.setButton(GamepadButton.RT, out.rightTrigger > 0.35F);
                return true;
            }
        } catch (Throwable ignored) {
            this.available = false;
        }
        return false;
    }
}
