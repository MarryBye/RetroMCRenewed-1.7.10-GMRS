package com.marrybye.retromcrenewed.common.client.shape;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;

/** A pattern of 26.4 in the colours of a material, painted while the atlas is built. */
final class ShapeSprite extends TextureAtlasSprite {

    private static final ModuleLogger LOG = new ModuleLogger("shapes", () -> false);
    private static final ResourceLocation STONE = new ResourceLocation("textures/blocks/stone.png");

    private final ResourceLocation material;
    private final ResourceLocation pattern;
    /** Only the block atlas has mipmaps and anisotropic filtering. */
    private final boolean forBlocks;

    ShapeSprite(String name, ResourceLocation material, ResourceLocation pattern, boolean forBlocks) {
        super(name);
        this.material = material;
        this.pattern = pattern;
        this.forBlocks = forBlocks;
    }

    @Override
    public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
        return true;
    }

    /** Returns false, which asks the atlas to stitch this sprite like any other. */
    @Override
    public boolean load(IResourceManager manager, ResourceLocation location) {
        BufferedImage image;
        try {
            image = ShapeTexture.paint(readMaterial(manager), read(manager, this.pattern));
        } catch (IOException e) {
            LOG.error("Cannot paint " + this.getIconName(), e);
            image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        }
        GameSettings settings = Minecraft.getMinecraft().gameSettings;
        BufferedImage[] levels = new BufferedImage[this.forBlocks ? 1 + settings.mipmapLevels : 1];
        levels[0] = image;
        this.loadSprite(levels, null, this.forBlocks && settings.anisotropicFiltering > 1);
        return false;
    }

    /** Blocks drawn by code of their own have no file to read. */
    private BufferedImage readMaterial(IResourceManager manager) throws IOException {
        try {
            return read(manager, this.material);
        } catch (IOException e) {
            return read(manager, STONE);
        }
    }

    private static BufferedImage read(IResourceManager manager, ResourceLocation location) throws IOException {
        try (InputStream stream = manager.getResource(location)
            .getInputStream()) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) throw new IOException("Unreadable image " + location);
            return image;
        }
    }
}
