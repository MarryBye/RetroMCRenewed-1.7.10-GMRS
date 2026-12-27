package com.marrybye.retromcrenewed.bridges.mods.options;

/** Its buttons and textures of newer versions would be drawn over those of the module "textures". */
final class ArchaicFixOptions {

    static final String CONFIG = "org.embeddedt.archaicfix.config.ArchaicConfig";
    static final String[] OPTIONS = { "enableNewButtonAppearance", "modernizeTextures" };

    private ArchaicFixOptions() {}

    static void turnOff() {
        ModOptions.turnOff("ArchaicFix", ModOptions.find(CONFIG), null, OPTIONS);
    }
}
