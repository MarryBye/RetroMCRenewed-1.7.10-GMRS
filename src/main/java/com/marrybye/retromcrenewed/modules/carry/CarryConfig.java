package com.marrybye.retromcrenewed.modules.carry;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class CarryConfig {

    public static final OptionFile FILE = new OptionFile("carry", CarryConfig.class);

    @Option(comment = "Sneaking and using a chest with an empty hand picks it up with its content. The server decides.")
    public static boolean carryChests = true;

    @Option(
        comment = "Furnaces, blast furnaces, smokers, dispensers, droppers, hoppers and brewing stands can be carried as well. The server decides.")
    public static boolean carryMachines = true;

    @Option(
        comment = "How fast a player walks who carries something, compared to others. The server decides.",
        min = 0.2D,
        max = 1.0D,
        step = 0.05D)
    public static double speed = 0.7D;

    @Option(
        comment = "Other blocks that can be carried. They need an inventory that is saved in their tile entity. The server decides.")
    public static String[] otherBlocks = { "IronChest:BlockIronChest", "Thaumcraft:blockChestHungry" };

    @Option(comment = "Blocks that cannot be carried although they are chests. The server decides.")
    public static String[] forbiddenBlocks = {};

    @Option(comment = "Shows above the hotbar how to pick up a block and how to put it down.")
    public static boolean showHints = true;

    private CarryConfig() {}
}
