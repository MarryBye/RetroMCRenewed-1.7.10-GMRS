package com.marrybye.retromcrenewed.modules.wetlands;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of mangrove swamps and frogs. */
public final class WetlandsConfig {

    public static final OptionFile FILE = new OptionFile("wetlands", WetlandsConfig.class).legacy("oceansandcaves");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.enableDebugLogging")
    public static boolean debugLogging = false;

    @Option(
        comment = "Generate hot wetland mangrove swamps as a separate biome.",
        legacy = "ocean.generateMangroveSwamps")
    public static boolean generateMangroveSwamps = true;

    @Option(comment = "Spawn frogs and tadpoles in swamps and mangrove swamps.", legacy = "ocean.spawnFrogs")
    public static boolean spawnFrogs = true;

    @Option(
        category = "ids",
        comment = "Biome id for Mangrove Swamp (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int mangroveSwampId = -1;

    private WetlandsConfig() {}

    public static void save() {
        FILE.save();
    }
}
