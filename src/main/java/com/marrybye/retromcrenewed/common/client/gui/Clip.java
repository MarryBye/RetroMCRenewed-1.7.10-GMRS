package com.marrybye.retromcrenewed.common.client.gui;

import java.nio.IntBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Draws only inside of a part of the screen, and inside of what limits the drawing already. */
public final class Clip {

    private static final IntBuffer OUTER = BufferUtils.createIntBuffer(16);

    private Clip() {}

    /** The place is in the units of screens. */
    public static void draw(int x, int y, int width, int height, Runnable drawing) {
        Minecraft minecraft = Minecraft.getMinecraft();
        int scale = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaleFactor();
        int left = x * scale;
        int right = left + width * scale;
        int bottom = minecraft.displayHeight - (y + height) * scale;
        int top = bottom + height * scale;
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        if (GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)) {
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, OUTER);
            left = Math.max(left, OUTER.get(0));
            bottom = Math.max(bottom, OUTER.get(1));
            right = Math.min(right, OUTER.get(0) + OUTER.get(2));
            top = Math.min(top, OUTER.get(1) + OUTER.get(3));
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(left, bottom, Math.max(0, right - left), Math.max(0, top - bottom));
        try {
            drawing.run();
        } finally {
            GL11.glPopAttrib();
        }
    }
}
