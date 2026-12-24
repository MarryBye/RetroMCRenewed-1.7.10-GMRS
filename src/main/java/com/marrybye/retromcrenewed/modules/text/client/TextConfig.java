package com.marrybye.retromcrenewed.modules.text.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class TextConfig {

    public static final OptionFile FILE = new OptionFile("text", TextConfig.class);

    @Option(
        comment = "Write all languages with the font of 26.4, also in books and screens of mods that ask for the small Unicode font of 1.7.10.")
    public static boolean modernFont = true;

    private TextConfig() {}
}
