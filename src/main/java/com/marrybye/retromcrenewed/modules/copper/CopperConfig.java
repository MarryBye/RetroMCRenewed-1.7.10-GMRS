package com.marrybye.retromcrenewed.modules.copper;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class CopperConfig {

    public static final OptionFile FILE = new OptionFile("copper", CopperConfig.class);

    @Option(comment = "Copper blocks without wax oxidize over time.")
    public static boolean oxidation = true;

    @Option(comment = "Lightning rods attract lightning within 128 blocks.")
    public static boolean lightningRods = true;

    private CopperConfig() {}
}
