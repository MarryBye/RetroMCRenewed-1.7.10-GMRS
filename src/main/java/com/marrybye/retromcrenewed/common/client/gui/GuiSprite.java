package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** A picture of 26.4 with a border that keeps its size, while the middle is repeated. */
public final class GuiSprite {

    private final ResourceLocation texture;
    private final int width;
    private final int height;
    private final int border;
    private final int bottomBorder;

    /** One that is among the assets of the mod, for things that 1.7.10 does not have at all. */
    public static GuiSprite own(String name, int width, int height, int border) {
        return new GuiSprite(new ResourceLocation(RetroMCRenewed.MODID, path(name)), width, height, border, border);
    }

    public static GuiSprite own(String name, int width, int height, int border, int bottomBorder) {
        return new GuiSprite(
            new ResourceLocation(RetroMCRenewed.MODID, path(name)),
            width,
            height,
            border,
            bottomBorder);
    }

    private static String path(String name) {
        return "textures/gui/sprites/" + name + ".png";
    }

    GuiSprite(String name, int width, int height, int border) {
        this(name, width, height, border, border);
    }

    GuiSprite(String name, int width, int height, int border, int bottomBorder) {
        this(new ResourceLocation(path(name)), width, height, border, bottomBorder);
    }

    private GuiSprite(ResourceLocation texture, int width, int height, int border, int bottomBorder) {
        this.texture = texture;
        this.width = width;
        this.height = height;
        this.border = border;
        this.bottomBorder = bottomBorder;
    }

    /** Blending is on afterwards, and this texture is bound. */
    public void draw(int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(this.texture);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        int top = Math.min(this.border, height / 2);
        int bottom = Math.min(this.bottomBorder, height - top);
        row(tessellator, x, y, width, top, 0);
        int middle = this.height - this.border - this.bottomBorder;
        for (int done = top; done < height - bottom; done += middle) {
            row(tessellator, x, y + done, width, Math.min(middle, height - bottom - done), this.border);
        }
        row(tessellator, x, y + height - bottom, width, bottom, this.height - bottom);
        tessellator.draw();
    }

    private void row(Tessellator tessellator, int x, int y, int width, int height, int v) {
        if (height <= 0) return;
        int side = Math.min(this.border, width / 2);
        quad(tessellator, x, y, side, height, 0, v);
        int middle = this.width - 2 * this.border;
        for (int done = side; done < width - side; done += middle) {
            quad(tessellator, x + done, y, Math.min(middle, width - side - done), height, this.border, v);
        }
        quad(tessellator, x + width - side, y, side, height, this.width - side, v);
    }

    private void quad(Tessellator tessellator, int x, int y, int width, int height, int u, int v) {
        double left = (double) u / this.width;
        double right = (double) (u + width) / this.width;
        double top = (double) v / this.height;
        double bottom = (double) (v + height) / this.height;
        tessellator.addVertexWithUV(x, y + height, 0.0D, left, bottom);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, right, bottom);
        tessellator.addVertexWithUV(x + width, y, 0.0D, right, top);
        tessellator.addVertexWithUV(x, y, 0.0D, left, top);
    }
}
