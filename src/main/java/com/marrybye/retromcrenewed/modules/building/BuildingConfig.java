package com.marrybye.retromcrenewed.modules.building;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of the building blocks. */
public final class BuildingConfig {

    public static final OptionFile FILE = new OptionFile("building", BuildingConfig.class)
        .legacy("villagertradesbackport");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.debugLogging")
    public static boolean debugLogging = false;

    @Option(
        category = "blocks",
        comment = "Register the building blocks of newer versions that villages are made of. Without them villages use blocks of 1.7.10.")
    public static boolean enableModernBlocks = true;

    @Option(
        category = "blocks",
        comment = "Beds throw back what falls on them and halve the damage, unless one sneaks.")
    public static boolean bouncyBeds = true;

    @Option(category = "blocks", comment = "Hoes turn coarse dirt into dirt and do not till podzol.")
    public static boolean modernHoes = true;

    private BuildingConfig() {}
}
