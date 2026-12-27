package com.marrybye.retromcrenewed.bridges.mods.options;

/**
 * Its buttons and textures of newer versions would be drawn over those of the module "textures". Without the loading
 * screen the player would look into the void until the land has arrived, for which "tweaks" keeps that screen.
 */
final class ArchaicFixOptions {

    static final String CONFIG = "org.embeddedt.archaicfix.config.ArchaicConfig";
    static final String[] OPTIONS = { "enableNewButtonAppearance", "modernizeTextures",
        "hideDownloadingTerrainScreen" };

    private ArchaicFixOptions() {}

    static void turnOff() {
        ModOptions.turnOff("ArchaicFix", ModOptions.find(CONFIG), null, OPTIONS);
    }
}
