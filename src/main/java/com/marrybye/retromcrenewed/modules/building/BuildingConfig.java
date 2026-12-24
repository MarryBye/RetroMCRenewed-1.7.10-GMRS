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

    private BuildingConfig() {}
}
