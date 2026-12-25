package com.marrybye.retromcrenewed.common.client.render;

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

/** An icon without a file of its own, painted while the atlas is built. */
public abstract class PaintedSprite extends TextureAtlasSprite {

    private static final ModuleLogger LOG = new ModuleLogger("textures", () -> false);

    /** Only the block atlas has mipmaps and anisotropic filtering. */
    private final boolean forBlocks;

    protected PaintedSprite(String name, boolean forBlocks) {
        super(name);
        this.forBlocks = forBlocks;
    }

    protected abstract BufferedImage paint(IResourceManager manager) throws IOException;

    @Override
    public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
        return true;
    }

    /** Returns false, which asks the atlas to stitch this sprite like any other. */
    @Override
    public boolean load(IResourceManager manager, ResourceLocation location) {
        BufferedImage image;
        try {
            image = this.paint(manager);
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

    public static BufferedImage read(IResourceManager manager, ResourceLocation location) throws IOException {
        try (InputStream stream = manager.getResource(location)
            .getInputStream()) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) throw new IOException("Unreadable image " + location);
            return image;
        }
    }
}
