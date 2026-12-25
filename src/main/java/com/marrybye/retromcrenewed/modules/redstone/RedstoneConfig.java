package com.marrybye.retromcrenewed.modules.redstone;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class RedstoneConfig {

    public static final OptionFile FILE = new OptionFile("redstone", RedstoneConfig.class);

    @Option(comment = "Pistons move the blocks that stick to slime and honey blocks.")
    public static boolean stickyBlocks = true;

    private RedstoneConfig() {}
}
