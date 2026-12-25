package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.banners.client.BannerRenderer;

/** The patterns of the loom. */
class UiPatternGrid extends UiSelectionGrid<BannerPattern> {

    private static final int ICON_BACKGROUND = 0xFF474F52;

    UiPatternGrid(IntConsumer onSelect) {
        super("loom", "pattern", 14, 14, 4, 3, onSelect);
    }

    @Override
    void drawEntry(Minecraft mc, BannerPattern pattern, int x, int y) {
        Gui.drawRect(x + 4, y + 2, x + 9, y + 12, ICON_BACKGROUND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawFlag(mc, BannerRenderer.getPatternTexture(pattern), x + 4, y + 2, 5, 10);
    }

    /** Draws the front of the flag from a banner texture with the current colour. */
    static void drawFlag(Minecraft mc, ResourceLocation texture, int x, int y, int width, int height) {
        GL11.glEnable(GL11.GL_BLEND);
        mc.getTextureManager()
            .bindTexture(texture);
        Gui.func_152125_a(x, y, 1.0F, 1.0F, 20, 40, width, height, 64.0F, 64.0F);
    }
}
