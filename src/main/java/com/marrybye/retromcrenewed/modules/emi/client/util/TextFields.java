package com.marrybye.retromcrenewed.modules.emi.client.util;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

/** Whether the player is writing into a screen, which has no list of its text fields in 1.7.10. */
public final class TextFields {

    private static final Map<Class<?>, List<Field>> FIELDS = new HashMap<>();

    private TextFields() {}

    public static boolean isWriting(Object screen) {
        for (Field field : FIELDS.computeIfAbsent(screen.getClass(), TextFields::find)) {
            try {
                if (field.get(screen) instanceof GuiTextField text && text.isFocused()) return true;
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return false;
    }

    private static List<Field> find(Class<?> screen) {
        List<Field> found = new ArrayList<>();
        for (Class<?> type = screen; type != null && type != GuiScreen.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!GuiTextField.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                found.add(field);
            }
        }
        return found;
    }
}
