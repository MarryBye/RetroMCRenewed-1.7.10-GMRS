package com.marrybye.retromcrenewed.modules.nature;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class NatureConfig {

    public static final OptionFile FILE = new OptionFile("nature", NatureConfig.class);

    @Option(comment = "Leaves fall from trees.")
    public static boolean fallingLeaves = true;
    @Option(
        comment = "Leaf litter, wildflowers, bushes, dry grass and other plants of 26.4 in new chunks, and flowers on cacti.")
    public static boolean generatePlants = true;
    @Option(comment = "Cherry groves in new chunks. Worlds have to be loaded again after a change.")
    public static boolean generateCherryGroves = true;
    @Option(comment = "Dappled forests with poplars in new chunks. Worlds have to be loaded again after a change.")
    public static boolean generateDappledForests = true;
    @Option(
        comment = "Bamboo jungles in new chunks, and bamboo in other jungles. Worlds have to be loaded again after a change.")
    public static boolean generateBamboo = true;
    @Option(
        comment = "Jungles, mega taigas, mesas and cold taigas are about as common as the other biomes. Not in TCRW, which has its own places for them. Worlds have to be loaded again after a change.")
    public static boolean evenBiomes = true;
    @Option(comment = "Amethyst geodes in new chunks.")
    public static boolean generateGeodes = true;
    @Option(
        comment = "A right click harvests a grown plant and plants it again, also crops of other mods. Client and server need the same value.")
    public static boolean harvestByClick = true;
    @Option(category = "ids", comment = "Biome id of the Dappled Forest. -1 takes a free one.", min = -1, max = 254)
    public static int dappledForestId = -1;
    @Option(category = "ids", comment = "Biome id of the Cherry Grove. -1 takes a free one.", min = -1, max = 254)
    public static int cherryGroveId = -1;
    @Option(category = "ids", comment = "Biome id of the Bamboo Jungle. -1 takes a free one.", min = -1, max = 254)
    public static int bambooJungleId = -1;

    private NatureConfig() {}
}
