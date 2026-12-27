package com.marrybye.retromcrenewed.common.ui.widget;

import net.minecraft.client.gui.Gui;

/** Heading between the rows of a list. */
public final class UiSectionRow extends UiComponent {

    private final UiText title;

    public UiSectionRow(String title) {
        this.title = new UiText(title).setShadow(true)
            .setColor(UiTheme.TEXT_SELECTED);
        this.height = UiTheme.ROW_HEIGHT;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) return;
        title.x = x + 6;
        title.y = y + height - 13;
        title.width = Math.max(0, width - 12);
        title.setTrimWidth(title.width);
        title.render(mouseX, mouseY);
        Gui.drawRect(x, y + height - 1, x + width, y + height, UiTheme.PANEL_BORDER);
    }
}
