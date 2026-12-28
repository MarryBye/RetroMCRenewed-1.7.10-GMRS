package com.marrybye.retromcrenewed.api.emi;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.retromcrenewed.api.emi.widget.Bounds;

public interface EmiScreenBoundsProvider<T extends GuiScreen> {

    /**
     * Provides the bounds for a given screen.
     * Return null or Bounds.EMPTY if this provider does not handle the screen.
     *
     * @param screen The screen to get bounds for
     * @return The bounds for the screen, or null if not handled
     */
    Bounds getBounds(T screen);
}
