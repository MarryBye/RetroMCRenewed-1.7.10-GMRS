package com.marrybye.retromcrenewed.modules.potions;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class PotionsConfig {

    public static final OptionFile FILE = new OptionFile("potions", PotionsConfig.class);

    @Option(comment = "Id of the effect Glowing. Another free one is taken if a mod uses it.", min = 1, max = 127)
    public static int glowingId = 24;

    @Option(comment = "Id of the effect Levitation. Another free one is taken if a mod uses it.", min = 1, max = 127)
    public static int levitationId = 25;

    @Option(comment = "Id of the effect Slow Falling. Another free one is taken if a mod uses it.", min = 1, max = 127)
    public static int slowFallingId = 28;

    private PotionsConfig() {}
}
