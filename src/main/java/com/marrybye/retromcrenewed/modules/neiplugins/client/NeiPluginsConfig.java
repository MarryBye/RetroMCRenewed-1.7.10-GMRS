package com.marrybye.retromcrenewed.modules.neiplugins.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class NeiPluginsConfig {

    public static final OptionFile FILE = new OptionFile("neiplugins", NeiPluginsConfig.class);

    @Option(
        comment = "Mods with recipes for Not Enough Items show them in EMI. Not Enough Items itself must not be installed.")
    public static boolean enabled = true;

    private NeiPluginsConfig() {}
}
