package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.gui;

import java.awt.Dimension;
import java.awt.Point;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;

public class GuiDraw {

    /** A line of a tooltip that draws itself. */
    public interface ITooltipLineHandler {

        Dimension getSize();

        void draw(int x, int y);
    }

    public static class GuiHook extends Gui {

        public void setZLevel(float z) {
            this.zLevel = z;
        }

        public float getZLevel() {
            return this.zLevel;
        }

        public void incZLevel(float z) {
            this.zLevel += z;
        }

        @Override
        public void drawGradientRect(int left, int top, int right, int bottom, int from, int to) {
            super.drawGradientRect(left, top, right, bottom, from, to);
        }
    }

    /** Where the lowest thing and the longest text end that were drawn; read by our side. */
    public static int lowest;
    public static int widest;
    public static final GuiHook gui = new GuiHook();
    public static FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
    public static TextureManager renderEngine = Minecraft.getMinecraft().renderEngine;

    public static void drawRect(int x, int y, int w, int h, int colour) {
        drawGradientRect(x, y, w, h, colour, colour);
    }

    public static void drawGradientRect(int x, int y, int w, int h, int colour1, int colour2) {
        gui.drawGradientRect(x, y, x + w, y + h, colour1, colour2);
    }

    public static void drawTexturedModalRect(int x, int y, int tx, int ty, int w, int h) {
        lowest = Math.max(lowest, y + h);
        gui.drawTexturedModalRect(x, y, tx, ty, w, h);
    }

    public static void drawString(String text, int x, int y, int colour, boolean shadow) {
        lowest = Math.max(lowest, y + 8);
        widest = Math.max(widest, x + getStringWidth(text));
        Minecraft.getMinecraft().fontRenderer.drawString(text, x, y, colour, shadow);
    }

    public static void drawString(String text, int x, int y, int colour) {
        drawString(text, x, y, colour, true);
    }

    public static void drawStringC(String text, int x, int y, int w, int h, int colour, boolean shadow) {
        drawString(text, x + (w - getStringWidth(text)) / 2, y + (h - 8) / 2, colour, shadow);
    }

    public static void drawStringC(String text, int x, int y, int w, int h, int colour) {
        drawStringC(text, x, y, w, h, colour, true);
    }

    public static void drawStringC(String text, int x, int y, int colour, boolean shadow) {
        drawString(text, x - getStringWidth(text) / 2, y, colour, shadow);
    }

    public static void drawStringC(String text, int x, int y, int colour) {
        drawStringC(text, x, y, colour, true);
    }

    public static void drawStringR(String text, int x, int y, int colour, boolean shadow) {
        drawString(text, x - getStringWidth(text), y, colour, shadow);
    }

    public static void drawStringR(String text, int x, int y, int colour) {
        drawStringR(text, x, y, colour, true);
    }

    public static int getStringWidth(String text) {
        return text == null || text.isEmpty() ? 0 : Minecraft.getMinecraft().fontRenderer.getStringWidth(text);
    }

    public static Dimension displaySize() {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution size = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        return new Dimension(size.getScaledWidth(), size.getScaledHeight());
    }

    public static Dimension displayRes() {
        Minecraft mc = Minecraft.getMinecraft();
        return new Dimension(mc.displayWidth, mc.displayHeight);
    }

    public static Point getMousePosition(int eventX, int eventY) {
        Dimension size = displaySize();
        Dimension res = displayRes();
        return new Point(eventX * size.width / res.width, size.height - eventY * size.height / res.height - 1);
    }

    public static Point getMousePosition() {
        return getMousePosition(Mouse.getX(), Mouse.getY());
    }

    public static void changeTexture(String path) {
        changeTexture(new ResourceLocation(path));
    }

    public static void changeTexture(ResourceLocation location) {
        Minecraft.getMinecraft().renderEngine.bindTexture(location);
    }

    public static void drawTip(int x, int y, String text) {
        drawMultilineTip(x, y, java.util.Collections.singletonList(text));
    }

    public static void drawMultilineTip(int x, int y, List<String> lines) {
        if (!lines.isEmpty()) Tooltips.draw(lines, x, y);
    }

    public static void drawMultilineTip(FontRenderer font, int x, int y, List<String> lines) {
        drawMultilineTip(x, y, lines);
    }
}
