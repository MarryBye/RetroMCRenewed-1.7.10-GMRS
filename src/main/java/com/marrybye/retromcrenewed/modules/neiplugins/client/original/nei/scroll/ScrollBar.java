package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.scroll;

import net.minecraft.client.gui.Gui;

public class ScrollBar {

    /** When the bar is shown. */
    public enum OverflowType {
        AUTO,
        SCROLL,
        HIDDEN
    }

    private static final int WIDTH = 6;
    private static final int LEAST_HANDLE = 8;
    private static final int TRACK = 0xFF8B8B8B;
    private static final int HANDLE = 0xFFC6C6C6;
    private static final int LIT_HANDLE = 0xFFFFFFFF;

    private OverflowType overflow = OverflowType.AUTO;
    private int top;
    private int bottom;
    private int left;
    private int right;
    private boolean isDragged;

    public static ScrollBar defaultVerticalBar() {
        return new ScrollBar();
    }

    public ScrollBar setOverflowType(OverflowType overflow) {
        this.overflow = overflow;
        return this;
    }

    public ScrollBar setTrackPadding(int top, int bottom, int left, int right) {
        this.top = top;
        this.bottom = bottom;
        this.left = left;
        this.right = right;
        return this;
    }

    public int getTrackWidth() {
        return this.left + WIDTH + this.right;
    }

    public boolean isMouseDragged() {
        return this.isDragged;
    }

    private boolean isShown(ScrollContainer area) {
        return this.overflow != OverflowType.HIDDEN
            && (this.overflow == OverflowType.SCROLL || area.getActualHeight() > area.h);
    }

    private int getTrackHeight(ScrollContainer area) {
        return area.h - this.top - this.bottom;
    }

    private int getHandleHeight(ScrollContainer area) {
        int track = this.getTrackHeight(area);
        return Math.min(track, Math.max(LEAST_HANDLE, track * area.h / Math.max(1, area.getActualHeight())));
    }

    private int getX(ScrollContainer area) {
        return area.x + area.w - WIDTH - this.right;
    }

    private boolean isOver(ScrollContainer area, int mouseX, int mouseY) {
        int x = this.getX(area);
        return mouseX >= x && mouseX < x + WIDTH
            && mouseY >= area.y + this.top
            && mouseY < area.y + area.h - this.bottom;
    }

    public void draw(ScrollContainer area, int mouseX, int mouseY, float partial) {
        if (!this.isShown(area)) return;
        int x = this.getX(area);
        int y = area.y + this.top;
        Gui.drawRect(x, y, x + WIDTH, y + this.getTrackHeight(area), TRACK);
        int handle = this.getHandleHeight(area);
        int room = Math.max(1, area.getActualHeight() - area.h);
        int start = y + (this.getTrackHeight(area) - handle) * area.getVerticalScrollOffset() / room;
        boolean isLit = this.isDragged || this.isOver(area, mouseX, mouseY);
        Gui.drawRect(x + 1, start + 1, x + WIDTH - 1, start + handle - 1, isLit ? LIT_HANDLE : HANDLE);
    }

    /** The middle of the handle goes to the mouse. */
    private void moveTo(ScrollContainer area, int mouseY) {
        int handle = this.getHandleHeight(area);
        int way = Math.max(1, this.getTrackHeight(area) - handle);
        int place = mouseY - area.y - this.top - handle / 2;
        area.setVerticalScrollOffset(place * (area.getActualHeight() - area.h) / way);
    }

    public boolean onClick(ScrollContainer area, int mouseX, int mouseY, int button) {
        if (button != 0 || !this.isShown(area) || !this.isOver(area, mouseX, mouseY)) return false;
        this.isDragged = true;
        this.moveTo(area, mouseY);
        return true;
    }

    public boolean onMouseDragged(ScrollContainer area, int mouseX, int mouseY, int button, long time) {
        if (!this.isDragged) return false;
        this.moveTo(area, mouseY);
        return true;
    }

    public boolean onClickReleased(ScrollContainer area, int mouseX, int mouseY, int button) {
        boolean wasDragged = this.isDragged;
        this.isDragged = false;
        return wasDragged;
    }
}
