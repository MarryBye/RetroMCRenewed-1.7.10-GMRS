package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.drawable;

import net.minecraft.util.ResourceLocation;

public class DrawableBuilder {

    private static final int USUAL_SIZE = 256;

    private final ResourceLocation texture;
    private final int u;
    private final int v;
    private final int width;
    private final int height;
    private int textureWidth = USUAL_SIZE;
    private int textureHeight = USUAL_SIZE;
    private int top;
    private int bottom;
    private int left;
    private int right;

    public DrawableBuilder(ResourceLocation texture, int u, int v, int width, int height) {
        this.texture = texture;
        this.u = u;
        this.v = v;
        this.width = width;
        this.height = height;
    }

    public DrawableBuilder(String texture, int u, int v, int width, int height) {
        this(new ResourceLocation(texture), u, v, width, height);
    }

    public DrawableBuilder setTextureSize(int width, int height) {
        this.textureWidth = width;
        this.textureHeight = height;
        return this;
    }

    public DrawableBuilder addPadding(int top, int bottom, int left, int right) {
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
        return this;
    }

    public DrawableResource build() {
        return new DrawableResource(
            this.texture,
            this.u,
            this.v,
            this.width,
            this.height,
            this.top,
            this.bottom,
            this.left,
            this.right,
            this.textureWidth,
            this.textureHeight);
    }
}
