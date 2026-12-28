package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.drawable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

public class DrawableResource {

    private final ResourceLocation texture;
    private final int u;
    private final int v;
    private final int width;
    private final int height;
    private final int top;
    private final int bottom;
    private final int left;
    private final int right;
    private final int textureWidth;
    private final int textureHeight;

    public DrawableResource(ResourceLocation texture, int u, int v, int width, int height, int top, int bottom,
        int left, int right, int textureWidth, int textureHeight) {
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.width = width;
        this.height = height;
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public int getWidth() {
        return this.left + this.width + this.right;
    }

    public int getHeight() {
        return this.top + this.height + this.bottom;
    }

    public void draw(int x, int y) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(this.texture);
        Gui.func_146110_a(
            x + this.left,
            y + this.top,
            this.u,
            this.v,
            this.width,
            this.height,
            this.textureWidth,
            this.textureHeight);
    }
}
