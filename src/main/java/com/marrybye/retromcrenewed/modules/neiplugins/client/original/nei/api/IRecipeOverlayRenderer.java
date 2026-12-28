package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.GuiContainerManager;

public interface IRecipeOverlayRenderer {

    void renderOverlay(GuiContainerManager gui, Slot slot);
}
