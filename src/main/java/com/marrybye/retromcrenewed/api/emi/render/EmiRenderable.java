package com.marrybye.retromcrenewed.api.emi.render;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;

/**
 * Provides a method to render something at a position
 */
public interface EmiRenderable {

    void render(DrawContext draw, int x, int y, float delta);
}
