package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.input.Mouse;

/** What is under the mouse asks for a cursor while it is drawn, the last one wins. The module "cursor" shows it. */
public final class Cursors {

    private static CursorType requested;

    private static boolean covered;

    private Cursors() {}

    /** Something lies over the screen at the mouse, so that what is below does not react to it. */
    public static void setCovered(boolean isCovered) {
        covered = isCovered;
    }

    public static boolean isCovered() {
        return covered;
    }

    public static void request(CursorType type) {
        requested = type;
    }

    /** For everything that can be clicked, as in AbstractWidget. */
    public static void requestClickable(boolean enabled) {
        request(enabled ? CursorType.POINTING_HAND : CursorType.NOT_ALLOWED);
    }

    public static boolean isRequested() {
        return requested != null;
    }

    /** Returns the request of this frame, and forgets it. */
    public static CursorType take() {
        CursorType type = requested == null ? CursorType.ARROW : requested;
        requested = null;
        return type;
    }

    /** The position that screens get. */
    public static int mouseX() {
        Minecraft minecraft = Minecraft.getMinecraft();
        ScaledResolution size = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight);
        return Mouse.getX() * size.getScaledWidth() / minecraft.displayWidth;
    }

    public static int mouseY() {
        Minecraft minecraft = Minecraft.getMinecraft();
        ScaledResolution size = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight);
        return size.getScaledHeight() - Mouse.getY() * size.getScaledHeight() / minecraft.displayHeight - 1;
    }
}
