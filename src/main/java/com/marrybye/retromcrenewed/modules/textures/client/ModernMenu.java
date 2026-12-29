package com.marrybye.retromcrenewed.modules.textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.IWindowScreen;
import com.marrybye.retromcrenewed.common.client.gui.MenuTextures;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;

/** What is behind the menus and lists of 26.4 instead of the dirt of 1.7.10. Follows Screen and AbstractScrollArea. */
public final class ModernMenu {

    private static final ResourceLocation MENU = texture("menu_background");
    private static final ResourceLocation MENU_IN_WORLD = texture("inworld_menu_background");
    private static final ResourceLocation LIST = texture("menu_list_background");
    private static final ResourceLocation LIST_IN_WORLD = texture("inworld_menu_list_background");

    private static Runnable panorama = () -> {};
    static boolean active;

    private ModernMenu() {}

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("textures/gui/" + name + ".png");
    }

    /** What is behind the menus while no world is open. */
    public static void setPanorama(Runnable renderer) {
        panorama = renderer;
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
            || screen instanceof GuiCommandBlock
            || screen instanceof IWindowScreen;
    }

    /** Before the world gets darker behind a window. */
    public static void drawBehindWindow() {
        if (TexturesConfig.blurBehindWindows) MenuBlur.apply();
    }

    public static void drawBackground(int width, int height) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        if (!inWorld()) panorama.run();
        MenuBlur.apply();
        MenuTextures.tile(inWorld() ? MENU_IN_WORLD : MENU, 0, 0, width, height, 0, 32);
    }

    public static void drawListBackground(int left, int top, int right, int bottom, int scrolled) {
        MenuTextures.tile(inWorld() ? LIST_IN_WORLD : LIST, left, top, right - left, bottom - top, scrolled, 32);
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
        MenuTextures.drawHeaderSeparator(left, right, top);
        MenuTextures.drawFooterSeparator(left, right, bottom);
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
}
