package com.marrybye.retromcrenewed.modules.hud.client;

import java.awt.Rectangle;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;

/**
 * EffectsInInventory of 26.4. There the tiles are on the right side and small only if there is no room for the names;
 * here they are always small and open under the mouse, as in the mod Mini Effects.
 */
public final class InventoryEffects {

    private static final GuiSprite BACKGROUND = GuiSprite.own("container/inventory/effect_background", 32, 32, 4);
    private static final GuiSprite AMBIENT = GuiSprite.own("container/inventory/effect_background_ambient", 32, 32, 4);
    private static final int TILE = 32;
    private static final int MARGIN = 7;

    /** With a step of 33 as many as there are next to the inventory. */
    private static final int ROWS = 5;

    private InventoryEffects() {}

    /** @param right the left edge of the inventory */
    public static void render(Gui gui, int right, int top, int mouseX, int mouseY) {
        List<PotionEffect> effects = Effects.sorted();
        if (effects.isEmpty()) return;
        int columns = countColumns(effects.size(), right);
        int rows = Math.max(ROWS, (effects.size() + columns - 1) / columns);
        // 26.4 has only one column, and the tiles cover each other in it.
        int step = rows > ROWS ? 132 / (rows - 1) : TILE + 1;
        int hovered = -1;
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        for (int i = 0; i < effects.size(); i++) {
            int x = left(right, i / rows);
            int y = top + i % rows * step;
            if (!Cursors.isCovered() && mouseX >= x && mouseX < x + TILE && mouseY >= y && mouseY < y + TILE)
                hovered = i;
            drawSmall(gui, effects.get(i), x, y);
        }
        if (hovered >= 0) {
            drawOpen(gui, effects.get(hovered), left(right, hovered / rows) + TILE, top + hovered % rows * step);
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static int countColumns(int effects, int right) {
        return Math.max(1, Math.min((right - 1) / (TILE + 1), (effects + ROWS - 1) / ROWS));
    }

    /** What the tiles cover, or null if there are none. */
    public static Rectangle getArea(int right, int top) {
        int effects = Effects.sorted()
            .size();
        if (effects == 0) return null;
        int columns = countColumns(effects, right);
        int height = Math.min(ROWS, effects) * (TILE + 1);
        int left = left(right, columns - 1);
        return new Rectangle(left, top, right - left, height);
    }

    private static int left(int right, int column) {
        return right - 1 - (TILE + 1) * (column + 1);
    }

    private static void drawSmall(Gui gui, PotionEffect effect, int x, int y) {
        background(effect).draw(x, y, TILE, TILE);
        Effects.drawIcon(gui, effect, x + MARGIN, y + 3, 1.0F);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String duration = Potion.getDurationString(effect);
        font.drawStringWithShadow(duration, x + (TILE - font.getStringWidth(duration) + 1) / 2, y + 21, 0xFFFFFF);
    }

    private static void drawOpen(Gui gui, PotionEffect effect, int right, int y) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String name = Effects.name(effect);
        String duration = Potion.getDurationString(effect);
        int width = TILE + Math.max(font.getStringWidth(name), font.getStringWidth(duration)) + MARGIN;
        int x = Math.max(0, right - width);
        background(effect).draw(x, y, width, TILE);
        Effects.drawIcon(gui, effect, x + MARGIN, y + MARGIN, 1.0F);
        font.drawStringWithShadow(name, x + TILE, y + MARGIN, 0xFFFFFF);
        font.drawStringWithShadow(duration, x + TILE, y + MARGIN + 9, 0x808080);
    }

    private static GuiSprite background(PotionEffect effect) {
        return effect.getIsAmbient() ? AMBIENT : BACKGROUND;
    }
}
