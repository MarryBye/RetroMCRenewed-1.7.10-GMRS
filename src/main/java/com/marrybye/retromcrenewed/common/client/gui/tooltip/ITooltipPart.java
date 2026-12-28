package com.marrybye.retromcrenewed.common.client.gui.tooltip;

/** One line or picture of a tooltip. */
public interface ITooltipPart {

    int getWidth();

    int getHeight();

    void draw(int x, int y);
}
