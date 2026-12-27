package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.List;

import com.marrybye.retromcrenewed.common.client.gui.Bevel;

/** A rectangular container with a background, a border and padding. */
public final class UiPanel extends UiContainer {

    private int fill = UiTheme.PANEL_BG;
    private int border = UiTheme.PANEL_BORDER;
    private int padding = UiTheme.PANEL_PADDING;

    public UiPanel setFill(int fill) {
        this.fill = fill;
        return this;
    }

    public UiPanel setBorder(int border) {
        this.border = border;
        return this;
    }

    public UiPanel setPadding(int padding) {
        this.padding = padding;
        return this;
    }

    @Override
    public UiPanel setClip(boolean clip) {
        super.setClip(clip);
        return this;
    }

    public int contentX() {
        return x + padding;
    }

    public int contentY() {
        return y + padding;
    }

    public int contentWidth() {
        return Math.max(0, width - padding * 2);
    }

    public int contentHeight() {
        return Math.max(0, height - padding * 2);
    }

    @Override
    public UiPanel clearChildren() {
        super.clearChildren();
        return this;
    }

    @Override
    public UiPanel add(UiComponent child) {
        super.add(child);
        return this;
    }

    @Override
    public List<UiComponent> getChildren() {
        return children;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) return;
        Bevel.drawBox(x, y, width, height, fill, border);
        super.render(mouseX, mouseY);
    }
}
