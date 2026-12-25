package com.marrybye.retromcrenewed.modules.trims;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class TrimsConfig {

    public static final OptionFile FILE = new OptionFile("trims", TrimsConfig.class);

    @Option(
        comment = "Armour that cannot get a trim: modid:name, or modid:* for all armour of a mod. Armour with a 3D model of its own is recognised without this list.")
    public static String[] untrimmable = new String[0];

    @Option(
        comment = "Armour that can get a trim although its mod may give it a model of its own: modid:name or modid:*. The trim is only visible while the armour has the usual shape.")
    public static String[] trimmable = new String[0];

    private TrimsConfig() {}
}
