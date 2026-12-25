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

    @Option(comment = "Slots for armour that is only seen, next to those of the armour.")
    public static boolean cosmeticArmor = true;

    @Option(comment = "Slots for spyglass, quiver, clock and belt and for the items of mods that use Baubles.")
    public static boolean accessories = true;

    @Option(comment = "Where a worn clock shows the time.")
    public static Corner clockCorner = Corner.TOP_RIGHT;

    @Option(comment = "A lantern on the belt lights the way. The server decides.")
    public static boolean lanternLight = true;

    private AccessoriesConfig() {}
}
