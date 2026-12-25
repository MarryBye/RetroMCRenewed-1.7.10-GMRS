package com.marrybye.retromcrenewed.modules.signs;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class SignsConfig {

    public static final OptionFile FILE = new OptionFile("signs", SignsConfig.class);

    @Option(comment = "Signs can be edited with a right click on either side, dyed and waxed.")
    public static boolean editing = true;

    @Option(comment = "Players can give the letters on signs styles and colours. The server decides.")
    public static boolean styles = true;

    private SignsConfig() {}
}
