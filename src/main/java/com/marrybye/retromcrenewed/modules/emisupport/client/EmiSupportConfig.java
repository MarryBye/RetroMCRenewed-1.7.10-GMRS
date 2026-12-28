package com.marrybye.retromcrenewed.modules.emisupport.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** What EMI is told about this mod. Each kind of information can be left out. */
public final class EmiSupportConfig {

    public static final OptionFile FILE = new OptionFile("emisupport", EmiSupportConfig.class);

    @Option(comment = "Recipes of the stonecutter, the sawmill, the loom, the smithing table and all other stations.")
    public static boolean stations = true;

    @Option(
        comment = "Crafting recipes whose result depends on what is used: dyeing, tipped arrows, copies of banners.")
    public static boolean specialCrafting = true;

    @Option(comment = "Repair kits and the grindstone.")
    public static boolean repairs = true;

    @Option(comment = "What tools, water and wax turn blocks into, and what is done in cauldrons.")
    public static boolean worldInteractions = true;

    @Option(comment = "Makes room for everything that sticks out of a window: open bags, slots, buttons, effects.")
    public static boolean areas = true;

    @Option(comment = "At which heights ores lie, in which dimensions and biomes. Uses the options of this game.")
    public static boolean ores = true;

    @Option(comment = "What mobs drop, how many and how often.")
    public static boolean mobLoot = true;

    @Option(comment = "Where mobs appear.")
    public static boolean mobSpawns = true;

    @Option(comment = "What villagers of all professions and wandering traders buy and sell.")
    public static boolean trades = true;

    @Option(comment = "What is in the chests of structures, what is fished and what piglins give for gold.")
    public static boolean loot = true;

    @Option(comment = "What blocks drop if they do not drop themselves.")
    public static boolean blockDrops = true;

    @Option(comment = "How structures of several blocks are built: portals, golems, altars and machines.")
    public static boolean multiblocks = true;

    @Option(comment = "In which dimensions and biomes the server found flowers, trees, stones and other blocks.")
    public static boolean blockPlaces = true;

    @Option(comment = "How to get things that are neither made nor dropped.")
    public static boolean hints = true;

    @Option(comment = "Pages for mods with ways of their own to make things, such as Thaumcraft and its aspects.")
    public static boolean modPages = true;

    private EmiSupportConfig() {}
}
