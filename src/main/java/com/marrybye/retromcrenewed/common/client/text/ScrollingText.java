package com.marrybye.retromcrenewed.common.client.text;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.common.client.gui.Clip;

/** Texts that do not fit into a button move from side to side, as in 26.4. */
public final class ScrollingText {

    private static final int MARGIN = 2;

    private ScrollingText() {}

    /** Whether the text needs more place than a button of this width has. */
    public static boolean isNeeded(FontRenderer font, String text, int width) {
        return ModernFont.isEnabled() && font.getStringWidth(text) > width - 2 * MARGIN;
    }

    public static void draw(FontRenderer font, String text, int x, int y, int textY, int width, int height, int color) {
        int visible = width - 2 * MARGIN;
        int hidden = font.getStringWidth(text) - visible;
        double seconds = Minecraft.getSystemTime() / 1000.0D;
        double period = Math.max(hidden * 0.5D, 3.0D);
        double position = Math.sin(Math.PI / 2.0D * Math.cos(Math.PI * 2.0D * seconds / period)) / 2.0D + 0.5D;

        Clip.draw(
            x + MARGIN,
            y,
            visible,
            height,
            () -> font.drawStringWithShadow(text, x + MARGIN - (int) (position * hidden), textY, color));
    }
}
