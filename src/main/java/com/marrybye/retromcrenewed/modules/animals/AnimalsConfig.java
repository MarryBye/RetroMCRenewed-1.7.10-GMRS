package com.marrybye.retromcrenewed.modules.animals;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class AnimalsConfig {

    public static final OptionFile FILE = new OptionFile("animals", AnimalsConfig.class);

    @Option(comment = "Rabbits appear in deserts, snow, taigas and flower forests.")
    public static boolean spawnRabbits = true;

    @Option(comment = "Bee nests on the trees of new chunks, and on trees that grow near flowers.")
    public static boolean generateBeeNests = true;

    @Option(comment = "Sheep drop mutton.")
    public static boolean dropMutton = true;

    private AnimalsConfig() {}
}
