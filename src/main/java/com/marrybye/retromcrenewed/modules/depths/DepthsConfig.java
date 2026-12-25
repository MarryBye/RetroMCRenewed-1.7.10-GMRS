package com.marrybye.retromcrenewed.modules.depths;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class DepthsConfig {

    public static final OptionFile FILE = new OptionFile("depths", DepthsConfig.class);

    @Option(comment = "Deepslate instead of stone in the lowest part of new chunks.")
    public static boolean generateDeepslate = true;
    @Option(
        comment = "Up to this height all stone is deepslate; it ends within the next eight blocks. 26.4 has it below 0, as deep as the stone above it.",
        min = 0,
        max = 120)
    public static int deepslateHeight = 24;
    @Option(comment = "Granite, diorite and andesite in the stone and tuff in the deepslate of new chunks.")
    public static boolean generateStones = true;
    @Option(comment = "The rare large veins of copper in granite and of iron in tuff in new chunks.")
    public static boolean generateOreVeins = true;
    @Option(
        comment = "New mineshafts stand on trunks or hang from chains in caves, and those of mesas are near the surface and of dark oak.")
    public static boolean modernMineshafts = true;

    private DepthsConfig() {}
}
