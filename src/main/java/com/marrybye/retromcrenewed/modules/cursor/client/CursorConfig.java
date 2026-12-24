package com.marrybye.retromcrenewed.modules.cursor.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class CursorConfig {

    public static final OptionFile FILE = new OptionFile("cursor", CursorConfig.class);

    @Option(comment = "Allows the mouse cursor to change shape when over certain UI elements.")
    public static boolean allowCursorChanges = true;

    private CursorConfig() {}
}
