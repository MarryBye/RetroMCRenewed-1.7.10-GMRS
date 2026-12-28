package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.gui.inventory.GuiContainer;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IOverlayHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IStackPositioner;

/** Which screens can be filled with which recipes. */
public class RecipeInfo {

    private static final Map<String, IOverlayHandler> HANDLERS = new HashMap<>();
    private static final Map<String, IStackPositioner> POSITIONERS = new HashMap<>();
    private static final Map<Class<?>, int[]> OFFSETS = new HashMap<>();
    private static final int[] USUAL_OFFSET = { 5, 11 };

    private static String key(Class<?> gui, String ident) {
        return gui.getName() + " " + ident;
    }

    public static void registerOverlayHandler(Class<? extends GuiContainer> gui, IOverlayHandler handler,
        String ident) {
        HANDLERS.put(key(gui, ident), handler);
    }

    public static void registerGuiOverlay(Class<? extends GuiContainer> gui, String ident,
        IStackPositioner positioner) {
        POSITIONERS.put(key(gui, ident), positioner);
    }

    public static boolean hasDefaultOverlay(GuiContainer gui, String ident) {
        return POSITIONERS.containsKey(key(gui.getClass(), ident));
    }

    public static boolean hasOverlayHandler(GuiContainer gui, String ident) {
        return HANDLERS.containsKey(key(gui.getClass(), ident));
    }

    public static IOverlayHandler getOverlayHandler(GuiContainer gui, String ident) {
        return HANDLERS.get(key(gui.getClass(), ident));
    }

    public static IStackPositioner getStackPositioner(GuiContainer gui, String ident) {
        return POSITIONERS.get(key(gui.getClass(), ident));
    }

    public static void setGuiOffset(Class<? extends GuiContainer> gui, int x, int y) {
        OFFSETS.put(gui, new int[] { x, y });
    }

    public static int[] getGuiOffset(GuiContainer gui) {
        return getOffset(gui.getClass());
    }

    public static int[] getOffset(Class<?> gui) {
        return OFFSETS.getOrDefault(gui, USUAL_OFFSET);
    }
}
