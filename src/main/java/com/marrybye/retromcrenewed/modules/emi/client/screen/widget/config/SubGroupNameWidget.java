package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class SubGroupNameWidget extends GroupNameWidget {

    public GroupNameWidget parent;

    public SubGroupNameWidget(String id, Text text) {
        super(id, text);
    }

    @Override
    public void render(DrawContext raw, int index, int y, int x, int width, int height, int mouseX, int mouseY,
        boolean hovered, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        context.drawTextWithShadow(text, x + 20, y + 3);
        if (hovered || collapsed) {
            String collapse = "[-]";
            int cx = x;
            if (collapsed) {
                collapse = "[+]";
            }
            context.drawTextWithShadow(EmiPort.literal(collapse), cx, y + 3);
        }
    }

    @Override
    public int getHeight() {
        if (parent.collapsed) {
            return 0;
        }
        return super.getHeight();
    }
}
