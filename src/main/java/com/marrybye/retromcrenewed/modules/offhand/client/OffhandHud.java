package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.entity.Offhand;

/** Hud.extractItemHotbar of 26.4: the item of the second hand beside the hotbar. */
final class OffhandHud {

    private static final ResourceLocation SLOT = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/sprites/hud/hotbar_offhand_left.png");
    private static final RenderItem ITEMS = new RenderItem();

    private OffhandHud() {}

    static void render(int width, int height, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack stack = Offhand.getItem(mc.thePlayer);
        if (stack == null) return;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(SLOT);
        Gui.func_146110_a(width / 2 - 91 - 29, height - 23, 0.0F, 0.0F, 29, 24, 29.0F, 24.0F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        int x = width / 2 - 91 - 26;
        int y = height - 19;
        float squash = stack.animationsToGo - partialTicks;
        GL11.glPushMatrix();
        if (squash > 0.0F) {
            float scale = 1.0F + squash / 5.0F;
            GL11.glTranslatef(x + 8, y + 12, 0.0F);
            GL11.glScalef(1.0F / scale, (scale + 1.0F) / 2.0F, 1.0F);
            GL11.glTranslatef(-(x + 8), -(y + 12), 0.0F);
        }
        ITEMS.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
        GL11.glPopMatrix();
        ITEMS.renderItemOverlayIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }
}
