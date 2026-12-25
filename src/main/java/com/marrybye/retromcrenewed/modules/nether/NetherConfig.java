package com.marrybye.retromcrenewed.modules.nether;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class NetherConfig {

    public static final OptionFile FILE = new OptionFile("nether", NetherConfig.class);

    @Option(comment = "Gold ore in new chunks of the Nether.")
    public static boolean generateGold = true;

    @Option(comment = "Ancient debris, the ore of netherite, in new chunks of the Nether.")
    public static boolean generateAncientDebris = true;

    @Option(comment = "Netherrack, soul sand, quartz ore and nether bricks sound as in 26.4. Needs a restart.")
    public static boolean modernSounds = true;

    @Option(
        comment = "The biomes of 1.16 in new chunks of the Nether: crimson and warped forest, soul sand valley, basalt deltas. Worlds have to be loaded again after a change.")
    public static boolean modernBiomes = true;

    @Option(
        comment = "Bastion remnants in new chunks of the Nether. Fortresses then stand on the same grid with them, as in 26.4.")
    public static boolean generateBastions = true;

    @Option(comment = "Ruined portals in new chunks of the overworld and the Nether.")
    public static boolean generateRuinedPortals = true;

    @Option(comment = "Nether fossils in new chunks of the soul sand valley.")
    public static boolean generateFossils = true;

    @Option(
        comment = "Players who go back through a portal come out of the one they went into. Portals look for others in the Nether as far as in 26.4.")
    public static boolean linkPortals = true;

    @Option(category = "ids", comment = "Id of the enchantment Soul Speed. -1 takes a free one.", min = -1, max = 255)
    public static int soulSpeedId = -1;

    @Option(category = "ids", comment = "Biome id of the Soul Sand Valley. -1 takes a free one.", min = -1, max = 254)
    public static int soulSandValleyId = -1;

    @Option(category = "ids", comment = "Biome id of the Crimson Forest. -1 takes a free one.", min = -1, max = 254)
    public static int crimsonForestId = -1;

    @Option(category = "ids", comment = "Biome id of the Warped Forest. -1 takes a free one.", min = -1, max = 254)
    public static int warpedForestId = -1;

    @Option(category = "ids", comment = "Biome id of the Basalt Deltas. -1 takes a free one.", min = -1, max = 254)
    public static int basaltDeltasId = -1;

    private NetherConfig() {}
}
