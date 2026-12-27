package com.marrybye.retromcrenewed.modules.mobs;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of the mobs and animals that change with their climate. */
public final class MobsConfig {

    public static final OptionFile FILE = new OptionFile("mobs", MobsConfig.class).legacy("oceansandcaves");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.enableDebugLogging")
    public static boolean debugLogging = false;

    @Option(
        comment = "Cows, pigs, chickens, sheep, wolves, squid, bats, turtles, frogs and tadpoles look different by climate and place.",
        legacy = "miscellaneous.climateAnimals")
    public static boolean climateAnimals = true;

    @Option(
        comment = "Zombies, skeletons, spiders, creepers, endermen and slimes of deserts, swamps, snow, jungles, mesas and the special caves.",
        legacy = "caves.spawnBiomeMobs")
    public static boolean spawnBiomeMobs = true;

    @Option(
        comment = "Vanilla zombies, spiders, creepers and endermen spawn with three extra skin variations. Biome monsters keep their own looks.")
    public static boolean vanillaMobVariants = true;

    @Option(comment = "Iron golems get cracks when they are hurt, and iron ingots repair them.")
    public static boolean golemCracks = true;

    @Option(
        comment = "Cows, sheep, horses, bats, the animals of cold places and all children have the models of 26.4. Animals whose texture is replaced by a resource pack keep their old model.")
    public static boolean modernModels = true;

    private MobsConfig() {}

    public static void save() {
        FILE.save();
    }
}
