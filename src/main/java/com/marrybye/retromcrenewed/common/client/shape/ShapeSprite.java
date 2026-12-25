package com.marrybye.retromcrenewed.common.client.shape;

import java.awt.image.BufferedImage;
import java.io.IOException;

import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.client.render.PaintedSprite;

/** A pattern of 26.4 in the colours of a material. */
final class ShapeSprite extends PaintedSprite {

    private static final ResourceLocation STONE = new ResourceLocation("textures/blocks/stone.png");

    private final ResourceLocation material;
    private final ResourceLocation pattern;

    ShapeSprite(String name, ResourceLocation material, ResourceLocation pattern, boolean forBlocks) {
        super(name, forBlocks);
        this.material = material;
        this.pattern = pattern;
    }

    @Override
    protected BufferedImage paint(IResourceManager manager) throws IOException {
        return ShapeTexture.paint(this.readMaterial(manager), read(manager, this.pattern));
    }

    /** Blocks drawn by code of their own have no file to read. */
    private BufferedImage readMaterial(IResourceManager manager) throws IOException {
        try {
            return read(manager, this.material);
        } catch (IOException e) {
            return read(manager, STONE);
        }
    }
}
