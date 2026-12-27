package com.marrybye.retromcrenewed.modules.accessories;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class AccessoriesConfig {

    public static final OptionFile FILE = new OptionFile("accessories", AccessoriesConfig.class);

    /** The corners of the screen. */
    public enum Corner {
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT
    }

    /** Where the accessories open next to a slot for armour. */
    public enum Side {
        LEFT,
        RIGHT,
        BOTH
    }

    @Option(comment = "Slots for armour that is only seen, next to those of the armour.")
    public static boolean cosmeticArmor = true;

    @Option(comment = "Slots for spyglass, quiver, clock and belt and for the items of mods that use Baubles.")
    public static boolean accessories = true;

    @Option(comment = "On which side of a slot for armour its accessories open.")
    public static Side panelSide = Side.BOTH;

    @Option(comment = "Where a worn clock shows the time.")
    public static Corner clockCorner = Corner.TOP_RIGHT;

    @Option(comment = "A bundle on the belt fills the hand again when its last item is used up. The server decides.")
    public static boolean bundleRefills = true;

    @Option(comment = "A lantern on the belt lights the way, smoothly with the dynamic lights of Angelica.")
    public static boolean lanternLight = true;

    @Option(comment = "Monsters do not spawn in the light of lanterns on belts. The server decides.")
    public static boolean lanternStopsMonsters = true;

    private AccessoriesConfig() {}
}
