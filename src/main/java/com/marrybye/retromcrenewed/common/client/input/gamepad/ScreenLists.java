package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiSlot;

import com.marrybye.retromcrenewed.common.client.gui.Wheel;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiSlotAccessor;

/** The scrolled lists of the open screen. What was drawn last counts, as for the wheel. */
final class ScreenLists {

    /** What the names of the targets in lists start with. */
    static final String ROW = "row:";

    /** The buttons of the entries of lists. */
    private static final Map<Class<?>, List<Field>> BUTTONS = new HashMap<>();

    private ScreenLists() {}

    private static List<GuiSlot> getAll() {
        List<GuiSlot> lists = new ArrayList<>();
        for (Wheel.IList drawn : Wheel.getLists()) if (drawn instanceof GuiSlot list) lists.add(list);
        return lists;
    }

    /** The one at this place, or else any. Null if there is none. */
    static GuiSlot find(int x, int y) {
        List<GuiSlot> lists = getAll();
        for (GuiSlot list : lists) if (contains(list, x, y)) return list;
        return lists.isEmpty() ? null : lists.get(0);
    }

    static boolean contains(GuiSlot list, int x, int y) {
        return x >= list.left && x < list.right && y >= list.top && y < list.bottom;
    }

    /** What can be chosen in the visible rows: their buttons, or else the whole row. */
    static List<FocusTarget> getRows() {
        List<FocusTarget> rows = new ArrayList<>();
        List<GuiSlot> lists = getAll();
        for (int i = 0; i < lists.size(); i++) addRows(lists.get(i), ROW + i + ":", rows);
        return rows;
    }

    private static void addRows(GuiSlot list, String name, List<FocusTarget> rows) {
        int width = list.getListWidth();
        int first = list.top + 4 + list.headerPadding - list.getAmountScrolled();
        for (int i = 0; i < ((GuiSlotAccessor) list).common$getSize(); i++) {
            int y = first + i * list.slotHeight;
            FocusTarget row = new FocusTarget(
                name + i,
                list.left + (list.width - width) / 2,
                y,
                width,
                list.slotHeight - 4);
            if (row.centerY() <= list.top || row.centerY() >= list.bottom) continue;
            List<GuiButton> buttons = list instanceof GuiListExtended entries ? getButtons(entries.getListEntry(i))
                : Collections.emptyList();
            if (buttons.isEmpty()) rows.add(row);
            for (int j = 0; j < buttons.size(); j++) {
                GuiButton button = buttons.get(j);
                if (!button.enabled || !button.visible) continue;
                // The entry moves its buttons only when it is drawn.
                int buttonY = Math.abs(button.yPosition - y) < list.slotHeight ? button.yPosition : y;
                rows.add(new FocusTarget(name + i + ":" + j, button.xPosition, buttonY, button.width, button.height));
            }
        }
    }

    private static List<GuiButton> getButtons(Object entry) {
        List<GuiButton> buttons = new ArrayList<>();
        for (Field field : BUTTONS.computeIfAbsent(entry.getClass(), ScreenLists::findButtonFields)) {
            try {
                if (field.get(entry) instanceof GuiButton button) buttons.add(button);
            } catch (IllegalAccessException e) {
                return Collections.emptyList();
            }
        }
        return buttons;
    }

    private static List<Field> findButtonFields(Class<?> entry) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> type = entry; type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !GuiButton.class.isAssignableFrom(field.getType()))
                    continue;
                field.setAccessible(true);
                fields.add(field);
            }
        }
        return fields;
    }
}
