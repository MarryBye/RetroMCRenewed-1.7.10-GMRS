package com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip;

import com.marrybye.retromcrenewed.api.emi.shim.client.util.math.Vec2i;

public interface TooltipPositioner {

    public Vec2i getPosition(int screenWidth, int screenHeight, int x, int y, int w, int h);
}
