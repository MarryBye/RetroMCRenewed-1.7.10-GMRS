package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public interface IContainerObjectHandler {

    void guiTick(GuiContainer gui);

    void refresh(GuiContainer gui);

    void load(GuiContainer gui);

    ItemStack getStackUnderMouse(GuiContainer gui, int mousex, int mousey);

    boolean objectUnderMouse(GuiContainer gui, int mousex, int mousey);

    boolean shouldShowTooltip(GuiContainer gui);
}
