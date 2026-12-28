package com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip;

import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;

public interface TooltipComponent {

    static TooltipComponent of(Text text) {
        return new TextTooltipComponent(text.asString());
    }

    static TooltipComponent of(OrderedText text) {
        return new TextTooltipComponent(text.asString());
    }

    int getHeight();

    int getWidth(FontRenderer textRenderer);

    default void drawText(FontRenderer textRenderer, int x, int y) {}

    default void drawItems(FontRenderer textRenderer, int x, int y) {}
}
