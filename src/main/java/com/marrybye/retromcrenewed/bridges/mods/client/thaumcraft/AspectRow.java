package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

/** Aspects in a tooltip. */
final class AspectRow implements TooltipComponent {

    private static final int SLOT = 18;
    private static final int COLUMNS = 8;

    private final List<AspectStack> aspects;

    AspectRow(List<AspectStack> aspects) {
        this.aspects = aspects;
    }

    @Override
    public int getHeight() {
        return (this.aspects.size() + COLUMNS - 1) / COLUMNS * SLOT;
    }

    @Override
    public int getWidth(FontRenderer font) {
        return Math.min(COLUMNS, this.aspects.size()) * SLOT;
    }

    @Override
    public void drawItems(FontRenderer font, int x, int y) {
        for (int i = 0; i < this.aspects.size(); i++) this.aspects.get(i)
            .render(
                DrawContext.INSTANCE,
                x + i % COLUMNS * SLOT,
                y + i / COLUMNS * SLOT,
                0,
                EmiIngredient.RENDER_ICON | EmiIngredient.RENDER_AMOUNT);
    }
}
