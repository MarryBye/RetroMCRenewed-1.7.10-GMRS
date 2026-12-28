package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.mixins.early.emi.client.GuiContainerAccessor;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadManager;

/** Places in windows that lead to all recipes of a kind, like the arrow of a furnace. */
public final class EmiRecipeAreas {

    private static final class Area {

        final Bounds bounds;
        final EmiRecipeCategory category;

        Area(Bounds bounds, EmiRecipeCategory category) {
            this.bounds = bounds;
            this.category = category;
        }
    }

    private static final Map<Class<?>, List<Area>> AREAS = new HashMap<>();

    private EmiRecipeAreas() {}

    public static void clear() {
        AREAS.clear();
    }

    /** @param bounds inside of the window */
    public static void add(Class<?> screen, Bounds bounds, EmiRecipeCategory category) {
        AREAS.computeIfAbsent(screen, key -> new ArrayList<>())
            .add(new Area(bounds, category));
    }

    /** Null if there is nothing at this place. */
    public static EmiRecipeCategory find(GuiScreen screen, int x, int y) {
        if (!(screen instanceof GuiContainer window) || !EmiReloadManager.isLoaded()) return null;
        int left = ((GuiContainerAccessor) window).getGuiLeft();
        int top = ((GuiContainerAccessor) window).getGuiTop();
        for (Area area : AREAS.getOrDefault(window.getClass(), Collections.emptyList()))
            if (area.bounds.contains(x - left, y - top) && !EmiRecipes.manager.getRecipes(area.category)
                .isEmpty()) return area.category;
        return null;
    }
}
