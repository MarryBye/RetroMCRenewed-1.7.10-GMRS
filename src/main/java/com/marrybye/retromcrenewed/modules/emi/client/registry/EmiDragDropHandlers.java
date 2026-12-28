package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.marrybye.retromcrenewed.api.emi.EmiDragDropHandler;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

public class EmiDragDropHandlers {

    public static Map<Class<?>, List<EmiDragDropHandler<?>>> fromClass = Maps.newHashMap();
    public static List<EmiDragDropHandler<?>> generic = Lists.newArrayList();

    public static void clear() {
        fromClass.clear();
        generic.clear();
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void render(GuiScreen screen, EmiIngredient stack, DrawContext draw, int mouseX, int mouseY,
        float delta) {
        if (fromClass.containsKey(screen.getClass())) {
            for (EmiDragDropHandler handler : fromClass.get(screen.getClass())) {
                handler.render(screen, stack, draw, mouseX, mouseY, delta);
            }
        }
        for (EmiDragDropHandler handler : generic) {
            handler.render(screen, stack, draw, mouseX, mouseY, delta);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static boolean dropStack(GuiScreen screen, EmiIngredient stack, int x, int y) {
        if (fromClass.containsKey(screen.getClass())) {
            for (EmiDragDropHandler handler : fromClass.get(screen.getClass())) {
                if (handler.dropStack(screen, stack, x, y)) {
                    return true;
                }
            }
        }
        for (EmiDragDropHandler handler : generic) {
            if (handler.dropStack(screen, stack, x, y)) {
                return true;
            }
        }
        return false;
    }
}
