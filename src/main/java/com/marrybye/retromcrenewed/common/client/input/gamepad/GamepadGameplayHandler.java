package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;

/** Turns the buttons and sticks into keys and looking around, while no screen is open. */
public final class GamepadGameplayHandler {

    /** How fast a stick that is all the way to the side turns, in the units of mouse movement per second. */
    private static final float CAMERA_SPEED = 1200;

    /** The keys that the gamepad holds, so that it releases no others. */
    private static final Map<GamepadAction, KeyBinding> HELD = new EnumMap<>(GamepadAction.class);
    private static final EnumSet<GamepadAction> SWITCHED_ON = EnumSet.noneOf(GamepadAction.class);

    private GamepadGameplayHandler() {}

    /** Small movements of the stick turn slowly, for aiming. */
    static float getTurn(float stick) {
        return stick * Math.abs(stick) * CAMERA_SPEED * GamepadConfig.cameraSensitivity;
    }

    static void turn(Minecraft mc, GamepadState state, float seconds) {
        float pitch = getTurn(state.rightY) * seconds;
        mc.thePlayer.setAngles(getTurn(state.rightX) * seconds, GamepadConfig.invertY ? pitch : -pitch);
    }

    static void tick(Minecraft mc, GamepadState state) {
        for (GamepadAction action : GamepadAction.values()) {
            boolean isPressed = isActionJustPressed(state, action);
            KeyBinding key = KeyBindingExt.find(action.translationKey());
            switch (action.use) {
                case OWN:
                    if (isPressed) action.run(mc);
                    break;
                case CLICK:
                    if (isPressed && key != null) KeyBindingExt.click(key);
                    break;
                case SWITCH:
                    if (isPressed && !SWITCHED_ON.remove(action)) SWITCHED_ON.add(action);
                    hold(action, key, SWITCHED_ON.contains(action));
                    break;
                case SLOT:
                    break;
                default:
                    hold(action, key, isActionDown(state, action));
            }
        }
    }

    private static void hold(GamepadAction action, KeyBinding key, boolean isDown) {
        if (key == null || isDown == HELD.containsKey(action)) return;
        if (isDown) {
            HELD.put(action, key);
            KeyBindingExt.click(key);
        } else HELD.remove(action);
        KeyBindingExt.hold(key, isDown);
    }

    /** While a screen is open. */
    static void releaseKeys() {
        for (KeyBinding key : HELD.values()) KeyBindingExt.hold(key, false);
        HELD.clear();
    }

    /** The player goes on without the gamepad. */
    static void stop() {
        releaseKeys();
        SWITCHED_ON.clear();
    }

    public static boolean isActionDown(GamepadState state, GamepadAction action) {
        GamepadBinding binding = GamepadConfig.binding(action);
        return state.isBindingDown(binding) && !isShadowedByChord(state, action, binding);
    }

    public static boolean isActionJustPressed(GamepadState state, GamepadAction action) {
        GamepadBinding binding = GamepadConfig.binding(action);
        return state.isBindingJustPressed(binding) && !isShadowedByChord(state, action, binding);
    }

    /** With a trigger held that makes something else of the button. */
    private static boolean isShadowedByChord(GamepadState state, GamepadAction action, GamepadBinding plain) {
        if (plain.modifier() != GamepadModifier.NONE) return false;
        for (GamepadAction other : GamepadAction.values()) {
            GamepadBinding binding = GamepadConfig.binding(other);
            if (action.overlaps(other) && binding.modifier() != GamepadModifier.NONE
                && binding.button() == plain.button()
                && binding.modifier()
                    .isActive(state))
                return true;
        }
        return false;
    }
}
