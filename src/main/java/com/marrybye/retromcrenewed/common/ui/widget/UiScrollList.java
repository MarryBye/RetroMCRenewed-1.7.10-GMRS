package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.List;

import net.minecraft.client.gui.Gui;

import com.marrybye.retromcrenewed.common.client.gui.Bevel;

/** Rows of the same height that the mouse wheel moves. */
public final class UiScrollList extends UiContainer {

    private static final int BAR_WIDTH = 3;

    private int scroll;
    private int rowHeight = UiTheme.ROW_HEIGHT;

    public UiScrollList setRowHeight(int rowHeight) {
        this.rowHeight = Math.max(1, rowHeight);
        return this;
    }

    /** Stays where it is scrolled to. */
    public UiScrollList setChildren(List<UiComponent> children) {
        this.children.clear();
        if (children != null) {
            this.children.addAll(children);
        }
        return setScroll(scroll);
    }

    /** Starts at the top again. */
    public UiScrollList setItems(List<? extends UiComponent> items) {
        clearChildren();
        if (items != null) {
            children.addAll(items);
        }
        return this;
    }

    @Override
    public List<UiComponent> getChildren() {
        return children;
    }

    public UiScrollList addChild(UiComponent child) {
        add(child);
        return this;
    }

    @Override
    public UiScrollList clearChildren() {
        super.clearChildren();
        scroll = 0;
        return this;
    }

    public int getScroll() {
        return scroll;
    }

    public UiScrollList setScroll(int scroll) {
        this.scroll = Math.max(0, Math.min(scroll, maxScroll()));
        return this;
    }

    private int contentHeight() {
        return children.size() * rowHeight;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - height);
    }

    @Override
    protected void layoutChildren() {
        for (int i = 0; i < children.size(); i++) {
            UiComponent child = children.get(i);
            child.x = x;
            child.y = y + i * rowHeight - scroll;
            child.width = maxScroll() > 0 ? width - BAR_WIDTH : width;
        }
    }

    @Override
    protected boolean isShown(UiComponent child) {
        return super.isShown(child) && child.y + child.height > y && child.y < y + height;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible || width <= 0 || height <= 0) return;
        // The parts of rows that are cut off do not react to the mouse.
        boolean hovered = contains(mouseX, mouseY);
        super.render(hovered ? mouseX : -1, hovered ? mouseY : -1);
        if (maxScroll() == 0) return;
        int trackX = x + width - BAR_WIDTH;
        Gui.drawRect(trackX, y, trackX + BAR_WIDTH, y + height, UiTheme.TRACK_BG);
        int thumbHeight = Math.max(12, height * height / contentHeight());
        Bevel.KNOB.draw(trackX, y + (height - thumbHeight) * scroll / maxScroll(), BAR_WIDTH, thumbHeight);
    }

    @Override
    public void mouseScrolled(int delta) {
        if (!visible || delta == 0) return;
        setScroll(scroll - Integer.signum(delta) * rowHeight);
        layoutChildren();
    }
}
