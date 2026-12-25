package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** The repeated textures of the menus of 26.4, see Screen. */
public final class MenuTextures {

    private static final ResourceLocation HEADER = texture("header_separator");
    private static final ResourceLocation HEADER_IN_WORLD = texture("inworld_header_separator");
    private static final ResourceLocation FOOTER = texture("footer_separator");
    private static final ResourceLocation FOOTER_IN_WORLD = texture("inworld_footer_separator");

    private MenuTextures() {}

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("textures/gui/" + name + ".png");
    }

    private static boolean inWorld() {
        return Minecraft.getMinecraft().theWorld != null;
    }

    /** The line above something that begins at this height. */
    public static void drawHeaderSeparator(int left, int right, int y) {
        tile(inWorld() ? HEADER_IN_WORLD : HEADER, left, y - 2, right - left, 2, 0, 2);
    }

    public static void drawFooterSeparator(int left, int right, int y) {
        tile(inWorld() ? FOOTER_IN_WORLD : FOOTER, left, y, right - left, 2, 0, 2);
    }

    /** All these textures are 32 pixels wide on the screen and are repeated. */
    public static void tile(ResourceLocation texture, int x, int y, int width, int height, int scrolled,
        int textureHeight) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        double right = width / 32.0D;
        double top = (double) scrolled / textureHeight;
        double bottom = (double) (scrolled + height) / textureHeight;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorOpaque_I(0xFFFFFF);
        tessellator.addVertexWithUV(x, y + height, 0.0D, 0.0D, bottom);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, right, bottom);
        tessellator.addVertexWithUV(x + width, y, 0.0D, right, top);
        tessellator.addVertexWithUV(x, y, 0.0D, 0.0D, top);
        tessellator.draw();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
