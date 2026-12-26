package com.marrybye.retromcrenewed.modules.trees;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class TreesConfig {

    public static final OptionFile FILE = new OptionFile("trees", TreesConfig.class);

    @Option(
        comment = "Trunks get thinner with every blow, and after enough of them the whole tree breaks. Sneaking breaks single logs.")
    public static boolean chopTrees = true;

    @Option(comment = "A tree falls over before it breaks, instead of breaking at once.")
    public static boolean fallingTrees = false;

    @Option(comment = "Only axes chop trees; with anything else the logs break one by one.")
    public static boolean onlyAxes = false;

    @Option(comment = "Percent of the logs of a tree that a felled one gives.", min = 1, max = 100)
    public static int logShare = 100;

    @Option(
        comment = "How fast the number of blows grows with the size of a tree: 4 for a small oak and 24 for a large jungle tree with 10.",
        min = 1,
        max = 100)
    public static int chopGrowth = 10;

    @Option(comment = "Logs of the largest tree that can be felled.", min = 16, max = 4096)
    public static int maxLogs = 1024;

    private TreesConfig() {}
}
