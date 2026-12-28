package com.marrybye.retromcrenewed.modules.survey;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class SurveyConfig {

    public static final OptionFile FILE = new OptionFile("survey", SurveyConfig.class);

    @Option(
        comment = "The server counts the ores of generated chunks, so that players can look up the best heights for the ores of all mods.")
    public static boolean enabled = true;

    private SurveyConfig() {}
}
