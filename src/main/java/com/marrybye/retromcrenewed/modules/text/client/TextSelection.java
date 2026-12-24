package com.marrybye.retromcrenewed.modules.text.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Mouse;

/**
 * Selecting with the mouse. Screens of 1.7.10 only tell their text fields about clicks, so a field that was clicked
 * follows the mouse itself while it is drawn. This way it works in the screens of all mods.
 */
public final class TextSelection {

    /** Time between the clicks of a double click in 26.4. */
    private static final long DOUBLE_CLICK_TIME = 250L;

    private static Object dragged;
    /** Fields may be in a part of a screen that has coordinates of its own. */
    private static int offsetX;
    private static int lastX;
    private static int lastY;

    private static Object clicked;
    private static long clickTime;

    private TextSelection() {}

    /** @return whether this is the second click of a double click */
    public static boolean click(Object field, int mouseX) {
        long now = Minecraft.getSystemTime();
        boolean twice = clicked == field && now - clickTime < DOUBLE_CLICK_TIME;
        clicked = field;
        clickTime = now;
        dragged = field;
        lastX = Mouse.getEventX();
        lastY = Mouse.getEventY();
        offsetX = mouseX - scale(lastX);
        return twice;
    }

    /** Whether the mouse was moved with the button held since the last call. */
    public static boolean isDragged(Object field) {
        if (dragged != field) return false;
        if (!Mouse.isButtonDown(0)) {
            dragged = null;
            return false;
        }
        int x = Mouse.getX();
        int y = Mouse.getY();
        if (x == lastX && y == lastY) return false;
        lastX = x;
        lastY = y;
        return true;
    }

    public static int mouseX() {
        return scale(lastX) + offsetX;
    }

    private static int scale(int x) {
        Minecraft minecraft = Minecraft.getMinecraft();
        GuiScreen screen = minecraft.currentScreen;
        return screen == null ? x : x * screen.width / minecraft.displayWidth;
    }
}
