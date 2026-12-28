package com.marrybye.retromcrenewed.modules.emi.client.screen;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;

/** Recipes that are higher than the window. */
public class WidgetGroupTest {

    private static final int HEIGHT = 100;

    private static Widget at(int y) {
        return new Widget() {

            @Override
            public Bounds getBounds() {
                return new Bounds(0, y, 18, 18);
            }

            @Override
            public void render(DrawContext draw, int mouseX, int mouseY, float delta) {}
        };
    }

    private static WidgetGroup create(Widget... widgets) {
        WidgetGroup group = new WidgetGroup(null, 0, 0, 100, HEIGHT);
        for (Widget widget : widgets) group.add(widget);
        group.makeScrollable();
        return group;
    }

    @Test
    public void staysIfThereIsRoom() {
        WidgetGroup group = create(at(0), at(HEIGHT - 18));
        assertFalse(group.isScrollable());
        assertFalse(group.scroll(-1));
    }

    @Test
    public void stopsAtBothEnds() {
        Widget last = at(HEIGHT + 12);
        WidgetGroup group = create(at(0), last);
        assertFalse(group.scroll(1));
        assertTrue(group.scroll(-1));
        assertTrue(group.scroll(-1));
        assertEquals(30, group.getScroll(last));
        assertFalse(group.scroll(-1));
        assertTrue(group.scroll(5));
        assertEquals(0, group.getScroll(last));
    }

    @Test
    public void onlyTheVisiblePartIsUnderTheMouse() {
        Widget first = at(0);
        Widget last = at(HEIGHT + 12);
        WidgetGroup group = create(first, last);
        assertFalse(group.isOver(last, 5, HEIGHT + 15));
        group.scroll(-10);
        assertTrue(group.isOver(last, 5, HEIGHT - 5));
        assertFalse(group.isOver(first, 5, -20));
    }

    @Test
    public void buttonsBesideTheRecipeStay() {
        Widget button = at(50);
        WidgetGroup group = create(at(HEIGHT + 12));
        group.add(button);
        group.scroll(-1);
        assertEquals(0, group.getScroll(button));
    }
}
