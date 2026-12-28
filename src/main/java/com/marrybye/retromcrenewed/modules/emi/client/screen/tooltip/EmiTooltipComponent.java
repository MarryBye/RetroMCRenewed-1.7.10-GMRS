package com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public interface EmiTooltipComponent extends TooltipComponent {

    default void drawTooltip(EmiDrawContext context, TooltipRenderData tooltip) {}

    default void drawTooltipText(TextRenderData text) {}

    @Override
    default void drawItems(FontRenderer fontRenderer, int x, int y) {
        EmiDrawContext context = EmiDrawContext.instance();
        context.push();
        context.translate(x, y);
        Minecraft client = Minecraft.getMinecraft();
        drawTooltip(context, new TooltipRenderData(fontRenderer, RetroEMI.instance.itemRenderer, x, y));
        context.pop();
    }

    @Override
    default void drawText(FontRenderer fontRenderer, int x, int y) {
        drawTooltipText(new TextRenderData(fontRenderer, x, y));
    }

    public static class TextRenderData {

        public final FontRenderer renderer;
        public final int x, y;

        public TextRenderData(FontRenderer renderer, int x, int y) {
            this.renderer = renderer;
            this.x = x;
            this.y = y;
        }

        public void draw(String text, int x, int y, int color, boolean shadow) {
            draw(EmiPort.literal(text), x, y, color, shadow);
        }

        public void draw(Text text, int x, int y, int color, boolean shadow) {
            renderer.drawString(text.asString(), x + this.x, y + this.y, color, shadow);
        }
    }

    public static class TooltipRenderData {

        public final FontRenderer text;
        public final RenderItem item;
        public final int x, y;

        public TooltipRenderData(FontRenderer text, RenderItem item, int x, int y) {
            this.text = text;
            this.item = item;
            this.x = x;
            this.y = y;
        }
    }
}
