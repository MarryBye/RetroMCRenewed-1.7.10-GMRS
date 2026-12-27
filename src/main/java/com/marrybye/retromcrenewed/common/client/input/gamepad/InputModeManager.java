package com.marrybye.retromcrenewed.common.client.input.gamepad;

/**
 * Tracks the active input device ({@link Mode#KEYBOARD_MOUSE} vs {@link Mode#GAMEPAD}) with seamless modern
 * auto-switching: any gamepad activity activates gamepad mode; any keyboard press or mouse movement activates
 * keyboard/mouse mode.
 */
public final class InputModeManager {

    public enum Mode {
        KEYBOARD_MOUSE,
        GAMEPAD
    }

    private static final VirtualGamepadBackend VIRTUAL = new VirtualGamepadBackend();
    private static final GamepadBackend GLFW = new GlfwGamepadBackend();
    private static final GamepadBackend LWJGL2 = new Lwjgl2GamepadBackend();
    private static final GamepadState STATE = new GamepadState();

    private static Mode mode = Mode.KEYBOARD_MOUSE;
    private static int lastMouseX = Integer.MIN_VALUE;
    private static int lastMouseY = Integer.MIN_VALUE;

    private InputModeManager() {}

    public static Mode mode() {
        return mode;
    }

    public static boolean isGamepadMode() {
        return GamepadConfig.enabled && mode == Mode.GAMEPAD && STATE.connected;
    }

    public static GamepadState state() {
        return STATE;
    }

    /** Virtual backend exposed for automated tests and in-game controller simulation. */
    public static VirtualGamepadBackend virtualGamepad() {
        return VIRTUAL;
    }

    /** Active glyph style (manual override if configured, otherwise auto-detected from connected controller). */
    public static GamepadStyle activeStyle() {
        if (GamepadConfig.styleOverride != null) return GamepadConfig.styleOverride;
        return STATE.detectedStyle;
    }

    /** Polls the highest-priority connected backend (Virtual > GLFW > LWJGL2) and updates input mode. */
    public static void poll() {
        STATE.beginFrame();
        if (!GamepadConfig.enabled) {
            STATE.connected = false;
            mode = Mode.KEYBOARD_MOUSE;
            return;
        }
        boolean connected = VIRTUAL.poll(STATE, GamepadConfig.deadzone);
        if (!connected) connected = GLFW.poll(STATE, GamepadConfig.deadzone);
        if (!connected) connected = LWJGL2.poll(STATE, GamepadConfig.deadzone);
        if (!connected) {
            STATE.connected = false;
            STATE.deviceName = "";
            if (mode == Mode.GAMEPAD) mode = Mode.KEYBOARD_MOUSE;
            return;
        }
        if (STATE.isUsed()) {
            mode = Mode.GAMEPAD;
        }
    }

    /** Called when physical keyboard or mouse button input occurs. */
    public static void onKeyboardOrMouseAction() {
        mode = Mode.KEYBOARD_MOUSE;
    }

    /** The gamepad has moved the mouse itself. */
    static void onOwnMouseMovement(int mouseX, int mouseY) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
    }

    /** Called with raw physical mouse coordinates to switch back to KBM when the user moves the mouse. */
    public static void onMousePosition(int mouseX, int mouseY) {
        if (lastMouseX == Integer.MIN_VALUE) {
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return;
        }
        int dist = Math.abs(mouseX - lastMouseX) + Math.abs(mouseY - lastMouseY);
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        if (dist >= 4) {
            mode = Mode.KEYBOARD_MOUSE;
        }
    }

    /** Resets tracking state (for unit tests). */
    public static void resetForTest() {
        VIRTUAL.disconnect();
        STATE.beginFrame();
        STATE.connected = false;
        STATE.deviceName = "";
        STATE.detectedStyle = GamepadStyle.XBOX;
        mode = Mode.KEYBOARD_MOUSE;
        lastMouseX = Integer.MIN_VALUE;
        lastMouseY = Integer.MIN_VALUE;
    }
}
