package com.marrybye.retromcrenewed.modules.weather.client;

/** Implemented by the GuiContainer mixin so the snow overlay can use the real panel bounds. */
public interface IGuiContainerBounds {

    int weather$guiLeft();

    int weather$guiTop();

    int weather$guiWidth();

    int weather$guiHeight();

    boolean weather$inForegroundLayer();
}
