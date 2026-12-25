package com.marrybye.retromcrenewed.common.client.render;

import org.lwjgl.opengl.GL11;

/**
 * The left hand is drawn as a mirror image of the right one. As in 26.4 only the place of an item is mirrored, not the
 * item: a model has to be mirrored once more, which flat ones do not need because they are the same from both sides.
 */
public final class HandMirror {

    private static boolean left;
    private static boolean active;

    private HandMirror() {}

    /** Whether the left hand is drawn. */
    public static boolean isLeft() {
        return left;
    }

    public static void begin() {
        GL11.glPushMatrix();
        start();
    }

    public static void end() {
        stop();
        GL11.glPopMatrix();
    }

    /** Like {@link #begin}, for a matrix that somebody else restores before {@link #stop}. */
    public static void start() {
        left = true;
        flip(true);
    }

    public static void stop() {
        left = false;
        active = false;
        GL11.glFrontFace(GL11.GL_CCW);
    }

    public static boolean isActive() {
        return active;
    }

    private static void flip(boolean mirrored) {
        GL11.glScalef(-1.0F, 1.0F, 1.0F);
        GL11.glFrontFace(mirrored ? GL11.GL_CW : GL11.GL_CCW);
        active = mirrored;
    }

    /** Draws a model around the origin as it is, although its place is mirrored. */
    public static void drawUnmirrored(Runnable model) {
        if (!active) {
            model.run();
            return;
        }
        GL11.glPushMatrix();
        flip(false);
        model.run();
        flip(true);
        GL11.glPopMatrix();
    }
}
