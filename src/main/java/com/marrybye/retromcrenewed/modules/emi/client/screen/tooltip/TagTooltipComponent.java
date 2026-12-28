package com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class TagTooltipComponent implements EmiTooltipComponent {

    private static final ResourceLocation TEXTURE = EmiPort.id("retromcrenewed", "textures/gui/emi/widgets.png");
    private static final int MAX_DISPLAYED = 63;
    private final List<EmiStack> stacks;

    public TagTooltipComponent(List<EmiStack> stacks) {
        this.stacks = stacks;
    }

    public int getStackWidth() {
        if (stacks.size() < 4) {
            return stacks.size();
        } else if (stacks.size() > 16) {
            return 8;
        } else {
            return 4;
        }
    }

    @Override
    public int getHeight() {
        int s = stacks.size();
        if (s > MAX_DISPLAYED) {
            s = MAX_DISPLAYED;
        }
        return ((s - 1) / getStackWidth() + 1) * 18;
    }

    @Override
    public int getWidth(FontRenderer fontRenderer) {
        return 18 * getStackWidth();
    }

    @Override
    public void drawTooltip(EmiDrawContext context, TooltipRenderData render) {
        int sw = getStackWidth();
        for (int i = 0; i < stacks.size() && i < MAX_DISPLAYED; i++) {
            context.drawStack(stacks.get(i), i % sw * 18, i / sw * 18, EmiIngredient.RENDER_ICON);
        }
        if (stacks.size() > MAX_DISPLAYED) {
            context.resetColor();
            context.drawTexture(TEXTURE, getWidth(render.text) - 14, getHeight() - 8, 0, 192, 9, 3);
        }
    }
}
