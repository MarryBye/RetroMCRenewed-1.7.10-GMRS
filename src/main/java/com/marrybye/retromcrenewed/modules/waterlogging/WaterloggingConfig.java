package com.marrybye.retromcrenewed.modules.waterlogging;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of blocks that hold water. */
public final class WaterloggingConfig {

    public static final OptionFile FILE = new OptionFile("waterlogging", WaterloggingConfig.class)
        .legacy("oceansandcaves");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.enableDebugLogging")
    public static boolean debugLogging = false;

    @Option(comment = "Allow supported blocks to hold water.", legacy = "fluidlog.enabled", redraw = true)
    public static boolean enabled = true;

    @Option(
        comment = "Render a water surface inside waterlogged blocks.",
        legacy = "fluidlog.renderWater",
        redraw = true)
    public static boolean renderWater = true;

    @Option(
        comment = "Let waterlogged blocks hydrate farmland and sugar cane like a water source.",
        legacy = "fluidlog.farmlandHydration")
    public static boolean farmlandHydration = true;

    @Option(
        comment = "Additional block registry names that can be waterlogged.",
        legacy = "fluidlog.extraBlocks",
        redraw = true)
    public static String[] extraBlocks = new String[0];

    private WaterloggingConfig() {}

    public static void save() {
        FILE.save();
    }
}
