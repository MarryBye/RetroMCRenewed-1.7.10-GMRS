package com.marrybye.retromcrenewed.common.client.input.gamepad;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.input.Mouse;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Reads the gamepad every tick and lets it control the world or the open screen. */
public final class GamepadController {

    private static final int MOUSE_MOVEMENT = 4;
    /** After a longer pause the camera would jump. */
    private static final float LONGEST_FRAME = 0.05F;

    /** The game itself moves the mouse when a screen opens or closes. */
    private static final int GRABBING = 3;

    private long lastFrame;
    private GuiScreen screen;
    private int ticksOpen;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        this.ticksOpen = mc.currentScreen == this.screen ? this.ticksOpen + 1 : 0;
        this.screen = mc.currentScreen;
        if (this.ticksOpen <= GRABBING) InputModeManager.onOwnMouseMovement(Mouse.getX(), Mouse.getY());
        else if (this.screen != null) InputModeManager.onMousePosition(Mouse.getX(), Mouse.getY());
        InputModeManager.poll();
        if (!InputModeManager.isGamepadMode()) {
            GamepadGameplayHandler.stop();
            GamepadGuiNavigator.reset();
            return;
        }
        if (mc.currentScreen != null || mc.thePlayer == null) {
            GamepadGameplayHandler.releaseKeys();
            GamepadGuiNavigator.tick(mc, InputModeManager.state());
        } else {
            GamepadGuiNavigator.reset();
            GamepadGameplayHandler.tick(mc, InputModeManager.state());
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        long now = System.nanoTime();
        float seconds = Math.min(LONGEST_FRAME, (now - this.lastFrame) / 1.0E9F);
        this.lastFrame = now;
        if (!InputModeManager.isGamepadMode()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) GamepadGuiNavigator.moveCursor(mc, InputModeManager.state(), seconds);
        else if (mc.thePlayer != null) GamepadGameplayHandler.turn(mc, InputModeManager.state(), seconds);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (InputModeManager.isGamepadMode()) GamepadGuiNavigator.drawOverlay(event.gui);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        InputModeManager.onKeyboardOrMouseAction();
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        if (Mouse.getEventButton() >= 0 || Mouse.getEventDWheel() != 0
            || this.ticksOpen > GRABBING
                && Math.abs(Mouse.getEventDX()) + Math.abs(Mouse.getEventDY()) >= MOUSE_MOVEMENT)
            InputModeManager.onKeyboardOrMouseAction();
    }
}
