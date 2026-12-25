package com.marrybye.retromcrenewed.modules.hud.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;

/** Hud.extractEffects of 26.4. There the icons are always on the right side and without the time. */
final class EffectIconsOverlay {

    private static final GuiSprite BACKGROUND = GuiSprite.own("hud/effect_background", 24, 24, 4);
    private static final GuiSprite AMBIENT = GuiSprite.own("hud/effect_background_ambient", 24, 24, 4);
    private static final Gui GUI = new Gui();
    private static final int TILE = 24;
    private static final int TEXT_HEIGHT = 9;

    private EffectIconsOverlay() {}

    static void render(int screenWidth) {
        Minecraft minecraft = Minecraft.getMinecraft();
        boolean left = HudConfig.effectIcons == HudConfig.EffectIcons.LEFT;
        if (HudConfig.effectIcons == HudConfig.EffectIcons.OFF
            // The texts of F3 are at the same place.
            || minecraft.gameSettings.showDebugInfo
            || minecraft.currentScreen instanceof InventoryEffectRenderer) return;
        List<PotionEffect> effects = Effects.sorted();
        // With the time below them the tiles need a little more room.
        int columnWidth = HudConfig.effectDuration ? TILE + 3 : TILE + 1;
        int rowHeight = HudConfig.effectDuration ? TILE + 2 + TEXT_HEIGHT : TILE + 2;
        int beneficial = 0;
        int harmful = 0;
        for (int i = effects.size() - 1; i >= 0; i--) {
            PotionEffect effect = effects.get(i);
            Potion potion = Effects.potion(effect);
            int column = potion.isBadEffect() ? harmful++ : beneficial++;
            int x = left ? 1 + columnWidth * column : screenWidth - columnWidth * (column + 1);
            int y = potion.isBadEffect() ? 1 + rowHeight : 1;
            (effect.getIsAmbient() ? AMBIENT : BACKGROUND).draw(x, y, TILE, TILE);
            Effects.drawIcon(GUI, effect, x + 3, y + 3, alpha(effect));
            if (HudConfig.effectDuration) drawDuration(minecraft.fontRenderer, effect, x, y + TILE + 1);
        }
    }

    /** The icon blinks in the last ten seconds, and faster towards the end. */
    private static float alpha(PotionEffect effect) {
        int duration = effect.getDuration();
        if (effect.getIsAmbient() || duration > 200) return 1.0F;
        int usedSeconds = 10 - duration / 20;
        return MathHelper.clamp_float(
            MathHelper.clamp_float(duration / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                + MathHelper.cos(duration * (float) Math.PI / 5.0F)
                    * MathHelper.clamp_float(usedSeconds / 10.0F * 0.25F, 0.0F, 0.25F),
            0.0F,
            1.0F);
    }

    private static void drawDuration(FontRenderer font, PotionEffect effect, int x, int y) {
        String text = Potion.getDurationString(effect);
        int width = font.getStringWidth(text);
        float scale = Math.min(1.0F, (TILE + 2.0F) / width);
        GL11.glPushMatrix();
        GL11.glTranslatef(x + Math.round((TILE - width * scale) / 2.0F), y, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        font.drawStringWithShadow(text, 0, 0, 0xFFFFFF);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
