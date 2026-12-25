package com.marrybye.retromcrenewed.modules.materials;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class MaterialsConfig {

    public static final OptionFile FILE = new OptionFile("materials", MaterialsConfig.class);

    @Option(comment = "Using armour swaps it with the piece that is worn.")
    public static boolean swapArmor = true;

    private MaterialsConfig() {}
}
