package com.marrybye.retromcrenewed.common.client.input.gamepad;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.input.Mouse;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Forge event driver for the gamepad subsystem: polls controllers every tick, auto-switches between Keyboard/Mouse and
 * Gamepad modes, updates gameplay &amp; GUI navigation, and draws focus/prompt overlays.
 */
public final class GamepadController {

    private static boolean listeningForRebind;

    public static void setListeningForRebind(boolean listening) {
        listeningForRebind = listening;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) return;

        // Detect physical mouse movement to switch back to Keyboard/Mouse mode seamlessly.
        try {
            if (Mouse.isCreated() && mc.currentScreen != null) {
                InputModeManager.onMousePosition(Mouse.getX(), Mouse.getY());
            }
        } catch (Throwable ignored) {
            // Headless environment.
        }

        InputModeManager.poll();
        if (!InputModeManager.isGamepadMode() || listeningForRebind) return;

        GamepadState state = InputModeManager.state();
        if (mc.currentScreen != null) {
            GamepadGuiNavigator.tick(mc, state);
        } else {
            GamepadGameplayHandler.onClientTick(mc, state);
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null) GamepadGameplayHandler.onRenderTick(mc);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (event.gui != null && InputModeManager.isGamepadMode()) {
            GamepadGuiNavigator.drawOverlay(event.gui);
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        InputModeManager.onKeyboardOrMouseAction();
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        try {
            if (Mouse.getEventButton() >= 0 || Mouse.getEventDWheel() != 0
                || Math.abs(Mouse.getEventDX()) + Math.abs(Mouse.getEventDY()) >= 4) {
                InputModeManager.onKeyboardOrMouseAction();
            }
        } catch (Throwable ignored) {
            // Ignore in headless tests.
        }
    }
}
