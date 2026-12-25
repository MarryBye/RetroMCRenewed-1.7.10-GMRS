package com.marrybye.retromcrenewed.common.client.sign;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntitySign;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.sign.SignData;
import com.marrybye.retromcrenewed.common.sign.SignKind;
import com.marrybye.retromcrenewed.common.text.StyledText;

/** Draws the text on both sides of a sign: AbstractSignRenderer of 26.4. */
public final class SignTexts {

    /** For glowing text, in the order of wool. */
    private static final int[] BRIGHT = { 0xFFFFFF, 0xFF681F, 0xFF00FF, 0x9AC0CD, 0xFFFF00, 0xBFFF00, 0xFF69B4,
        0x808080, 0xD3D3D3, 0x00FFFF, 0xA020F0, 0x0000FF, 0x8B4513, 0x00FF00, 0xFF0000, 0x000000 };
    private static final int BLACK = 15;
    private static final int BLACK_OUTLINE = 0xF0EBCC;
    private static final float DARKER = 0.4F;
    private static final double OUTLINE_DISTANCE = 16;
    private static final float FULL_LIGHT = 240;
    private static final float SCALE = 0.010416667F;
    private static final float HANGING_SCALE = 0.0140625F;
    private static final int CACHE_SIZE = 256;

    /** Glowing lines without their colours, for the outline. */
    private static final Map<String, String> OUTLINES = new HashMap<>();

    private SignTexts() {}

    /** The colour of letters without one of their own. */
    public static int getColor(SignData data, int side) {
        int bright = BRIGHT[data.getColor(side)];
        return data.isGlowing(side) ? bright : darken(bright);
    }

    private static int darken(int color) {
        return (int) ((color >> 16) * DARKER) << 16 | (int) ((color >> 8 & 255) * DARKER) << 8
            | (int) ((color & 255) * DARKER);
    }

    /** The middle of the block has to be in the origin, or for wall signs that of the board, turned to the front. */
    public static void draw(TileEntitySign sign, SignKind kind) {
        GL11.glDepthMask(false);
        for (int side = SignData.FRONT; side <= SignData.BACK; side++) {
            if (!SignData.hasText(sign, side) && sign.lineBeingEdited < 0) continue;
            GL11.glPushMatrix();
            if (kind == SignKind.HANGING) GL11.glTranslatef(0.0F, 0.125F, 0.0F);
            if (side == SignData.BACK) GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            float scale = kind == SignKind.HANGING ? HANGING_SCALE : SCALE;
            if (kind == SignKind.HANGING) GL11.glTranslatef(0.0F, -0.32F, 0.073F);
            else GL11.glTranslatef(0.0F, 0.33333334F, 0.046666667F);
            GL11.glScalef(scale, -scale, scale);
            GL11.glNormal3f(0.0F, 0.0F, -scale);
            drawSide(sign, kind, side);
            GL11.glPopMatrix();
        }
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void drawSide(TileEntitySign sign, SignKind kind, int side) {
        SignData data = SignData.of(sign);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        boolean glowing = data.isGlowing(side);
        int color = getColor(data, side);
        int outline = !glowing ? -1
            : data.getColor(side) == BLACK ? BLACK_OUTLINE : isNear(sign) ? darken(BRIGHT[data.getColor(side)]) : -1;
        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        if (glowing) {
            GL11.glDisable(GL11.GL_LIGHTING);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_LIGHT, FULL_LIGHT);
        }
        String[] lines = SignData.getLines(sign, side);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            // Screens of other mods still mark the line this way.
            if (side == SignData.FRONT && i == sign.lineBeingEdited) line = "> " + line + " <";
            if (line == null || line.isEmpty()) continue;
            int width = font.getStringWidth(line);
            if (width > kind.lineWidth && sign.lineBeingEdited < 0) {
                line = (String) font.listFormattedStringToWidth(line, kind.lineWidth)
                    .get(0);
                width = font.getStringWidth(line);
            }
            int x = -width / 2;
            int y = (i - lines.length / 2) * kind.lineHeight;
            if (outline >= 0) drawOutline(font, line, x, y, outline);
            font.drawString(line, x, y, color);
        }
        if (glowing) {
            GL11.glEnable(GL11.GL_LIGHTING);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        }
    }

    /** Font.drawInBatch8xOutline */
    private static void drawOutline(FontRenderer font, String line, int x, int y, int color) {
        if (OUTLINES.size() >= CACHE_SIZE) OUTLINES.clear();
        String plain = OUTLINES.computeIfAbsent(line, key -> {
            StyledText text = StyledText.parse(key);
            return text.withColor(0, text.length(), -1)
                .toCodes();
        });
        for (int offset = 0; offset < 9; offset++) {
            if (offset != 4) font.drawString(plain, x + offset % 3 - 1, y + offset / 3 - 1, color);
        }
    }

    private static boolean isNear(TileEntitySign sign) {
        EntityLivingBase camera = Minecraft.getMinecraft().renderViewEntity;
        return camera != null
            && sign.getDistanceFrom(camera.posX, camera.posY, camera.posZ) < OUTLINE_DISTANCE * OUTLINE_DISTANCE;
    }
}
