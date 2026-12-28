package com.marrybye.retromcrenewed.common.client.gui.tooltip;

/** How far a tooltip that is higher than the screen has been scrolled. */
final class TooltipScroll {

    private static final int STEP = 2 * TextPart.HEIGHT;

    private Object subject;
    private int offset;
    private int hidden;
    /** The frame in which there was a tooltip to scroll. */
    private boolean isNeeded;

    /** Before each frame. */
    void start() {
        if (!this.isNeeded) this.subject = null;
        this.isNeeded = false;
    }

    /** @return how much of the top is not seen */
    int update(Object shown, int contentHeight, int visibleHeight) {
        if (!shown.equals(this.subject)) this.offset = 0;
        this.subject = shown;
        this.hidden = Math.max(0, contentHeight - visibleHeight);
        this.isNeeded = this.hidden > 0;
        this.offset = Math.min(this.offset, this.hidden);
        return this.offset;
    }

    boolean isNeeded() {
        return this.isNeeded;
    }

    /** @param steps above 0 for up */
    void scroll(float steps) {
        this.offset = Math.max(0, Math.min(this.hidden, this.offset - Math.round(steps * STEP)));
    }
}
