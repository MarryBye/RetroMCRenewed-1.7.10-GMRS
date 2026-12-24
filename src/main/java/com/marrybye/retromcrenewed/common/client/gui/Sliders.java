package com.marrybye.retromcrenewed.common.client.gui;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

import org.lwjgl.input.Mouse;

/** 1.7.10 has no class for sliders. Every mod makes its own out of a button, but always in the same way. */
public final class Sliders {

    private static final Class<?>[] DRAG_PARAMETERS = { Minecraft.class, int.class, int.class };
    private static final Map<Class<?>, Boolean> DRAGGABLE = new HashMap<>();

    private static GuiButton pressed;

    private Sliders() {}

    /** A slider draws its handle in mouseDragged, and pretends to be disabled to get a dark background. */
    public static boolean isSlider(GuiButton button) {
        return button.enabled && button.getHoverState(true) == 0
            && DRAGGABLE.computeIfAbsent(button.getClass(), Sliders::overridesDragging);
    }

    private static boolean overridesDragging(Class<?> type) {
        for (Class<?> current = type; current != null
            && current != GuiButton.class; current = current.getSuperclass()) {
            for (String name : new String[] { "mouseDragged", "func_146119_b" }) {
                try {
                    current.getDeclaredMethod(name, DRAG_PARAMETERS);
                    return true;
                } catch (NoSuchMethodException | LinkageError e) {
                    // Then a superclass may have it.
                }
            }
        }
        return false;
    }

    public static void press(GuiButton button) {
        pressed = button;
    }

    public static boolean isDragged(GuiButton button) {
        if (pressed != null && !Mouse.isButtonDown(0)) pressed = null;
        return pressed == button;
    }
}
