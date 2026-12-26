package com.marrybye.retromcrenewed.modules.pale;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class PaleConfig {

    public static final OptionFile FILE = new OptionFile("pale", PaleConfig.class);

    @Option(comment = "Pale gardens in new chunks. Worlds have to be loaded again after a change.")
    public static boolean generatePaleGardens = true;
    @Option(comment = "Creaking hearts call a creaking at night.")
    public static boolean spawnCreakings = true;
    @Option(comment = "The air of the pale garden is grey.")
    public static boolean paleFog = true;
    @Option(category = "ids", comment = "Biome id of the Pale Garden. -1 takes a free one.", min = -1, max = 254)
    public static int paleGardenId = -1;

    private PaleConfig() {}
}
