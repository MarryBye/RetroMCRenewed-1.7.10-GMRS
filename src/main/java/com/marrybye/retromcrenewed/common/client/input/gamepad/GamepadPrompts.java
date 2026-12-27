package com.marrybye.retromcrenewed.common.client.input.gamepad;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;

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

    /** Draws crisp, separated 1:1 prompt pills neatly centered along the bottom edge of the screen. */
    public static void drawBar(int screenWidth, int screenHeight, GamepadStyle style, GamepadButton[] buttons,
        String[] labels) {
        if (!GamepadConfig.showPrompts || buttons == null || labels == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        int count = Math.min(buttons.length, labels.length);
        if (count == 0) return;

        int[] pillWidths = new int[count];
        int totalW = 0;
        for (int i = 0; i < count; i++) {
            int labelW = font.getStringWidth(labels[i]);
            pillWidths[i] = 3 + CELL + 4 + labelW + 5;
            totalW += pillWidths[i] + (i < count - 1 ? PILL_GAP : 0);
        }

        int x = (screenWidth - totalW) / 2;
        int y = screenHeight - PILL_H - 2;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1, 1, 1, 1);

        for (int i = 0; i < count; i++) {
            int pw = pillWidths[i];
            Gui.drawRect(x + 1, y, x + pw - 1, y + PILL_H, 0xB8101218);
            Gui.drawRect(x, y + 1, x + pw, y + PILL_H - 1, 0xB8101218);
            Gui.drawRect(x + 1, y, x + pw - 1, y + 1, 0x44FFFFFF);
            Gui.drawRect(x + 1, y + PILL_H - 1, x + pw - 1, y + PILL_H, 0x66000000);

            drawIcon(style, buttons[i], x + 3, y + 1, CELL);
            font.drawStringWithShadow(labels[i], x + 3 + CELL + 4, y + 3, 0xFFEAEAEA);

            x += pw + PILL_GAP;
        }

        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** Draws a crisp focus highlight rectangle around the active gamepad {@link FocusTarget}. */
    public static void drawFocusRing(FocusTarget target, GamepadStyle style) {
        if (target == null) return;
        int color = style == GamepadStyle.PLAYSTATION ? 0xFF7AA7FF
            : (style == GamepadStyle.STEAM_DECK ? 0xFF66C0F4 : 0xFF6BD96B);
        int x1 = target.x - 1;
        int y1 = target.y - 1;
        int x2 = target.x + target.width + 1;
        int y2 = target.y + target.height + 1;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        Gui.drawRect(x1, y1, x2, y1 + 1, color);
        Gui.drawRect(x1, y2 - 1, x2, y2, color);
        Gui.drawRect(x1, y1, x1 + 1, y2, color);
        Gui.drawRect(x2 - 1, y1, x2, y2, color);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }
}
