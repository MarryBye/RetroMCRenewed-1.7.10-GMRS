package com.marrybye.retromcrenewed.bridges.mods.options;

/**
 * Hodgepodge changes some of the same things as this mod: the chat, text fields, lists, the inventory. Two versions of
 * one thing break each other, so those of Hodgepodge are turned off, whatever its config says. The config itself stays.
 */
final class HodgepodgeOptions {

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

    private HodgepodgeOptions() {}

    /** Has to come after Hodgepodge has read its config and before it chooses its mixins. */
    static void turnOff() {
        turnOff("TweaksConfig", TWEAKS);
        turnOff("FixesConfig", FIXES);
        turnOff("SpeedupsConfig", SPEEDUPS);
    }

    private static void turnOff(String config, String[] options) {
        ModOptions.turnOff("Hodgepodge", ModOptions.find(CONFIG + config), null, options);
    }
}
