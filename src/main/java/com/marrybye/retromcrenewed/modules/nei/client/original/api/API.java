package com.marrybye.retromcrenewed.modules.nei.client.original.api;

import net.minecraft.client.gui.inventory.GuiContainer;

import com.marrybye.retromcrenewed.modules.nei.client.original.recipe.ICraftingHandler;
import com.marrybye.retromcrenewed.modules.nei.client.original.recipe.IUsageHandler;

public class API {

    public static void registerRecipeHandler(ICraftingHandler handler) {}

    public static void registerUsageHandler(IUsageHandler handler) {}

    public static void registerGuiOverlay(Class<? extends GuiContainer> screen, String id, int x, int y) {}

    public static void registerGuiOverlayHandler(Class<? extends GuiContainer> screen, IOverlayHandler handler,
        String id) {}
}
