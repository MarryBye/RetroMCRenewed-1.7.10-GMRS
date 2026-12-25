package com.marrybye.retromcrenewed.modules.nether;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class NetherConfig {

    public static final OptionFile FILE = new OptionFile("nether", NetherConfig.class);

    @Option(comment = "Gold ore in new chunks of the Nether.")
    public static boolean generateGold = true;

    @Option(comment = "Ancient debris, the ore of netherite, in new chunks of the Nether.")
    public static boolean generateAncientDebris = true;

    private NetherConfig() {}
}
