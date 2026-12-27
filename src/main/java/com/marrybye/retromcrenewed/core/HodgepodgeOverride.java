package com.marrybye.retromcrenewed.core;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;

/**
 * Hodgepodge changes some of the same things as this mod: the chat, text fields, lists, the inventory. Two versions of
 * one thing break each other, so those of Hodgepodge are turned off, whatever its config says. The config itself stays.
 */
final class HodgepodgeOverride {

    private static final String CONFIG = "com.mitchej123.hodgepodge.config.";

    private static final String[] TWEAKS = { "fixScrollingLists", "texturedScrollbar", "enableTextFieldCtrlShortcuts",
        // The commands module asks the server first; others would disconnect the player.
        "longerSentMessages", "compactChat", "transparentChat",
        // Effects and the crafting grid of the inventory belong to "hud", "offhand" and "textures".
        "fixPotionEffectRender", "fixPotionRenderOffset", "moveInventoryCraftingGrid", "showInventoryEffectIcons",
        // Music, main menu and water opacity belong to "music", "menu" and "ocean".
        "configurableMusicDelay", "disableRealmsButton", "useLighterWater",
        // Signs have a format of their own.
        "signInputIgnoresFormatCodes" };

    private static final String[] FIXES = {
        // It also makes a colour of "&c" in commands, and the keys of the text field jump over it.
        "fixChatWrappedColors", "fixTextFieldSelectionReplaceLength", "fixFenceConnections",
        // The player is at another place in the creative inventory.
        "clipPlayerRenderInGuis" };

    private static final String[] SPEEDUPS = {
        // Deferring spawn chunk generation and returning empty air for missing chunks during entity ticks causes
        // players to fall into the void on world join and rejoin (especially with TCRW and modded worldgen).
        "preventEntityChunkLoading", "throttleChunkGeneration" };

    private static boolean isReported;

    private HodgepodgeOverride() {}

    /** Has to come after Hodgepodge has read its config and before it chooses its mixins. */
    static void apply() {
        if (Launch.classLoader.findResource(CONFIG.replace('.', '/') + "TweaksConfig.class") == null) return;
        List<String> changed = new ArrayList<>();
        turnOff("TweaksConfig", TWEAKS, changed);
        turnOff("FixesConfig", FIXES, changed);
        turnOff("SpeedupsConfig", SPEEDUPS, changed);
        if (isReported || changed.isEmpty()) return;
        isReported = true;
        LogManager.getLogger("RetroMC Renewed")
            .info("Turned off in Hodgepodge, because this mod does it: {}", String.join(", ", changed));
    }

    private static void turnOff(String config, String[] options, List<String> changed) {
        Class<?> type;
        try {
            type = Class.forName(CONFIG + config, true, Launch.classLoader);
        } catch (ClassNotFoundException | LinkageError e) {
            return;
        }
        turnOff(type, options, changed);
    }

    static void turnOff(Class<?> type, String[] options, List<String> changed) {
        for (String option : options) {
            try {
                if (!type.getField(option)
                    .getBoolean(null)) continue;
                type.getField(option)
                    .setBoolean(null, false);
                changed.add(option);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // Not every version has every option.
            }
        }
    }
}
