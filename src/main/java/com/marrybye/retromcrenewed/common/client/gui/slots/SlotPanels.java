package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;

/**
 * Panels with more slots that open over a slot while the mouse is there, and over each other: the accessories over
 * those
 * for armour, the slots of a quiver over the quiver. They close when the mouse leaves them. Positions are relative to
 * the window of the screen.
 */
public final class SlotPanels {

    /** What the mixin gives of the screen. */
    public interface Screen {

        void common$drawSlot(Slot slot);

        void common$drawItemTooltip(ItemStack stack, int x, int y);

        void common$drawTextTooltip(String text, int x, int y);

        int common$getLeft();

        int common$getTop();

        int common$getWidth();

        /** Its place on the screen. */
        Rectangle common$getWindow();
    }

    /** Knows which slots have a panel. */
    public interface Source {

        /**
         * The cells around this slot and the slot itself, or null if there is nothing to open.
         *
         * @param below the slot over which the panel with this slot is open, or null if the slot is in no panel
         */
        List<SlotCell> open(GuiContainer gui, Slot slot, Slot below);
    }

    private static final class Panel {

        final Source source;
        final Slot anchor;
        final Slot below;
        List<SlotCell> cells = Collections.emptyList();
        int left;
        int top;
        int right;
        int bottom;

        Panel(Source source, Slot anchor, Slot below) {
            this.source = source;
            this.anchor = anchor;
            this.below = below;
        }

        boolean build(GuiContainer gui) {
            this.release();
            List<SlotCell> built = this.source.open(gui, this.anchor, this.below);
            if (built == null) return false;
            this.cells = built;
            this.left = this.top = Integer.MAX_VALUE;
            this.right = this.bottom = Integer.MIN_VALUE;
            for (SlotCell cell : built) {
                this.left = Math.min(this.left, cell.getX() - 1 - BORDER);
                this.top = Math.min(this.top, cell.getY() - 1 - BORDER);
                this.right = Math.max(this.right, cell.getX() - 1 + SlotCell.SIZE + BORDER);
                this.bottom = Math.max(this.bottom, cell.getY() - 1 + SlotCell.SIZE + BORDER);
            }
            return true;
        }

        void release() {
            for (SlotCell cell : this.cells) cell.release();
            this.cells = Collections.emptyList();
        }

        boolean covers(int x, int y) {
            return SlotCell.contains(this.left, this.top, this.right - this.left, this.bottom - this.top, x, y);
        }

        SlotCell find(Slot slot) {
            for (SlotCell cell : this.cells) if (cell.slot == slot) return cell;
            return null;
        }
    }

    private static final int BORDER = 4;
    /** Tooltips begin this much higher than the place that they are given. */
    private static final int TOOLTIP_OFFSET = 16;

    private static final List<Source> SOURCES = new ArrayList<>();
    /** The last one is on top. */
    private static final List<Panel> OPEN = new ArrayList<>();
    private static GuiContainer screen;
    private static boolean isDrawing;

    private SlotPanels() {}

    public static void add(Source source) {
        SOURCES.add(source);
    }

    public static boolean isOpen(GuiContainer gui) {
        return screen == gui && !OPEN.isEmpty();
    }

    /** Where the open panels are on the screen. */
    public static List<Rectangle> getWindows(GuiContainer gui) {
        if (!isOpen(gui)) return Collections.emptyList();
        List<Rectangle> windows = new ArrayList<>();
        for (Panel panel : OPEN) windows.add(
            new Rectangle(
                ((Screen) gui).common$getLeft() + panel.left,
                ((Screen) gui).common$getTop() + panel.top,
                panel.right - panel.left,
                panel.bottom - panel.top));
        return windows;
    }

    private static Panel getTop() {
        return OPEN.get(OPEN.size() - 1);
    }

    private static void closeTop() {
        OPEN.remove(OPEN.size() - 1)
            .release();
    }

    public static void close() {
        while (!OPEN.isEmpty()) closeTop();
        screen = null;
    }

    /** Before each frame. */
    public static void update(GuiContainer gui, int x, int y) {
        if (screen != gui) close();
        screen = gui;
        while (!OPEN.isEmpty() && !getTop().covers(x, y)) closeTop();
        // What was put on or taken out changes the panels.
        for (int i = 0; i < OPEN.size(); i++) {
            if (OPEN.get(i)
                .build(gui)) continue;
            while (OPEN.size() > i) closeTop();
        }
        Slot hovered = findSlot(gui, x, y);
        if (hovered != null) openOver(gui, hovered);
        Cursors.setCovered(isOpen(gui));
    }

