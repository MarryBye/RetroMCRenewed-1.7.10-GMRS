package com.marrybye.retromcrenewed.modules.carry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.modules.carry.CarryConfig;

/** Tells how to pick up and how to put down, and why it did not work. */
public final class CarryHints {

    private CarryHints() {}

    private static String translate(String name) {
        return StatCollector.translateToLocal("retromcrenewed.carry." + name);
    }

    /** Where the game shows the names of records. */
    static void show(String name) {
        Minecraft.getMinecraft().ingameGUI.func_110326_a(translate(name), false);
    }

    /** For {@link UseHints}. */
    static String find(Minecraft mc, MovingObjectPosition target) {
        if (!CarryConfig.showHints) return null;
        if (CarryControls.isBusy()) return translate("put_down");
        return CarryControls.canPickUp() ? translate("pick_up") : null;
    }
}
