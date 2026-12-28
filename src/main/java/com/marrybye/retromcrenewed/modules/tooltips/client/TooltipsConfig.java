package com.marrybye.retromcrenewed.modules.tooltips.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class TooltipsConfig {

    public static final OptionFile FILE = new OptionFile("tooltips", TooltipsConfig.class);

    @Option(
        comment = "Tooltips of the game and of all mods stay on the screen, break long lines and can be scrolled with the wheel if they are higher than the screen.")
    public static boolean modern = true;

    @Option(comment = "Small boxes beside the tooltip of an item tell what the keys do with it.")
    public static boolean hints = true;

    @Option(comment = "Shows what is worn or held instead of an item beside its tooltip while the key is held.")
    public static boolean compare = true;

    @Option(
        comment = "Size of all tooltips and of the boxes beside them in percent of the text of screens.",
        min = 40,
        max = 100)
    public static int size = 62;

    private TooltipsConfig() {}
}
