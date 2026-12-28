package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.StatCollector;

public class NEIClientUtils extends NEIServerUtils {

    public static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    public static String translate(String key, Object... params) {
        return StatCollector.translateToLocalFormatted("nei." + key, params);
    }

    public static boolean altKey() {
        return org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_LMENU)
            || org.lwjgl.input.Keyboard.isKeyDown(org.lwjgl.input.Keyboard.KEY_RMENU);
    }

    public static boolean shiftKey() {
        return GuiScreen.isShiftKeyDown();
    }

    public static boolean controlKey() {
        return GuiScreen.isCtrlKeyDown();
    }

    public static GuiContainer getGuiContainer() {
        return mc().currentScreen instanceof GuiContainer screen ? screen : null;
    }
}
