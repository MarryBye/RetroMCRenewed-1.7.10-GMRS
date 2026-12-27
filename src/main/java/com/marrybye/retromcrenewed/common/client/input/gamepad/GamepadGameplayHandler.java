package com.marrybye.retromcrenewed.common.client.input.gamepad;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;

/**
 * Translates polled {@link GamepadState} into smooth in-world gameplay actions (camera look, analog movement,
 * trigger-chord actions, hotbar cycling, inventory, pause, offhand swap).
 */
public final class GamepadGameplayHandler {

    private static long lastRenderNanos;
    private static boolean sneakToggle;

    private GamepadGameplayHandler() {}

    /** Applies smooth frame-rate-independent right-stick camera rotation. */
    public static void onRenderTick(Minecraft mc) {
        long now = System.nanoTime();
        float dt = lastRenderNanos == 0 ? 0.016F : Math.min(0.05F, (now - lastRenderNanos) / 1_000_000_000.0F);
        lastRenderNanos = now;

        if (!InputModeManager.isGamepadMode() || mc.currentScreen != null || mc.thePlayer == null) return;
        GamepadState state = InputModeManager.state();
        if (state.rightX == 0.0F && state.rightY == 0.0F) return;

        float speed = 260.0F * GamepadConfig.cameraSensitivity * dt;
        float yaw = state.rightX * speed;
        float pitch = (GamepadConfig.invertY ? state.rightY : -state.rightY) * speed;
        mc.thePlayer.setAngles(yaw, pitch);
    }

    /** Dispatches discrete and held gameplay actions on each client tick when in-world. */
    public static void onClientTick(Minecraft mc, GamepadState state) {
        if (mc.currentScreen != null || mc.thePlayer == null) return;

        // Held actions: Jump, Attack, Use, Sprint
        setVanillaKey(mc.gameSettings.keyBindJump, isActionDown(state, GamepadAction.JUMP));
        setVanillaKey(mc.gameSettings.keyBindAttack, isActionDown(state, GamepadAction.ATTACK));
        setVanillaKey(mc.gameSettings.keyBindUseItem, isActionDown(state, GamepadAction.USE));
        setVanillaKey(mc.gameSettings.keyBindSprint, isActionDown(state, GamepadAction.SPRINT));
        setVanillaKey(mc.gameSettings.keyBindPlayerList, isActionDown(state, GamepadAction.PLAYER_LIST));

        // Sneak toggle on press
        if (isActionJustPressed(state, GamepadAction.SNEAK)) {
            sneakToggle = !sneakToggle;
        }
        setVanillaKey(mc.gameSettings.keyBindSneak, sneakToggle);

        // One-shot trigger presses
        if (isActionJustPressed(state, GamepadAction.ATTACK)) {
            KeyBinding.onTick(mc.gameSettings.keyBindAttack.getKeyCode());
        }
        if (isActionJustPressed(state, GamepadAction.USE)) {
            KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
        }
        if (isActionJustPressed(state, GamepadAction.INVENTORY)) {
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        }
        if (isActionJustPressed(state, GamepadAction.PAUSE)) {
            mc.displayInGameMenu();
        }
        if (isActionJustPressed(state, GamepadAction.CHAT)) {
            mc.displayGuiScreen(new GuiChat());
        }
        if (isActionJustPressed(state, GamepadAction.HOTBAR_PREV)) {
            mc.thePlayer.inventory.changeCurrentItem(1);
        }
        if (isActionJustPressed(state, GamepadAction.HOTBAR_NEXT)) {
            mc.thePlayer.inventory.changeCurrentItem(-1);
        }
        if (isActionJustPressed(state, GamepadAction.DROP)) {
            KeyBinding.onTick(mc.gameSettings.keyBindDrop.getKeyCode());
        }
        if (isActionJustPressed(state, GamepadAction.PICK_BLOCK)) {
            KeyBinding.onTick(mc.gameSettings.keyBindPickBlock.getKeyCode());
        }
        if (isActionJustPressed(state, GamepadAction.PERSPECTIVE)) {
            mc.gameSettings.thirdPersonView = (mc.gameSettings.thirdPersonView + 1) % 3;
        }
        if (isActionJustPressed(state, GamepadAction.SWAP_OFFHAND)) {
            for (KeyBinding kb : mc.gameSettings.keyBindings) {
                if ("key.retromcrenewed.swapOffhand".equals(kb.getKeyDescription()) && kb.getKeyCode() != 0) {
                    KeyBinding.onTick(kb.getKeyCode());
                    break;
                }
            }
        }
    }

    /**
     * Checks whether {@code action} is currently down, prioritizing trigger-chord bindings over plain bindings on the
     * same button (so holding {@code LT + Back} does not also trigger plain {@code Back}).
     */
    public static boolean isActionDown(GamepadState state, GamepadAction action) {
        GamepadBinding binding = GamepadConfig.binding(action);
        if (!state.isBindingDown(binding)) return false;
        return !isShadowedByChord(state, binding);
    }

    public static boolean isActionJustPressed(GamepadState state, GamepadAction action) {
        GamepadBinding binding = GamepadConfig.binding(action);
        if (!state.isBindingJustPressed(binding)) return false;
        return !isShadowedByChord(state, binding);
    }

    private static boolean isShadowedByChord(GamepadState state, GamepadBinding plain) {
        if (plain.modifier() != GamepadModifier.NONE) return false;
        for (GamepadAction other : GamepadAction.values()) {
            GamepadBinding b = GamepadConfig.binding(other);
            if (b != null && b.modifier() != GamepadModifier.NONE
                && b.button() == plain.button()
                && b.modifier()
                    .isActive(state)) {
                return true;
            }
        }
        return false;
    }

    private static void setVanillaKey(KeyBinding key, boolean pressed) {
        if (key != null && key.getKeyCode() != 0) {
            KeyBinding.setKeyBindState(key.getKeyCode(), pressed);
        }
    }
}
