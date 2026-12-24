package com.marrybye.retromcrenewed.modules.weather.client;

import java.util.List;

import net.minecraft.inventory.Slot;

/** Implemented by the GuiContainer mixin so the snow overlay can see the slots of every container screen. */
public interface IGuiContainerSlots {

    List<Slot> weather$slots();
}
