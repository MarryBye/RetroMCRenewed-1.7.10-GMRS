package com.marrybye.retromcrenewed.modules.carry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import com.marrybye.retromcrenewed.common.client.gui.ControlHint;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.modules.carry.CarryConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Tells how to pick up and how to put down, and why it did not work. */
public final class CarryHints {

    /** Above the hearts, the armour and the name of the held item. */
    private static final int ABOVE_HOTBAR = 88;

    private static String translate(String name) {
        return StatCollector.translateToLocal("retromcrenewed.carry." + name);
    }

    /** Where the game shows the names of records. */
    static void show(String name) {
        Minecraft.getMinecraft().ingameGUI.func_110326_a(translate(name), false);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || !CarryConfig.showHints
            || mc.currentScreen != null) return;
        String action = CarryControls.isBusy() ? "put_down" : CarryControls.canPickUp() ? "pick_up" : null;
        if (action != null) ControlHint.draw(
            GamepadAction.USE,
            translate(action),
            event.resolution.getScaledWidth() / 2,
            event.resolution.getScaledHeight() - ABOVE_HOTBAR);
    }
}
