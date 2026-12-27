package com.marrybye.retromcrenewed.core;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;

/**
 * Turns off features in ArchaicFix, BugTorch, CoreTweaks and FoamFix that duplicate or conflict with RetroMC Renewed so
 * our own modern implementations always take priority without modifying user config files on disk.
 */
final class CompatOverrides {

    private static final String[] ARCHAICFIX = { "modernizeMenus", "modernizeSplash", "fixFenceConnections",
        "enableNewTextures" };

    private static final String[] BUGTORCH = { "fixFenceConnections", "enableFenceGatesConnectToWalls",
        "fixMinecartChestDrop", "minecartChestDropsSelf", "fixFloatingTrapdoors", "allowFloatingTrapdoors",
        "fixCactusPlacement", "fixSnowLayerPlacement", "reduceWaterLightOpacity", "replaceVillageGravelWithPath",
        "fixVillagePaths" };

    private static final String[] CORETWEAKS = { "transformFontRenderer", "forgeFastFontRenderer", "fixPotionOffset",
        "fixGuiInventory" };

    private static final String[] FOAMFIX = { "mc18SkinSupport" };

    private static boolean isReported;

    private CompatOverrides() {}

    /** Runs in RetroCore constructor and again in getMixins after other coremods load their configs. */
    static void apply() {
        List<String> changed = new ArrayList<>();
        disable("ArchaicFix", "org.embeddedt.archaicfix.ArchaicFixConfig", ARCHAICFIX, changed);
        disable("BugTorch", "jss.bugtorch.config.BugTorchConfig", BUGTORCH, changed);
        disable("CoreTweaks", "makamys.coretweaks.Config", CORETWEAKS, changed);
        disable("FoamFix", "pl.asie.foamfix.common.FoamFixShared", FOAMFIX, changed);
        if (isReported || changed.isEmpty()) return;
        isReported = true;
        LogManager.getLogger("RetroMC Renewed")
            .info("Turned off conflicting options in compat mods: {}", String.join(", ", changed));
    }

    private static void disable(String modName, String className, String[] options, List<String> changed) {
        if (Launch.classLoader.findResource(className.replace('.', '/') + ".class") == null) return;
        Class<?> type;
        try {
            type = Class.forName(className, true, Launch.classLoader);
        } catch (ClassNotFoundException | LinkageError e) {
            return;
        }
        disable(modName, type, options, changed);
    }

    static void disable(String modName, Class<?> type, String[] options, List<String> changed) {
        List<String> local = new ArrayList<>();
        HodgepodgeOverride.turnOff(type, options, local);
        for (String option : local) {
            changed.add(modName + "." + option);
        }
    }
}
