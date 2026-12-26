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

    /** Its texture is bound afterwards, for {@link #drawSlot}. */
    public static void draw(Gui gui, int left, int top, int width, int height) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(WINDOW);
        int halfWidth = width / 2;
        int halfHeight = height / 2;
        int farU = WINDOW_WIDTH - (width - halfWidth);
        int farV = WINDOW_HEIGHT - (height - halfHeight);
        // Quarters of the window, whose middle is covered below.
        gui.drawTexturedModalRect(left, top, 0, 0, halfWidth, halfHeight);
        gui.drawTexturedModalRect(left + halfWidth, top, farU, 0, width - halfWidth, halfHeight);
        gui.drawTexturedModalRect(left, top + halfHeight, 0, farV, halfWidth, height - halfHeight);
        gui.drawTexturedModalRect(
            left + halfWidth,
            top + halfHeight,
            farU,
            farV,
            width - halfWidth,
            height - halfHeight);
        for (int x = left + BORDER; x < left + width - BORDER; x += BORDER / 2) {
            for (int y = top + BORDER; y < top + height - BORDER; y += BORDER / 2)
                gui.drawTexturedModalRect(x, y, BORDER, BORDER, BORDER / 2, BORDER / 2);
        }
    }

    public static void drawSlot(Gui gui, int x, int y) {
        gui.drawTexturedModalRect(x, y, CELL_U, CELL_V, SlotCell.SIZE, SlotCell.SIZE);
    }
}
