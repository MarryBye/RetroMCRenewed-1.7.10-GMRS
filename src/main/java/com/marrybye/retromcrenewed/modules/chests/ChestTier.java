package com.marrybye.retromcrenewed.modules.chests;

import java.util.Locale;

/** The larger chests in the order in which they are made. */
public enum ChestTier {

    COPPER(36, "ingotCopper"),
    GOLD(45, "ingotGold"),
    IRON(54, "ingotIron"),
    DIAMOND(63, "gemDiamond"),
    NETHERITE(70, "ingotNetherite");

    private static final ChestTier[] VALUES = values();

    /** Of a single chest. */
    public final int slots;
    /** Name of its material in the ore dictionary. */
    public final String material;

    ChestTier(int slots, String material) {
        this.slots = slots;
        this.material = material;
    }

    public static ChestTier get(int number) {
        return VALUES[Math.max(0, Math.min(VALUES.length - 1, number))];
    }

    public String getName() {
        return this.name()
            .toLowerCase(Locale.ROOT);
    }
}
