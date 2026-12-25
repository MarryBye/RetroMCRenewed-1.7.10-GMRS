package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** Shows the menu in place of the hotbar: SpectatorGui of 26.4. */
public final class SpectatorHud {

    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final long FADE_OUT_DELAY = 5000L;
    private static final float FADE_OUT_TIME = 2000.0F;

    private static SpectatorMenu menu;
    private static long lastSelection;

    private SpectatorHud() {}

    static boolean isActive() {
        return menu != null;
    }

    static void close() {
        menu = null;
    }

    /** A key of the hotbar. */
    public static void select(int slot) {
        lastSelection = Minecraft.getSystemTime();
        if (menu == null) menu = new SpectatorMenu();
        else pick(slot);
    }

    /** The middle button of the mouse. It is the key to pick a block, as 1.7.10 allows only one action for a key. */
    public static void act() {
        lastSelection = Minecraft.getSystemTime();
        if (menu == null) menu = new SpectatorMenu();
        else if (menu.selected != -1) pick(menu.selected);
    }

    static void scroll(int wheel) {
        int slot = menu.selected + wheel;
        while (slot >= 0 && slot <= 8 && (menu.get(slot) == null || !menu.get(slot).enabled)) slot += wheel;
        if (slot < 0 || slot > 8) return;
        lastSelection = Minecraft.getSystemTime();
        pick(slot);
    }

    private static void pick(int slot) {
        menu.select(slot);
        if (menu.closed) menu = null;
    }

    static void draw(ScaledResolution screen) {
        if (menu == null) return;
        float alpha = MathHelper
            .clamp_float((lastSelection - Minecraft.getSystemTime() + FADE_OUT_DELAY) / FADE_OUT_TIME, 0.0F, 1.0F);
        // The font draws texts opaque that are nearly invisible.
        if (alpha <= 0.02F) {
            menu = null;
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        FontRenderer font = minecraft.fontRenderer;
        int white = (int) (alpha * 255.0F) << 24 | 0xFFFFFF;
        int left = screen.getScaledWidth() / 2 - 91;
        int top = MathHelper.floor_float(screen.getScaledHeight() - 22.0F * alpha);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
        minecraft.getTextureManager()
            .bindTexture(WIDGETS);
        Gui.func_146110_a(left, top, 0.0F, 0.0F, 182, 22, 256.0F, 256.0F);
        if (menu.selected >= 0)
            Gui.func_146110_a(left - 1 + menu.selected * 20, top - 1, 0.0F, 22.0F, 24, 22, 256.0F, 256.0F);
        for (int slot = 0; slot < 9; slot++) {
            SpectatorMenu.Item item = menu.get(slot);
            if (item == null) continue;
            int x = left + 3 + slot * 20;
            GL11.glPushMatrix();
            GL11.glTranslatef(x, top + 3, 0.0F);
            GL11.glEnable(GL11.GL_BLEND);
            item.draw(item.enabled ? 1.0F : 0.25F, alpha);
            GL11.glPopMatrix();
            if (!item.enabled) continue;
            String key = GameSettings.getKeyDisplayString(minecraft.gameSettings.keyBindsHotbar[slot].getKeyCode());
            font.drawStringWithShadow(key, x + 17 - font.getStringWidth(key), top + 12, white);
        }
        SpectatorMenu.Item item = menu.selected < 0 ? null : menu.get(menu.selected);
        String text = item == null ? menu.category.prompt : item.name;
        font.drawStringWithShadow(
            text,
            (screen.getScaledWidth() - font.getStringWidth(text)) / 2,
            screen.getScaledHeight() - 35,
            white);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
