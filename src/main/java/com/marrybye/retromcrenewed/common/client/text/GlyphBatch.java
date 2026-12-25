package com.marrybye.retromcrenewed.common.client.text;

import java.util.Arrays;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.mixins.early.common.client.TessellatorAccessor;

/**
 * Collects the letters of one string, so that all of the same colour are drawn at once. 1.7.10 binds a texture and
 * starts a new shape for every letter. Renderers that do not call {@link #begin()} still draw letter by letter.
 */
public final class GlyphBatch {

    private static final int CORNERS = 4;
    /** x, y, u and v. */
    private static final int NUMBERS = 4;

    private static float[] corners = new float[CORNERS * NUMBERS * 64];
    private static int used;
    private static boolean collecting;
    private static ResourceLocation texture;

    private GlyphBatch() {}

    public static void begin() {
        collecting = true;
    }

    public static void end() {
        flush();
        collecting = false;
    }

    /** Has to be called before the colour changes. */
    public static void flush() {
        if (used == 0) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        Tessellator tessellator = Tessellator.instance;
        if (((TessellatorAccessor) tessellator).common$isDrawing()) drawDirectly();
        else {
            tessellator.startDrawingQuads();
            for (int i = 0; i < used; i += NUMBERS)
                tessellator.addVertexWithUV(corners[i], corners[i + 1], 0, corners[i + 2], corners[i + 3]);
            tessellator.draw();
        }
        used = 0;
    }

    /** For a text that is drawn while something else is being put together. */
    private static void drawDirectly() {
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < used; i += NUMBERS) {
            GL11.glTexCoord2f(corners[i + 2], corners[i + 3]);
            GL11.glVertex3f(corners[i], corners[i + 1], 0);
        }
        GL11.glEnd();
    }

    /** @param topShift how far an italic letter leans at its top, and at its bottom */
    static void add(Glyph glyph, float left, float top, float right, float bottom, float topShift, float bottomShift) {
        if (used > 0 && !glyph.texture.equals(texture)) flush();
        texture = glyph.texture;
        if (used + CORNERS * NUMBERS > corners.length) corners = Arrays.copyOf(corners, corners.length * 2);
        corner(left + topShift, top, glyph.minU, glyph.minV);
        corner(left + bottomShift, bottom, glyph.minU, glyph.maxV);
        corner(right + bottomShift, bottom, glyph.maxU, glyph.maxV);
        corner(right + topShift, top, glyph.maxU, glyph.minV);
        if (!collecting) flush();
    }

    private static void corner(float x, float y, float u, float v) {
        corners[used++] = x;
        corners[used++] = y;
        corners[used++] = u;
        corners[used++] = v;
    }
}
