package com.marrybye.retromcrenewed.api.emi.shim.client.gui;

import net.minecraft.client.gui.Gui;

public abstract class AbstractParentElement extends Gui implements ParentElement {

    private Element focused;
    private boolean dragging;

    @Override
    public final boolean isDragging() {
        return this.dragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    @Override
    public Element getFocused() {
        return this.focused;
    }

    @Override
    public void setFocused(Element focused) {
        if (this.focused != null) {
            this.focused.setFocused(false);
        }
        if (focused != null) {
            focused.setFocused(true);
        }
        this.focused = focused;
    }
}
