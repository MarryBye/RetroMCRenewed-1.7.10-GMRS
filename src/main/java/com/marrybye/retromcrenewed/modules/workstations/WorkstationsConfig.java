package com.marrybye.retromcrenewed.modules.workstations;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Which workstation blocks are registered. */
public final class WorkstationsConfig {

    public static final OptionFile FILE = new OptionFile("workstations", WorkstationsConfig.class)
        .legacy("villagertradesbackport");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.debugLogging")
    public static boolean debugLogging = false;

    @Option(category = "blocks", comment = "Register the Lectern workstation block.")
    public static boolean enableLectern = true;

    @Option(category = "blocks", comment = "Register the Grindstone workstation block.")
    public static boolean enableGrindstone = true;

    @Option(category = "blocks", comment = "Register the Composter workstation block.")
    public static boolean enableComposter = true;

    @Option(category = "blocks", comment = "Register the BlastFurnace workstation block.")
    public static boolean enableBlastFurnace = true;

    @Option(category = "blocks", comment = "Register the Smoker workstation block.")
    public static boolean enableSmoker = true;

    @Option(category = "blocks", comment = "Register the Barrel workstation block.")
    public static boolean enableBarrel = true;

    @Option(category = "blocks", comment = "Register the Stonecutter workstation block.")
    public static boolean enableStonecutter = true;

    @Option(category = "blocks", comment = "Register the CartographyTable workstation block.")
    public static boolean enableCartographyTable = true;

    @Option(category = "blocks", comment = "Register the Loom workstation block.")
    public static boolean enableLoom = true;

    @Option(category = "blocks", comment = "Register the SmithingTable workstation block.")
    public static boolean enableSmithingTable = true;

    @Option(category = "blocks", comment = "Register the FletchingTable workstation block.")
    public static boolean enableFletchingTable = true;

    @Option(category = "blocks", comment = "Register the Bell workstation block.")
    public static boolean enableBell = true;

    @Option(
        category = "enchanting",
        comment = "The enchanting table of 26.4: three offers with a hint, paid with lapis lazuli and up to three levels.")
    public static boolean modernEnchanting = true;

    @Option(
        category = "enchanting",
        comment = "Levels that other offers cost. -1 removes the button.",
        min = -1,
        max = 100)
    public static int refreshLevels = 1;

    @Option(category = "enchanting", comment = "Lapis lazuli that other offers cost.", min = 0, max = 64)
    public static int refreshLapis = 1;

    private WorkstationsConfig() {}
}
