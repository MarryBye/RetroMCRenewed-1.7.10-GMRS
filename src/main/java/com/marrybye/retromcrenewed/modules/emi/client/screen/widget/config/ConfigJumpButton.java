package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.screen.widget.SizedButtonWidget;

public class ConfigJumpButton extends SizedButtonWidget {

    public ConfigJumpButton(int x, int y, int u, int v, PressAction action, List<Text> text) {
        super(x, y, 16, 16, u, v, () -> true, action, text);
        this.texture = EmiRenderHelper.CONFIG;
    }

    @Override
    protected int getV(int mouseX, int mouseY) {
        return this.v;
    }

    @Override
    public void renderWidget(DrawContext raw, int mouseX, int mouseY, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        if (this.isMouseOver(mouseX, mouseY)) {
            context.setColor(0.5f, 0.6f, 1f);
        }
        context.push();
        context.matrices()
            .translate(0, 0, 100);
        super.renderWidget(raw, mouseX, mouseY, delta);
        context.pop();
        context.resetColor();
    }
}
