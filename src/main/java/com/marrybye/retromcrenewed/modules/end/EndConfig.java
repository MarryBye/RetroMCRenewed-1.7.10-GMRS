package com.marrybye.retromcrenewed.modules.end;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class EndConfig {

    public static final OptionFile FILE = new OptionFile("end", EndConfig.class);

    @Option(comment = "The outer islands of the End with their chorus plants in new chunks.")
    public static boolean generateOuterIslands = true;

    @Option(comment = "End cities and their ships in new chunks of the outer islands.")
    public static boolean generateCities = true;

    @Option(
        comment = "Firework rockets explode when they hit something, their stars hurt, dispensers shoot them straight on, and a recipe makes three.")
    public static boolean modernFireworks = true;

    @Option(comment = "The dragon fight of 26.4: phases, pillars, gateways and crystals that bring the dragon back.")
    public static boolean modernDragonFight = true;

    @Option(comment = "Ender pearls sometimes leave an endermite behind, as in 26.4.")
    public static boolean endermites = true;

    @Option(comment = "Violet flashes in the sky of the End light it up for a moment, as in 26.4.")
    public static boolean endFlashes = true;

    @Option(category = "ids", comment = "Biome id of the End Highlands. -1 takes a free one.", min = -1, max = 254)
    public static int endHighlandsId = -1;

    @Option(category = "ids", comment = "Biome id of the End Midlands. -1 takes a free one.", min = -1, max = 254)
    public static int endMidlandsId = -1;

    @Option(category = "ids", comment = "Biome id of the Small End Islands. -1 takes a free one.", min = -1, max = 254)
    public static int smallEndIslandsId = -1;

    @Option(category = "ids", comment = "Biome id of the End Barrens. -1 takes a free one.", min = -1, max = 254)
    public static int endBarrensId = -1;

    private EndConfig() {}
}
