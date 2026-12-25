package com.marrybye.retromcrenewed.modules.boats;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class BoatsConfig {

    public static final OptionFile FILE = new OptionFile("boats", BoatsConfig.class);

    @Option(
        comment = "The boat of 1.7.10 becomes the oak boat of 26.4, also in worlds that exist already. Boats of other mods stay as they are.")
    public static boolean replaceOldBoats = true;

    private BoatsConfig() {}
}
