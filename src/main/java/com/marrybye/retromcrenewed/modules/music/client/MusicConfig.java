package com.marrybye.retromcrenewed.modules.music.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class MusicConfig {

    public static final OptionFile FILE = new OptionFile("music", MusicConfig.class);

    /** The longest pause between two songs. */
    public enum Frequency {

        DEFAULT(20),
        FREQUENT(10),
        CONSTANT(0);

        final int ticks;

        Frequency(int minutes) {
            this.ticks = minutes * 1200;
        }
    }

    @Option(comment = "The music of 26.4, which depends on the biome, together with that of 1.7.10.")
    public static boolean modernMusic = true;

    @Option(comment = "How long the pauses between songs are: up to 20 minutes, up to 10 or none.")
    public static Frequency frequency = Frequency.DEFAULT;

    @Option(
        comment = "Music becomes dull and quieter while you are under water, except for the songs that belong there.")
    public static boolean muffleUnderWater = true;

    private MusicConfig() {}
}
