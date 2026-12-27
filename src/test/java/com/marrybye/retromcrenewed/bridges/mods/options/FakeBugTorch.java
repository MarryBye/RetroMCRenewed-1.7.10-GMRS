package com.marrybye.retromcrenewed.bridges.mods.options;

/** Has options like the config class of BugTorch. */
public class FakeBugTorch {

    public static boolean enableFloatingTrapDoors;
    public static boolean fixBlockSounds;

    public static void load(boolean value) {
        enableFloatingTrapDoors = value;
        fixBlockSounds = value;
    }
}
