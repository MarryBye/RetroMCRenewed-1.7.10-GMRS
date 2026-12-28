package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.scroll;

/** A part of a page that is higher than its place. */
public class ScrollContainer {

    public int x;
    public int y;
    public int w;
    public int h;
    protected int actualHeight;
    private ScrollBar bar;
    private int offset;

    public ScrollContainer setVerticalScroll(ScrollBar bar) {
        this.bar = bar;
        return this;
    }

    public ScrollBar getVerticalScroll() {
        return this.bar;
    }

    public int getVerticalScrollOffset() {
        return this.offset;
    }

    /** @return whether it has moved */
    public boolean setVerticalScrollOffset(int offset) {
        int before = this.offset;
        this.offset = Math.max(0, Math.min(offset, this.actualHeight - this.h));
        return this.offset != before;
    }

    int getActualHeight() {
        return this.actualHeight;
    }
}
