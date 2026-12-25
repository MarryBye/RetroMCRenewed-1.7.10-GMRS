package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** The results that the stonecutter offers. */
class UiRecipeGrid extends UiSelectionGrid<ItemStack> {

    private static final RenderItem ITEMS = new RenderItem();

    UiRecipeGrid(IntConsumer onSelect) {
        super("stonecutter", "recipe", 16, 18, 3, 3, onSelect);
    }

    @Override
    void drawEntry(Minecraft mc, ItemStack result, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        ITEMS.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), result, x, y + 1);
        ITEMS.renderItemOverlayIntoGUI(mc.fontRenderer, mc.getTextureManager(), result, x, y + 1);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
    }
}
