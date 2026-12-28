package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.function.Consumer;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.API;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.INEIGuiHandler;

/** Plugins only say whether one slot of the list is covered by their screen, so all slots are asked for. */
final class NeiCoveredArea {

    private static final int SLOT = 18;

    private NeiCoveredArea() {}

    static void find(GuiScreen screen, Consumer<Bounds> areas) {
        if (!(screen instanceof GuiContainer window)) return;
        for (int y = 0; y < screen.height; y += SLOT) {
            int start = -1;
            for (int x = 0; x <= screen.width; x += SLOT) {
                boolean isCovered = x < screen.width && isCovered(window, x, y);
                if (isCovered && start < 0) start = x;
                if (isCovered || start < 0) continue;
                areas.accept(new Bounds(start, y, x - start, SLOT));
                start = -1;
            }
        }
    }

    private static boolean isCovered(GuiContainer window, int x, int y) {
        for (INEIGuiHandler handler : API.guiHandlers)
            if (handler.hideItemPanelSlot(window, x, y, SLOT, SLOT)) return true;
        return false;
    }
}
