package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.Bevel;

/**
 * Draws razor-sharp 1:1 native 12x12 pixel-art controller button sprites (Xbox / PlayStation / Steam Deck) from
 * {@code gamepad_icons.png} alongside 1:1 unscaled Minecraft font text in compact separated pills along the bottom.
 */
public final class GamepadPrompts {

    public static final ResourceLocation ICONS = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/gui/gamepad_icons.png");

    private static final float TEX_W = 192.0F;
    private static final float TEX_H = 36.0F;
    private static final int CELL = 12;
    private static final int PILL_H = 14;
    private static final int PILL_GAP = 6;

    private GamepadPrompts() {}

    /** Draws one 1:1 pixel-art button icon at {@code (x, y)} with dimensions {@code size x size}. */
    public static void drawIcon(GamepadStyle style, GamepadButton button, int x, int y, int size) {
        if (button == null) return;
        GamepadStyle effective = style == null ? GamepadStyle.XBOX : style;
        int col = button.ordinal();
        int row = effective.ordinal();

        float u0 = (col * CELL) / TEX_W;
        float v0 = (row * CELL) / TEX_H;
        float u1 = ((col + 1) * CELL) / TEX_W;
        float v1 = ((row + 1) * CELL) / TEX_H;

        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(ICONS);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + size, 0.0D, u0, v1);
        t.addVertexWithUV(x + size, y + size, 0.0D, u1, v1);
        t.addVertexWithUV(x + size, y, 0.0D, u1, v0);
        t.addVertexWithUV(x, y, 0.0D, u0, v0);
        t.draw();
    }

    /** What the buttons do, along the bottom of a screen. */
    /** What the hints take from the bottom of screens that make room for them. */
    public static int getHeight() {
        return InputModeManager.isGamepadMode() && GamepadConfig.showPrompts ? PILL_H + 2 * Bar.MARGIN : 0;
    }

    static final class Bar {

        private static final int ICON_X = 3;
        private static final int TEXT_GAP = 4;
        private static final int TEXT_END = 5;
        private static final int MARGIN = 2;
        private static final int BACKGROUND = 0xB8101218;
        private static final int LIGHT = 0x44FFFFFF;
        private static final int SHADOW = 0x66000000;
        private static final int TEXT = 0xFFEAEAEA;

        private final List<GamepadButton[]> buttons = new ArrayList<>();
        private final List<String> labels = new ArrayList<>();

        Bar add(String key, GamepadButton... of) {
            if (of.length == 0) return this;
            this.buttons.add(of);
            this.labels.add(StatCollector.translateToLocal(RetroMCRenewed.MODID + "." + key));
            return this;
        }

        private int getWidth(FontRenderer font, int i) {
            return ICON_X + this.buttons.get(i).length * CELL
                + TEXT_GAP
                + font.getStringWidth(this.labels.get(i))
                + TEXT_END;
        }

        static int[] findPlace(int width, int screenWidth, int screenHeight, List<FocusTarget> obstacles) {
            int right = screenWidth - width - MARGIN;
            int bottom = screenHeight - PILL_H - MARGIN;
            int[][] places = { { (screenWidth - width) / 2, bottom }, { MARGIN, MARGIN }, { right, MARGIN },
                { MARGIN, bottom }, { right, bottom } };
            for (int[] place : places) {
                if (place[0] >= 0 && obstacles.stream()
                    .noneMatch(other -> other.overlaps(place[0], place[1], width, PILL_H))) return place;
            }
            return places[0];
        }

        /** Below the window if nothing is there, or else in a corner. */
        void draw(int screenWidth, int screenHeight, List<FocusTarget> obstacles) {
            if (!GamepadConfig.showPrompts) return;
            FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            int width = -PILL_GAP;
            for (int i = 0; i < this.labels.size(); i++) width += getWidth(font, i) + PILL_GAP;
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            int[] place = findPlace(width, screenWidth, screenHeight, obstacles);
            int x = place[0];
            int y = place[1];
            for (int i = 0; i < this.labels.size(); i++) {
                int right = x + getWidth(font, i);
                Gui.drawRect(x + 1, y, right - 1, y + PILL_H, BACKGROUND);
                Gui.drawRect(x, y + 1, right, y + PILL_H - 1, BACKGROUND);
                Gui.drawRect(x + 1, y, right - 1, y + 1, LIGHT);
                Gui.drawRect(x + 1, y + PILL_H - 1, right - 1, y + PILL_H, SHADOW);
                int left = x + ICON_X;
                for (GamepadButton button : this.buttons.get(i)) {
                    drawIcon(InputModeManager.activeStyle(), button, left, y + 1, CELL);
                    left += CELL;
                }
                font.drawStringWithShadow(this.labels.get(i), left + TEXT_GAP, y + 3, TEXT);
                x = right + PILL_GAP;
            }
            GL11.glPopAttrib();
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    /** Draws a crisp focus highlight rectangle around the active gamepad {@link FocusTarget}. */
    public static void drawFocusRing(FocusTarget target, GamepadStyle style) {
        if (target == null) return;
        int color = style == GamepadStyle.PLAYSTATION ? 0xFF7AA7FF
            : (style == GamepadStyle.STEAM_DECK ? 0xFF66C0F4 : 0xFF6BD96B);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        Bevel.drawOutline(target.x - 1, target.y - 1, target.width + 2, target.height + 2, color);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }
}
