package com.marrybye.retromcrenewed.modules.caves;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of the modern caves. */
public final class CavesConfig {

    public static final OptionFile FILE = new OptionFile("caves", CavesConfig.class).legacy("oceansandcaves");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.enableDebugLogging")
    public static boolean debugLogging = false;

    @Option(
        comment = "Dig the large caves, tunnels and entrances of modern versions.",
        legacy = "caves.generateNoiseCaves")
    public static boolean generateNoiseCaves = true;

    @Option(
        comment = "Lush caves with moss, azaleas, glow berries, dripleaves and spore blossoms.",
        legacy = "caves.generateLushCaves")
    public static boolean generateLushCaves = true;

    @Option(comment = "Dripstone caves with stalactites and stalagmites.", legacy = "caves.generateDripstoneCaves")
    public static boolean generateDripstoneCaves = true;

    @Option(comment = "Ice caves with icicles and ice crystals under cold biomes.", legacy = "caves.generateIceCaves")
    public static boolean generateIceCaves = true;

    @Option(
        comment = "Hot caves with scorched stone, magma and more lava under hot dry biomes.",
        legacy = "caves.generateHotCaves")
    public static boolean generateHotCaves = true;

    @Option(
        comment = "Sulfur caves with cinnabar, sulfur spikes, pools and geysers.",
        legacy = "caves.generateSulfurCaves")
    public static boolean generateSulfurCaves = true;

    @Option(
        comment = "Sulfur lakes above the sulfur caves and vents with geysers on the sea floor.",
        legacy = "caves.generateSulfurSprings")
    public static boolean generateSulfurSprings = true;

    @Option(comment = "Spawn axolotls in the water of lush caves.", legacy = "caves.spawnAxolotls")
    public static boolean spawnAxolotls = true;

    @Option(
        comment = "World types that already dig modern caves themselves. They only get the cave biomes.",
        legacy = "caves.worldTypesWithOwnCaves")
    public static String[] worldTypesWithOwnCaves = { "TCRW", "TCRW_LARGE" };

    private CavesConfig() {}

    public static void save() {
        FILE.save();
    }
}
