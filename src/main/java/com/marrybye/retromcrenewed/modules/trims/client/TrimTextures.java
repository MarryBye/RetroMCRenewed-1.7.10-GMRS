package com.marrybye.retromcrenewed.modules.trims.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.render.PaintedSprite;
import com.marrybye.retromcrenewed.modules.trims.ArmorTrim;
import com.marrybye.retromcrenewed.modules.trims.TrimMaterial;

/** The palettes of 26.4: patterns are drawn in the eight greys of a base palette, each material replaces them. */
final class TrimTextures {

    private static final String FOLDER = "textures/trims/";
    private static final int RGB = 0xFFFFFF;

    /** A pattern as it lies on the armour. Resource packs reload it like every texture. */
    private static final class Painted extends AbstractTexture {

        private final String pattern;
        private final String palette;
        private final ResourceLocation armor;

        private Painted(String pattern, String palette, ResourceLocation armor) {
            this.pattern = pattern;
            this.palette = palette;
            this.armor = armor;
        }

        @Override
        public void loadTexture(IResourceManager manager) throws IOException {
            BufferedImage image = paint(manager, this.pattern, this.palette);
            if (this.armor != null) cut(image, manager, this.armor);
            TextureUtil.uploadTextureImage(this.getGlTextureId(), image);
        }
    }

    private static final Map<String, ResourceLocation> ON_ARMOR = new HashMap<>();

    private TrimTextures() {}

    static String getPalette(TrimMaterial material, boolean darker) {
        return material.getName() + (darker ? "_darker" : "");
    }

    static BufferedImage paint(IResourceManager manager, String pattern, String palette) throws IOException {
        BufferedImage base = read(manager, "palettes/base");
        BufferedImage colors = read(manager, "palettes/" + palette);
        Map<Integer, Integer> replaced = new HashMap<>();
        for (int x = 0; x < Math.min(base.getWidth(), colors.getWidth()); ++x)
            replaced.put(base.getRGB(x, 0) & RGB, colors.getRGB(x, 0) & RGB);
        BufferedImage grey = read(manager, pattern);
        BufferedImage result = new BufferedImage(grey.getWidth(), grey.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < grey.getHeight(); ++y) {
            for (int x = 0; x < grey.getWidth(); ++x) {
                int pixel = grey.getRGB(x, y);
                result.setRGB(x, y, pixel & ~RGB | replaced.getOrDefault(pixel & RGB, pixel & RGB));
            }
        }
        return result;
    }

    private static BufferedImage read(IResourceManager manager, String name) throws IOException {
        return PaintedSprite.read(manager, new ResourceLocation(RetroMCRenewed.MODID, FOLDER + name + ".png"));
    }

    /**
     * Armour of other mods may be smaller than that of the game, for example only a belt. The trim must not float in
     * the
     * air next to it. One pixel around the armour stays, as patterns also cross the gaps of chain mail.
     */
    private static void cut(BufferedImage trim, IResourceManager manager, ResourceLocation armor) {
        BufferedImage shape;
        try {
            shape = PaintedSprite.read(manager, armor);
        } catch (IOException e) {
            // A texture that its mod paints itself.
            return;
        }
        int width = trim.getWidth();
        int height = trim.getHeight();
        if (shape.getWidth() * height != shape.getHeight() * width) return;
        boolean[] solid = new boolean[width * height];
        for (int y = 0; y < shape.getHeight(); ++y) {
            for (int x = 0; x < shape.getWidth(); ++x) {
                if (shape.getRGB(x, y) >>> 24 == 0) continue;
                int column = x * width / shape.getWidth();
                solid[y * height / shape.getHeight() * width + column] = true;
            }
        }
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) if (!isNear(solid, width, height, x, y)) trim.setRGB(x, y, 0);
        }
    }

    private static boolean isNear(boolean[] solid, int width, int height, int x, int y) {
        for (int row = Math.max(0, y - 1); row <= Math.min(height - 1, y + 1); ++row) {
            for (int column = Math.max(0, x - 1); column <= Math.min(width - 1, x + 1); ++column)
                if (solid[row * width + column]) return true;
        }
        return false;
    }

    /** The texture that is drawn over the armour. */
    static ResourceLocation get(ArmorTrim trim, boolean leggings, boolean darker, ResourceLocation armor) {
        String pattern = "entity/humanoid" + (leggings ? "_leggings/" : "/") + trim.pattern.getName();
        String palette = getPalette(trim.material, darker);
        String domain = armor.getResourceDomain();
        boolean foreign = !domain.equals("minecraft") && !domain.equals(RetroMCRenewed.MODID);
        String key = pattern + "/" + palette + (foreign ? "/" + domain + "/" + armor.getResourcePath() : "");
        return ON_ARMOR.computeIfAbsent(key, name -> {
            ResourceLocation location = new ResourceLocation(RetroMCRenewed.MODID, "trims/" + name);
            Minecraft.getMinecraft()
                .getTextureManager()
                .loadTexture(location, new Painted(pattern, palette, foreign ? armor : null));
            return location;
        });
    }
}
