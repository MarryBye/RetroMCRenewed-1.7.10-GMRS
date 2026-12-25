package com.marrybye.retromcrenewed.modules.text.client;

import java.nio.IntBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Texts that do not fit into a button move from side to side, as in 26.4. */
public final class ScrollingText {

    private static final int MARGIN = 2;
    /** OpenGL always wants place for sixteen numbers. */
    private static final IntBuffer OUTER = BufferUtils.createIntBuffer(16);

    private ScrollingText() {}

    /** Whether the text needs more place than a button of this width has. */
    public static boolean isNeeded(FontRenderer font, String text, int width) {
        return TextConfig.modernFont && font.getStringWidth(text) > width - 2 * MARGIN;
    }

    public static void draw(FontRenderer font, String text, int x, int y, int textY, int width, int height, int color) {
        int visible = width - 2 * MARGIN;
        int hidden = font.getStringWidth(text) - visible;
        double seconds = Minecraft.getSystemTime() / 1000.0D;
        double period = Math.max(hidden * 0.5D, 3.0D);
        double position = Math.sin(Math.PI / 2.0D * Math.cos(Math.PI * 2.0D * seconds / period)) / 2.0D + 0.5D;

        Minecraft minecraft = Minecraft.getMinecraft();
        int scale = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaleFactor();
        int left = (x + MARGIN) * scale;
        int right = left + visible * scale;
        int bottom = minecraft.displayHeight - (y + height) * scale;
        int top = bottom + height * scale;
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        if (GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)) {
            // A button in a list, which must not leave the list.
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, OUTER);
            left = Math.max(left, OUTER.get(0));
            bottom = Math.max(bottom, OUTER.get(1));
            right = Math.min(right, OUTER.get(0) + OUTER.get(2));
            top = Math.min(top, OUTER.get(1) + OUTER.get(3));
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(left, bottom, Math.max(0, right - left), Math.max(0, top - bottom));
        font.drawStringWithShadow(text, x + MARGIN - (int) (position * hidden), textY, color);
        GL11.glPopAttrib();
    }
}
