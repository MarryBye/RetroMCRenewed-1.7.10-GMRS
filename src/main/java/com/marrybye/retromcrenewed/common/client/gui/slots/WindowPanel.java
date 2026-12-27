package com.marrybye.retromcrenewed.common.client.gui.slots;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

/** A window of any size, put together from the one of the inventory. */
public final class WindowPanel {

    private static final int BORDER = 4;
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 166;
    /** The slot in the picture of the window from which the cells are copied. */
    private static final int CELL_U = 7;
    private static final int CELL_V = 83;

    private static final ResourceLocation WINDOW = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/container/inventory.png");

    private WindowPanel() {}

    private static void bind() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(WINDOW);
    }

    /** Its texture is bound afterwards, for {@link #drawSlot}. */
    public static void draw(Gui gui, int left, int top, int width, int height) {
        bind();
        drawSide(gui, left, top, width / 2, height, 0);
        drawSide(gui, left + width / 2, top, width - width / 2, height, WINDOW_WIDTH - (width - width / 2));
        fill(left + BORDER, top + BORDER, width - 2 * BORDER, height - 2 * BORDER);
    }

    /** Only the right side of a window, for something that stands out of another one. */
    public static void drawRight(Gui gui, int left, int top, int width, int height) {
        bind();
        drawSide(gui, left, top, width, height, WINDOW_WIDTH - width);
        fill(left, top + BORDER, width - BORDER, height - 2 * BORDER);
    }

    private static void drawSide(Gui gui, int left, int top, int width, int height, int u) {
        int half = height / 2;
        gui.drawTexturedModalRect(left, top, u, 0, width, half);
        gui.drawTexturedModalRect(left, top + half, u, WINDOW_HEIGHT - (height - half), width, height - half);
    }

    /** The surface of the window over something else. */
    public static void drawSurface(int left, int top, int width, int height) {
        bind();
        fill(left, top, width, height);
    }

    private static void fill(int left, int top, int width, int height) {
        Gui.func_152125_a(left, top, BORDER, BORDER, 1, 1, width, height, 256, 256);
    }

    public static void drawSlot(Gui gui, int x, int y) {
        gui.drawTexturedModalRect(x, y, CELL_U, CELL_V, SlotCell.SIZE, SlotCell.SIZE);
    }
}
