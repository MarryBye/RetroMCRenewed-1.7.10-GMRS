package com.marrybye.retromcrenewed.modules.emi.client.screen.widget;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ButtonWidget;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiHistory;
import com.marrybye.retromcrenewed.modules.emi.client.widget.RecipeDefaultButtonWidget;

public class ResolutionButtonWidget extends ButtonWidget {

    public Supplier<Widget> hoveredWidget;
    public EmiIngredient stack;

    public ResolutionButtonWidget(int x, int y, int width, int height, EmiIngredient stack,
        Supplier<Widget> hoveredWidget) {
        super(x, y, width, height, EmiPort.literal(""), button -> {
            BoM.tree.addResolution(stack, null);
            EmiHistory.pop();
        }, s -> s.get());
        this.stack = stack;
        this.hoveredWidget = hoveredWidget;
    }

    @Override
    public void renderWidget(DrawContext raw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        int u = 0;
        if (this.isHovered()) {
            u = 18;
        } else {
            Widget widget = hoveredWidget.get();
            if ((widget instanceof SlotWidget slot && slot.getRecipe() != null)
                || widget instanceof RecipeDefaultButtonWidget) {
                u = 36;
            }
        }
        EmiTexture.SLOT.render(context.raw(), x, y, delta);
        context.drawTexture(EmiRenderHelper.WIDGETS, x, y, u, 128, width, height);
        if (this.isHovered()) {
            Minecraft client = Minecraft.getMinecraft();
            raw.drawTooltip(
                client.fontRenderer,
                Immutable.listOf(
                    EmiPort.translatable("tooltip.emi.resolution"),
                    EmiPort.translatable("tooltip.emi.select_resolution"),
                    EmiPort.translatable("tooltip.emi.default_resolution"),
                    EmiPort.translatable("tooltip.emi.clear_resolution")),
                mouseX,
                mouseY);
        }
        stack.render(raw, x + 1, y + 1, delta);
    }
}
