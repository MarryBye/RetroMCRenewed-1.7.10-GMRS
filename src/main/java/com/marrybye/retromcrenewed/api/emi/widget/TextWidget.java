package com.marrybye.retromcrenewed.api.emi.widget;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class TextWidget extends Widget {

    private static final Minecraft CLIENT = Minecraft.getMinecraft();
    protected final OrderedText text;
    protected final int x, y;
    protected final int color;
    protected final boolean shadow;
    protected Alignment horizontalAlignment = Alignment.START;
    protected Alignment verticalAlignment = Alignment.START;

    public TextWidget(OrderedText text, int x, int y, int color, boolean shadow) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.color = color;
        this.shadow = shadow;
    }

    public TextWidget horizontalAlign(Alignment alignment) {
        this.horizontalAlignment = alignment;
        return this;
    }

    public TextWidget verticalAlign(Alignment alignment) {
        this.verticalAlignment = alignment;
        return this;
    }

    @Override
    public Bounds getBounds() {
        int width = CLIENT.fontRenderer.getStringWidth(text.asString());
        int xOff = horizontalAlignment.offset(width);
        int yOff = verticalAlignment.offset(CLIENT.fontRenderer.FONT_HEIGHT);
        return new Bounds(x + xOff, y + yOff, width, CLIENT.fontRenderer.FONT_HEIGHT);
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        context.push();
        int xOff = horizontalAlignment.offset(CLIENT.fontRenderer.getStringWidth(text.asString()));
        int yOff = verticalAlignment.offset(CLIENT.fontRenderer.FONT_HEIGHT);
        context.matrices()
            .translate(xOff, yOff, 300);
        if (shadow) {
            context.drawTextWithShadow(text, x, y, color);
        } else {
            context.drawText(text, x, y, color);
        }
        // The next picture would have the colour of the text.
        context.resetColor();
        context.pop();
    }

    public enum Alignment {

        START,
        CENTER,
        END;

        public int offset(int length) {
            return switch (this) {
                case START -> 0;
                case CENTER -> -(length / 2);
                case END -> -length;
            };
        }
    }
}
