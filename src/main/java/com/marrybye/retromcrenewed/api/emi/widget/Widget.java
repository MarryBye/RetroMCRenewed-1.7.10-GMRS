package com.marrybye.retromcrenewed.api.emi.widget;

import java.util.Collections;
import java.util.List;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.Drawable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;

public abstract class Widget implements Drawable {

    public abstract Bounds getBounds();

    public abstract void render(DrawContext draw, int mouseX, int mouseY, float delta);

    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        return Collections.emptyList();
    }

    /** Whether the mouse gets the cursor of something that can be clicked over it. */
    public boolean isClickable() {
        return false;
    }

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        return false;
    }

    /**
     * @param amount how far the wheel has turned, more than 0 for up
     * @return whether the widget did something with it, so that the page stays where it is
     */
    public boolean mouseScrolled(int mouseX, int mouseY, int amount) {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }
}
