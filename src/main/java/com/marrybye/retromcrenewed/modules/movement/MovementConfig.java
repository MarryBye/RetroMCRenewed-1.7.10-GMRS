package com.marrybye.retromcrenewed.modules.movement;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of swimming, crawling and the other ways to move. */
public final class MovementConfig {

    public static final OptionFile FILE = new OptionFile("movement", MovementConfig.class).legacy("oceansandcaves");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.enableDebugLogging")
    public static boolean debugLogging = false;

    @Option(
        category = "movement",
        comment = "Collision mode used when the player pushes into blocks: STANDARD, APPROXIMATE or EXACT.",
        legacy = "general.playerBlockCollisions")
    public static PlayerBlockCollisions playerBlockCollisions = PlayerBlockCollisions.APPROXIMATE;

    @Option(category = "movement", comment = "Prevent sprinting from being triggered by double tapping forward.")
    public static boolean noDoubleTapSprinting = false;

    @Option(category = "movement", comment = "Allow sprinting to the left and right.")
    public static boolean sidewaysSprinting = false;

    @Option(category = "movement", comment = "Allow swimming to the left and right.")
    public static boolean sidewaysSwimming = false;

    @Option(category = "movement", comment = "Allow crawling to prevent suffocation.")
    public static boolean enableCrawling = true;

    @Option(category = "movement", comment = "Enable the crawl toggle keybind.")
    public static boolean enableToggleCrawling = true;

    @Option(category = "movement", comment = "Hold the crawl key to crawl instead of toggling crawling on each press.")
    public static boolean holdToCrawl = false;

    @Option(
        category = "movement",
        comment = "Use 1.13+ projectile behavior and let bubble columns affect ender pearls.")
    public static boolean newProjectileBehavior = false;

    @Option(category = "movement", comment = "Allow climbing vines and climbing by pressing jump.")
    public static boolean newClimbingBehavior = false;

    @Option(category = "movement", comment = "Apply slowness and mining fatigue while crawling.")
    public static boolean effectsWhileCrawling = true;

    @Option(
        category = "movement",
        comment = "Replenish air slowly when out of water instead of immediately.",
        legacy = "miscellaneous.slowAirReplenish")
    public static boolean slowAirReplenish = true;

    @Option(
        category = "movement",
        comment = "Animate eating in third-person view.",
        legacy = "miscellaneous.eatingAnimation")
    public static boolean eatingAnimation = true;

    @Option(category = "integration", comment = "Enable Morph compatibility.")
    public static boolean morphIntegration = true;

    @Option(category = "integration", comment = "Enable Hats compatibility.")
    public static boolean hatsIntegration = true;

    @Option(
        category = "ids",
        comment = "DataWatcher id used for the player pose.",
        min = 0,
        max = 31,
        legacy = "miscellaneous.poseId")
    public static int poseId = 30;

    @Option(
        category = "ids",
        comment = "DataWatcher id used for crawling state.",
        min = 0,
        max = 31,
        legacy = "miscellaneous.crawlingId")
    public static int crawlingId = 31;

    @Option(category = "ids", comment = "Id of the enchantment Swift Sneak. -1 takes a free one.", min = -1, max = 255)
    public static int swiftSneakId = -1;

    private MovementConfig() {}

    public static void save() {
        FILE.save();
    }

    public enum PlayerBlockCollisions {
        STANDARD,
        APPROXIMATE,
        EXACT
    }
}
