package com.marrybye.retromcrenewed.common.ui.widget;

import net.minecraft.client.gui.Gui;

import com.marrybye.retromcrenewed.common.client.gui.Bevel;

public final class UiRect extends UiComponent {

    private int fill;
    private int border = -1;

    public UiRect(int fill) {
        this.fill = fill;
    }

    public UiRect setFill(int fill) {
        this.fill = fill;
        return this;
    }

    public UiRect setBorder(int border) {
        this.border = border;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        if (border == -1) Gui.drawRect(x, y, x + width, y + height, fill);
        else Bevel.drawBox(x, y, width, height, fill, border);
    }
}
