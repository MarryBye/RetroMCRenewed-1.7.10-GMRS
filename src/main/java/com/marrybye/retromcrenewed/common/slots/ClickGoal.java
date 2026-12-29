package com.marrybye.retromcrenewed.common.slots;

/** Where a click sends what is in a slot of an item. The number goes to the server. */
public enum ClickGoal {

    /** As in all slots: to the mouse, or from it. */
    MOUSE,
    /** Only the part above the hotbar. */
    INVENTORY,
    HOTBAR,
    /** Into the chest or machine that is open, as a click with Shift does. */
    CONTAINER
}
