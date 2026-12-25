package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.PaintedSprite;

/**
 * The outline of an item in an empty slot, as the pictures {@code container/slot} of 26.4 have it. It is made from the
 * icon, so items of other mods have one too.
 */
public final class SlotOutline {

    /** The colour of all pictures there. */
    private static final int COLOR = 0xFF555555;

    /** Null for icons without a file. */
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

    private SlotOutline() {}

    /** Other resource packs have other icons. */
    public static void clear() {
        for (ResourceLocation texture : TEXTURES.values()) if (texture != null) Minecraft.getMinecraft()
            .getTextureManager()
            .deleteTexture(texture);
        TEXTURES.clear();
    }

    public static void draw(ItemStack stack, int x, int y) {
        IIcon icon = stack.getIconIndex();
        if (icon == null) return;
        String name = icon.getIconName();
        ResourceLocation texture = TEXTURES.computeIfAbsent(name, key -> create(key, stack.getItemSpriteNumber()));
        if (texture == null) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, 1);
        Gui.func_146110_a(x, y, 0, 0, 16, 16, 16, 16);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static ResourceLocation create(String icon, int sheet) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourceLocation name = new ResourceLocation(icon);
        ResourceLocation file = new ResourceLocation(
            name.getResourceDomain(),
            (sheet == 0 ? "textures/blocks/" : "textures/items/") + name.getResourcePath() + ".png");
        try {
            BufferedImage outline = trace(PaintedSprite.read(mc.getResourceManager(), file));
            return mc.getTextureManager()
                .getDynamicTextureLocation("retromcrenewed_outline", new DynamicTexture(outline));
        } catch (IOException e) {
            return null;
        }
    }

    /** The pixels at the edge of the item, of the first frame. */
    static BufferedImage trace(BufferedImage image) {
        int size = Math.min(image.getWidth(), image.getHeight());
        BufferedImage outline = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            boolean isInside = isSolid(image, size, x - 1, y) && isSolid(image, size, x + 1, y)
                && isSolid(image, size, x, y - 1)
                && isSolid(image, size, x, y + 1);
            if (isSolid(image, size, x, y) && !isInside) outline.setRGB(x, y, COLOR);
        }
        return outline;
    }

    private static boolean isSolid(BufferedImage image, int size, int x, int y) {
        return x >= 0 && y >= 0 && x < size && y < size && image.getRGB(x, y) >>> 24 > 25;
    }
}
