package com.marrybye.retromcrenewed.modules.textures.client;

import net.minecraft.client.gui.GuiButton;

import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.common.client.gui.Sliders;

/** Draws the sliders of the game and of all mods like those of 26.4. They take their handle out of a button. */
public final class ModernSlider {

    private static GuiButton drawn;
    private static boolean highlighted;

    private ModernSlider() {}

    public static boolean isDrawnBy(GuiButton button) {
        return ModernGui.hasWidgets() && Sliders.isSlider(button);
    }

    /** From here on the slider draws its handle. */
    public static void start(GuiButton button, boolean hovered) {
        drawn = button;
        highlighted = hovered || Sliders.isDragged(button);
    }

    public static void stop() {
        drawn = null;
    }

    /** Returns whether this was one half of the handle, which is then drawn already. */
    public static boolean drawHandle(int x, int y, int u, int v, int width, int height) {
        if (drawn == null || width != 4 || v != 66 && v != 86 || u != 0 && u != 196) return false;
        if (u == 0) ModernGui.drawSliderHandle(x, y, height, highlighted);
        return true;
    }
}
