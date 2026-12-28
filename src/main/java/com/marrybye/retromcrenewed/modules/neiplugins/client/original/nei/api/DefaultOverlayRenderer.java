package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.util.List;

import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.GuiContainerManager;

/** EMI shows itself what is missing. */
public class DefaultOverlayRenderer implements IRecipeOverlayRenderer {

    public DefaultOverlayRenderer(List<PositionedStack> ingredients, IStackPositioner positioner) {}

    @Override
    public void renderOverlay(GuiContainerManager gui, Slot slot) {}
}
