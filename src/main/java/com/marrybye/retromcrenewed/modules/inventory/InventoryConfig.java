package com.marrybye.retromcrenewed.modules.inventory;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class InventoryConfig {

    public static final OptionFile FILE = new OptionFile("inventory", InventoryConfig.class);

    @Option(
        comment = "Dragging with the right button puts one item into every slot on the way, each time it is crossed.")
    public static boolean rightDrag = true;

    @Option(comment = "Dragging with the left button collects the same items that are on the way.")
    public static boolean leftDrag = true;

    @Option(comment = "Dragging with the left button and Shift moves everything on the way to the other inventory.")
    public static boolean shiftDrag = true;

    @Option(comment = "The wheel moves single items between a slot and the other inventory: down away, up here.")
    public static boolean wheel = true;

    @Option(comment = "The wheel moves items the other way around.")
    public static boolean wheelInverted = false;

    @Option(comment = "The middle button sorts the inventory below the mouse.")
    public static boolean sort = true;

    @Option(comment = "The tabs of worn bags are above the inventory in all screens, also of other mods.")
    public static boolean bagsInAllScreens = true;

    private InventoryConfig() {}
}
