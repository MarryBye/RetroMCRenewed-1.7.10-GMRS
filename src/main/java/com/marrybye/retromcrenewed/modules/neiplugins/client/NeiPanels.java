package com.marrybye.retromcrenewed.modules.neiplugins.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.common.client.gui.SelfDrawnScreens;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.IContainerDrawHandler;

/** Screens that draw everything themselves call this at the moment for the lists of Not Enough Items. */
final class NeiPanels implements IContainerDrawHandler {

    @Override
    public void onPreDraw(GuiContainer gui) {}

    @Override
    public void renderObjects(GuiContainer gui, int mouseX, int mouseY) {
        SelfDrawnScreens.drawGuests(gui, mouseX, mouseY, 0);
    }

    @Override
    public void postRenderObjects(GuiContainer gui, int mouseX, int mouseY) {}

    @Override
    public void renderSlotUnderlay(GuiContainer gui, Slot slot) {}

    @Override
    public void renderSlotOverlay(GuiContainer gui, Slot slot) {}
}
