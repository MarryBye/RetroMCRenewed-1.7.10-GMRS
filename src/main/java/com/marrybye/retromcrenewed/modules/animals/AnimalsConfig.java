package com.marrybye.retromcrenewed.modules.animals;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class AnimalsConfig {

    public static final OptionFile FILE = new OptionFile("animals", AnimalsConfig.class);

    @Option(comment = "Sheep, cows, pigs and chickens also live in ice plains, where Minecraft has only rabbits.")
    public static boolean farmAnimalsInSnow = true;
    @Option(comment = "Rabbits appear in deserts, snow, taigas and flower forests.")
    public static boolean spawnRabbits = true;

    @Option(comment = "Camels appear in deserts.")
    public static boolean spawnCamels = true;

    @Option(comment = "Armadillos appear in savannas and badlands.")
    public static boolean spawnArmadillos = true;

    @Option(comment = "Bee nests on the trees of new chunks, and on trees that grow near flowers.")
    public static boolean generateBeeNests = true;

    @Option(comment = "Sheep drop mutton.")
    public static boolean dropMutton = true;

    @Option(comment = "Animals follow every food that they eat, in either hand, and do not lose interest on the way.")
    public static boolean modernTemptation = true;

    @Option(comment = "Leashes are elastic and longer, tie mobs and boats to each other, and are cut with shears.")
    public static boolean modernLeashes = true;

    private AnimalsConfig() {}
}
