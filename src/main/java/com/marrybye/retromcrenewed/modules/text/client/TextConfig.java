package com.marrybye.retromcrenewed.modules.text.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class TextConfig {

    public static final OptionFile FILE = new OptionFile("text", TextConfig.class);

    @Option(
        comment = "Write all languages with the font of 26.4, also in books and screens of mods that ask for the small Unicode font of 1.7.10.")
    public static boolean modernFont = true;

    @Option(
        comment = "Select text in input fields with the mouse: by dragging, with a double click on a word or with Shift. Works in the screens of all mods. Books and signs get the screens of 26.4.")
    public static boolean textSelection = true;

    private TextConfig() {}
}
