package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Where the tabs of the storages and their slots are in the window of a screen. */
final class StorageTabsLayout implements HeldSlotCell.Layout {

    /** Its window is wider than the inventory in it. */
    static final StorageTabsLayout CREATIVE = new StorageTabsLayout(8, 53, 40, 188, 192);
    /** From the slots up to the lower edge of the buttons above them. */
    private static final int BAR_HEIGHT = 13;

    static final int COLUMNS = 9;
    static final int ROWS = 3;
    /** More than these get arrows, which take the place of one. */
    static final int MOST_TABS = 5;

    /** The main inventory, in whose place the slots are. */
    final int left;
    final int top;
    final int width = COLUMNS * SlotCell.SIZE;
    final int height = ROWS * SlotCell.SIZE;
    final int barTop;
    final int barRight;
    final int scrollLeft;
    final int scrollTop;

    private StorageTabsLayout(int left, int top, int barTop, int barRight, int scrollLeft) {
        this.left = left;
        this.top = top;
        this.barTop = barTop;
        this.barRight = barRight;
        this.scrollLeft = scrollLeft;
        this.scrollTop = top - 2;
    }

    /**
     * Finds the place in the window of any screen: above the inventory of the player, on the right if nothing is there.
     *
     * @param slots x and y of the 27 slots of the main inventory
     * @param taken x, y, width and height of everything that the buttons must not cover
     * @param bar   the width of the buttons
     * @return null if the slots are not three rows of nine
     */
    static StorageTabsLayout find(List<int[]> slots, List<int[]> taken, int bar, int windowWidth) {
        if (slots.size() != COLUMNS * ROWS) return null;
        int left = Integer.MAX_VALUE;
        int top = Integer.MAX_VALUE;
        for (int[] slot : slots) {
            left = Math.min(left, slot[0]);
            top = Math.min(top, slot[1]);
        }
        Set<Integer> places = new HashSet<>();
        for (int[] slot : slots) {
            int x = slot[0] - left;
            int y = slot[1] - top;
            if (x % SlotCell.SIZE != 0 || y % SlotCell.SIZE != 0
                || x >= COLUMNS * SlotCell.SIZE
                || y >= ROWS * SlotCell.SIZE
                || !places.add(x * 1000 + y)) return null;
        }
        int x = left - 1;
        int y = top - 1;
        int barTop = y - BAR_HEIGHT;
        int right = x + COLUMNS * SlotCell.SIZE;
        for (int end = right; end - bar >= x; end--) {
            if (isFree(taken, end - bar, barTop, bar)) return new StorageTabsLayout(x, y, barTop, end, right + 4);
        }
        // No room above the inventory: beside the window at the same height.
        return new StorageTabsLayout(x, y, barTop, Math.max(windowWidth, right) + 2 + bar, right + 4);
    }

    private static boolean isFree(List<int[]> taken, int x, int y, int width) {
        for (int[] other : taken) {
            if (x < other[0] + other[2] && other[0] < x + width
                && y < other[1] + other[3]
                && other[1] < y + InventoryTabs.BUTTON) return false;
        }
        return true;
    }

    @Override
    public int getX(int index) {
        return this.left + 1 + index % COLUMNS * SlotCell.SIZE;
    }

    @Override
    public int getY(int index) {
        return this.top + 1 + index / COLUMNS * SlotCell.SIZE;
    }

    /** Few slots are in the middle, in as many columns as the item wants if three rows are enough for them. */
    HeldSlotCell.Layout center(int count, int wantedColumns) {
        if (count >= COLUMNS * ROWS) return this;
        int columns = Math.min(COLUMNS, Math.max(Math.min(wantedColumns, count), (count + ROWS - 1) / ROWS));
        int x = this.left + 1 + (this.width - columns * SlotCell.SIZE) / 2;
        int y = this.top + 1 + (this.height - (count + columns - 1) / columns * SlotCell.SIZE) / 2;
        return new HeldSlotCell.Layout() {

            @Override
            public int getX(int index) {
                return x + index % columns * SlotCell.SIZE;
            }

            @Override
            public int getY(int index) {
                return y + index / columns * SlotCell.SIZE;
            }
        };
    }

    static int countHiddenRows(int slots) {
        return Math.max(0, (slots + COLUMNS - 1) / COLUMNS - ROWS);
    }

    static int countShownTabs(int tabs) {
        return tabs > MOST_TABS ? MOST_TABS - 1 : tabs;
    }

    static int clampFirstTab(int first, int tabs) {
        return Math.max(0, Math.min(first, tabs - countShownTabs(tabs)));
    }
}
