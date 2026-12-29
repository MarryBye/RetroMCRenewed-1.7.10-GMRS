package com.marrybye.retromcrenewed.modules.hud.client;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class HudConfig {

    public static final OptionFile FILE = new OptionFile("hud", HudConfig.class);

    @Option(
        comment = "Distance of the hotbar, the bars above it and the experience from the lower edge of the screen.",
        min = 0,
        max = 40)
    public static int hotbarOffset = 4;

    @Option(
        comment = "Where the icons of the active effects are: LEFT or RIGHT (as in 26.4) in the upper corner, or OFF.")
    public static EffectIcons effectIcons = EffectIcons.LEFT;

    @Option(comment = "Show the time that is left below the icons of the active effects.")
    public static boolean effectDuration = true;

    @Option(
        comment = "Effects are small tiles to the left of the inventory that open under the mouse, and the inventory stays in the middle.")
    public static boolean compactInventoryEffects = true;

    @Option(comment = "Screenshots are copied to the clipboard as well.")
    public static boolean copyScreenshots = true;

    @Option(
        comment = "Food stays visible in boats, minecarts and on animals. The hearts of the animal are above it. The game hides it.")
    public static boolean foodWhileRiding = true;

    @Option(
        comment = "Shows above the hotbar what a click with the use key does with the block or entity in front of you.")
    public static boolean useHints = true;

    public enum EffectIcons {
        LEFT,
        RIGHT,
        OFF
    }

    private HudConfig() {}
}
