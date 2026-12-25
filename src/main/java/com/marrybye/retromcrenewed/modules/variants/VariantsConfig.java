package com.marrybye.retromcrenewed.modules.variants;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class VariantsConfig {

    public static final OptionFile FILE = new OptionFile("variants", VariantsConfig.class);

    @Option(
        comment = "Stones and woods get bricks, tiles, chiseled and other forms that Minecraft 26.4 does not have. They are made in the stonecutter and the sawmill. Has to be the same on the server and its clients.")
    public static boolean patterns = true;

    @Option(
        category = "other_mods",
        comment = "Stones of other mods get stairs, slabs, walls and patterns in the stonecutter. Has to be the same on the server and its clients.")
    public static boolean stones = true;

    @Option(
        category = "other_mods",
        comment = "Planks of other mods get doors, fences, signs and all other parts in the sawmill. Has to be the same on the server and its clients.")
    public static boolean woods = true;

    @Option(category = "other_mods", comment = "Also show these blocks in the creative search and in lists of items.")
    public static boolean listed = false;

    @Option(
        category = "other_mods",
        comment = "Stones and planks that were not recognised, as modid:block or modid:block/metadata.")
    public static String[] added = new String[0];

    @Option(
        category = "other_mods",
        comment = "Blocks that get no variants, as modid:block, modid:block/metadata or modid:* for a whole mod.")
    public static String[] ignored = new String[0];

    private VariantsConfig() {}
}
