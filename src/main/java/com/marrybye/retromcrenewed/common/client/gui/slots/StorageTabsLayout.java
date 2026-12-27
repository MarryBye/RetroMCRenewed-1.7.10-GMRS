package com.marrybye.retromcrenewed.common.client.gui.slots;

/** Where the tabs of the storages and their slots are in the window of the inventory. */
enum StorageTabsLayout implements HeldSlotCell.Layout {

    SURVIVAL(7, 83, 70, 169, 173),
    CREATIVE(8, 53, 40, 188, 192);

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

    StorageTabsLayout(int left, int top, int barTop, int barRight, int scrollLeft) {
        this.left = left;
        this.top = top;
        this.barTop = barTop;
        this.barRight = barRight;
        this.scrollLeft = scrollLeft;
        this.scrollTop = top - 2;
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
