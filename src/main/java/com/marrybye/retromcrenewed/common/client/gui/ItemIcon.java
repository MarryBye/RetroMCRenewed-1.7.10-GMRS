package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.render.ItemGuard;

/** Draws items in screens and on the screen of the game with the same light as in slots. */
public final class ItemIcon {

    private static final RenderItem ITEMS = new RenderItem();

    private ItemIcon() {}

    public static void draw(ItemStack stack, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        // The glint is only drawn over the pixels of the item because of the depth.
        boolean hadDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        RenderHelper.enableGUIStandardItemLighting();
        ITEMS.zLevel = 100.0F;
        ItemGuard.draw(
            stack,
            x,
            y,
            () -> ITEMS.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y));
        ITEMS.zLevel = 0.0F;
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_BLEND);
        if (!hadDepth) GL11.glDisable(GL11.GL_DEPTH_TEST);
    }

    /** The number and the bar of the damage. */
    public static void drawCount(ItemStack stack, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        ITEMS.zLevel = 100.0F;
        ITEMS.renderItemOverlayIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
        ITEMS.zLevel = 0.0F;
        GL11.glDisable(GL11.GL_LIGHTING);
    }
}
