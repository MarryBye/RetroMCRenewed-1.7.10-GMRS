package com.marrybye.retromcrenewed.modules.textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.modules.menu.client.PanoramaRenderer;

/** What is behind the menus and lists of 26.4 instead of the dirt of 1.7.10. Follows Screen and AbstractScrollArea. */
public final class ModernMenu {

    private static final ResourceLocation MENU = texture("menu_background");
    private static final ResourceLocation MENU_IN_WORLD = texture("inworld_menu_background");
    private static final ResourceLocation LIST = texture("menu_list_background");
    private static final ResourceLocation LIST_IN_WORLD = texture("inworld_menu_list_background");
    private static final ResourceLocation HEADER = texture("header_separator");
    private static final ResourceLocation HEADER_IN_WORLD = texture("inworld_header_separator");
    private static final ResourceLocation FOOTER = texture("footer_separator");
    private static final ResourceLocation FOOTER_IN_WORLD = texture("inworld_footer_separator");

    static boolean active;

    private ModernMenu() {}

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("textures/gui/" + name + ".png");
    }

    public static boolean isActive() {
        return active;
    }

    private static boolean inWorld() {
        return Minecraft.getMinecraft().theWorld != null;
    }

    /** Screens that belong to something in the world, see Screen.isInGameUi. They only make the world darker. */
    public static boolean isInGame(GuiScreen screen) {
        return screen instanceof GuiContainer || screen instanceof GuiScreenBook
            || screen instanceof GuiEditSign
            || screen instanceof GuiCommandBlock;
    }

    public static void drawBackground(int width, int height) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        if (!inWorld()) PanoramaRenderer.render();
        MenuBlur.apply();
        tile(inWorld() ? MENU_IN_WORLD : MENU, 0, 0, width, height, 0, 32);
    }

    public static void drawListBackground(int left, int top, int right, int bottom, int scrolled) {
        tile(inWorld() ? LIST_IN_WORLD : LIST, left, top, right - left, bottom - top, scrolled, 32);
    }

    public static void drawScrollbar(int x, int top, int bottom, int contentHeight, int maxScroll, float scrolled) {
        if (maxScroll <= 0) return;
        int height = bottom - top;
        int handle = Math.min(Math.max(height * height / contentHeight, 32), height - 8);
        int y = Math.max((int) scrolled * (height - handle) / maxScroll + top, top);
        ModernGui.SCROLLER_BACKGROUND.draw(x, top, 6, height);
        ModernGui.SCROLLER.draw(x, y, 6, handle);
    }

    public static void drawSeparators(int left, int top, int right, int bottom) {
        tile(inWorld() ? HEADER_IN_WORLD : HEADER, left, top - 2, right - left, 2, 0, 2);
        tile(inWorld() ? FOOTER_IN_WORLD : FOOTER, left, bottom, right - left, 2, 0, 2);
    }

    /** Lists of 1.7.10 cover with dirt what sticks out of them. That is not possible in front of a picture. */
    public static void startClipping(int left, int top, int right, int bottom) {
        Minecraft minecraft = Minecraft.getMinecraft();
        int scale = new ScaledResolution(minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
            left * scale,
            minecraft.displayHeight - bottom * scale,
            Math.max(0, right - left) * scale,
            Math.max(0, bottom - top) * scale);
    }

    public static void stopClipping() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    /** All these textures are 32 pixels wide on the screen and are repeated. */
    private static void tile(ResourceLocation texture, int x, int y, int width, int height, int scrolled,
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
