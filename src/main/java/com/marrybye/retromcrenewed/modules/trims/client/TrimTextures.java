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

        private Painted(String pattern, String palette) {
            this.pattern = pattern;
            this.palette = palette;
        }

        @Override
        public void loadTexture(IResourceManager manager) throws IOException {
            TextureUtil.uploadTextureImage(this.getGlTextureId(), paint(manager, this.pattern, this.palette));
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

    /** The texture that is drawn over the armour. */
    static ResourceLocation get(ArmorTrim trim, boolean leggings, boolean darker) {
        String pattern = "entity/humanoid" + (leggings ? "_leggings/" : "/") + trim.pattern.getName();
        String palette = getPalette(trim.material, darker);
        return ON_ARMOR.computeIfAbsent(pattern + "/" + palette, name -> {
            ResourceLocation location = new ResourceLocation(RetroMCRenewed.MODID, "trims/" + name);
            Minecraft.getMinecraft()
                .getTextureManager()
                .loadTexture(location, new Painted(pattern, palette));
            return location;
        });
    }
}
