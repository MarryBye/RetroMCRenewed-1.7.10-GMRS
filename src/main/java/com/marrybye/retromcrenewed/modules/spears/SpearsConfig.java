package com.marrybye.retromcrenewed.modules.spears;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class SpearsConfig {

    public static final OptionFile FILE = new OptionFile("spears", SpearsConfig.class);

    @Option(comment = "Some zombies, zombie pigmen and piglins carry spears and charge with them.")
    public static boolean mobsWithSpears = true;

    @Option(category = "ids", comment = "Id of the enchantment Lunge. -1 takes a free one.", min = -1, max = 255)
    public static int lungeId = -1;

    private SpearsConfig() {}
}
