package com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip;

import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class OrderedTextTooltipComponent implements TooltipComponent {

    private final OrderedText text;

    public OrderedTextTooltipComponent(OrderedText text) {
        this.text = text;
    }

    @Override
    public int getWidth(FontRenderer textRenderer) {
        return textRenderer.getStringWidth(this.text.asString());
    }

    @Override
    public int getHeight() {
        return 10;
    }

    public void drawText(FontRenderer textRenderer, int x, int y) {
        textRenderer.drawString(this.text.asString(), x, y, -1, true);
    }

    public OrderedText getText() {
        return this.text;
    }
}