    private static Slot findSlot(GuiContainer gui, int x, int y) {
        if (!OPEN.isEmpty()) {
            for (SlotCell cell : getTop().cells) if (cell.isOver(x, y)) return cell.slot;
            return null;
        }
        for (Object entry : gui.inventorySlots.inventorySlots) {
            Slot slot = (Slot) entry;
            if (slot.func_111238_b() && SlotCell
                .contains(slot.xDisplayPosition - 1, slot.yDisplayPosition - 1, SlotCell.SIZE, SlotCell.SIZE, x, y))
                return slot;
        }
        return null;
    }

    private static void openOver(GuiContainer gui, Slot slot) {
        for (Source source : SOURCES) {
            if (!OPEN.isEmpty() && getTop().source == source) continue;
            Panel panel = new Panel(source, slot, OPEN.isEmpty() ? null : getTop().anchor);
            if (!panel.build(gui)) continue;
            OPEN.add(panel);
            return;
        }
    }

    /** The cells of the panel on top, none if no panel is open. */
    public static List<SlotCell> getCells(GuiContainer gui) {
        return isOpen(gui) ? getTop().cells : Collections.emptyList();
    }

    /** Whether a panel decides about the mouse here, and not what is below it. */
    public static boolean covers(GuiContainer gui, int x, int y) {
        return isOpen(gui) && getTop().covers(x, y);
    }

    public static boolean isOver(Slot slot, int x, int y) {
        SlotCell cell = getTop().find(slot);
        return cell != null && cell.isOver(x, y);
    }

    /** The slots of the panels wait until those are drawn. */
    public static boolean delays(GuiContainer gui, Slot slot) {
        if (!isOpen(gui) || isDrawing) return false;
        for (Panel panel : OPEN) if (panel.find(slot) != null) return true;
        return false;
    }

    public static boolean click(GuiContainer gui, int x, int y, int button) {
        if (!covers(gui, x, y)) return false;
        for (SlotCell cell : getTop().cells) if (cell.click(gui, x, y, button)) return true;
        return false;
    }

    /** Over everything else in the window, below the item at the mouse. */
    public static void draw(GuiContainer gui, int x, int y) {
        if (!isOpen(gui)) return;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        isDrawing = true;
        for (Panel panel : OPEN) {
            GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glColor4f(1, 1, 1, 1);
            drawWindow(gui, panel);
            for (SlotCell cell : panel.cells) drawCell((Screen) gui, cell, panel == getTop(), x, y);
        }
        isDrawing = false;
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawWindow(Gui gui, Panel panel) {
        WindowPanel.draw(gui, panel.left, panel.top, panel.right - panel.left, panel.bottom - panel.top);
        for (SlotCell cell : panel.cells) WindowPanel.drawSlot(gui, cell.getX() - 1, cell.getY() - 1);
    }

    static void drawCell(Screen gui, SlotCell cell, boolean isOnTop, int mouseX, int mouseY) {
        int x = cell.getX();
        int y = cell.getY();
        boolean isOver = isOnTop && cell.isOver(mouseX, mouseY);
        if (isOver && ModernGui.hasWidgets()) {
            ModernGui.SLOT_BACK.draw(x - 4, y - 4, 24, 24);
            GL11.glDisable(GL11.GL_BLEND);
        }
        if (!cell.slot.getHasStack()) cell.drawEmpty();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        gui.common$drawSlot(cell.slot);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        if (isOver) {
            if (ModernGui.hasWidgets()) ModernGui.SLOT_FRONT.draw(x - 4, y - 4, 24, 24);
            else Gui.drawRect(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
        cell.drawFront(mouseX, mouseY);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** Tooltips are below the panels, so that they do not cover them. */
    public static int getTooltipY(GuiContainer gui, int mouseY) {
        if (!isOpen(gui)) return mouseY;
        int bottom = 0;
        for (Panel panel : OPEN) bottom = Math.max(bottom, panel.bottom);
        return Math.max(mouseY, ((Screen) gui).common$getTop() + bottom + TOOLTIP_OFFSET);
    }

    /** The game describes the items in slots of the container, and this everything else. */
    public static void drawTooltip(GuiContainer gui, int x, int y) {
        if (!isOpen(gui) || Minecraft.getMinecraft().thePlayer.inventory.getItemStack() != null) return;
        Screen draws = (Screen) gui;
        int screenX = x + draws.common$getLeft();
        int screenY = getTooltipY(gui, y + draws.common$getTop());
        for (SlotCell cell : getTop().cells) {
            String text = cell.getTooltip(x, y);
            if (text != null) {
                draws.common$drawTextTooltip(text, screenX, screenY);
                return;
            }
            if (!cell.isOver(x, y) || cell.getDescribed() == null) continue;
            draws.common$drawItemTooltip(cell.getDescribed(), screenX, screenY);
            return;
        }
    }
}
