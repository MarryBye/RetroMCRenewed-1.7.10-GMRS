package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.gui.Gui;

/** The raised and sunken surfaces of the screens with slots, for what their textures have no picture of. */
public enum Bevel {

    /** The sunken surface of a slot, also the groove of a scroll bar. */
    SLOT(0, 0xFF373737, 0xFF8B8B8B, 0xFFFFFFFF),
    /** The raised surface of a window. */
    RAISED(0, 0xFFFFFFFF, 0xFFC6C6C6, 0xFF555555),
    RAISED_LIGHT(0, 0xFFFFFFFF, 0xFFDADADA, 0xFF555555),
    /** The handles of switches. */
    KNOB(0, 0xFFC6C6C6, 0xFF8B8B8B, 0xFF555555),
    KNOB_HOVERED(0, 0xFFE6E6E6, 0xFF8B8B8B, 0xFF555555),
    BUTTON(0xFF555555, 0xFFC8C8C8, 0xFFA0A0A0, 0xFFA0A0A0),
    BUTTON_HOVERED(0xFF555555, 0xFFE8E8E8, 0xFFB8B8B8, 0xFFB8B8B8),
    BUTTON_SELECTED(0xFF373737, 0xFFFFFFFF, 0xFFDADADA, 0xFFDADADA),
    BUTTON_DISABLED(0, 0xFF606060, 0xFF9A9A9A, 0xFFD8D8D8),
    /** Something has just gone into it. */
    BUTTON_LIT(0xFFB89E68, 0xFFFFF3D4, 0xFFEEDBA8, 0xFFEEDBA8);

    private final int outline;
    private final int topLeft;
    private final int face;
    private final int bottomRight;

    /** @param outline 0 for none */
    Bevel(int outline, int topLeft, int face, int bottomRight) {
        this.outline = outline;
        this.topLeft = topLeft;
        this.face = face;
        this.bottomRight = bottomRight;
    }

    public void draw(int x, int y, int width, int height) {
        int right = x + width;
        int bottom = y + height;
        if (this.outline != 0) {
            Gui.drawRect(x++, y++, right--, bottom--, this.outline);
        }
        Gui.drawRect(x, y, right, bottom, this.face);
        Gui.drawRect(x, y, right - 1, y + 1, this.topLeft);
        Gui.drawRect(x, y + 1, x + 1, bottom - 1, this.topLeft);
        Gui.drawRect(x + 1, bottom - 1, right, bottom, this.bottomRight);
        Gui.drawRect(right - 1, y + 1, right, bottom - 1, this.bottomRight);
    }

    /** An area of one colour with a line around it. */
    public static void drawBox(int x, int y, int width, int height, int fill, int outline) {
        Gui.drawRect(x, y, x + width, y + height, fill);
        drawOutline(x, y, width, height, outline);
    }

    /** A line of one pixel around an area, inside of it. */
    public static void drawOutline(int x, int y, int width, int height, int color) {
        Gui.drawRect(x, y, x + width, y + 1, color);
        Gui.drawRect(x, y + height - 1, x + width, y + height, color);
        Gui.drawRect(x, y + 1, x + 1, y + height - 1, color);
        Gui.drawRect(x + width - 1, y + 1, x + width, y + height - 1, color);
    }
}
