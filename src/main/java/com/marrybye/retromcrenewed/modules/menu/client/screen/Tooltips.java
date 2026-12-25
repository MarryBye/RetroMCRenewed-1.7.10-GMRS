package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiScreenInvoker;

final class Tooltips {

    /** Tooltip.MAX_WIDTH */
    private static final int WIDTH = 170;

    private Tooltips() {}

    @SuppressWarnings("unchecked")
    static void draw(GuiScreen screen, String text, int mouseX, int mouseY) {
        List<String> lines = Minecraft.getMinecraft().fontRenderer
            .listFormattedStringToWidth(text.replace("\\n", "\n"), WIDTH);
        ((GuiScreenInvoker) screen).menu$drawTooltip(lines, mouseX, mouseY);
        RenderHelper.disableStandardItemLighting();
    }
}
