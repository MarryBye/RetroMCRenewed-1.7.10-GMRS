package com.marrybye.retromcrenewed.modules.ocean;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

/** Options of oceans, rivers and everything that lives in them. */
public final class OceanConfig {

    public static final OptionFile FILE = new OptionFile("ocean", OceanConfig.class).legacy("oceansandcaves");

    @Option(comment = "Write diagnostic messages to the log.", legacy = "general.enableDebugLogging")
    public static boolean debugLogging = false;

    @Option(category = "water", comment = "Make water reduce light by 1 per block instead of 3.", redraw = true)
    public static boolean brighterWater = true;

    @Option(category = "water", comment = "Use the 1.13+ water rendering and colors.", redraw = true)
    public static boolean newWaterColors = true;

    @Option(category = "water", comment = "Use the 1.13+ water fog.")
    public static boolean newWaterFog = true;

    @Option(
        category = "water",
        comment = "Per-biome water and fog colors as modname:biome,color,fogcolor entries.",
        legacy = "miscellaneous.customBiomeWaterColors",
        redraw = true)
    public static String[] customBiomeWaterColors = new String[0];

    @Option(
        category = "water",
        comment = "Biomes of mods without a water colour of their own take that of a similar biome of 26.4.",
        redraw = true)
    public static boolean relatedWaterColors = true;

    @Option(
        category = "water",
        comment = "Fluids of other mods that look and behave like the water of 26.4, as modname:block,color,fogcolor entries. Without colours they have those of the biome.",
        redraw = true)
    public static String[] modWaters = new String[0];

    @Option(
        category = "water",
        comment = "WorldProvider class names where the custom fog is disabled.",
        legacy = "miscellaneous.providerFogBlacklist")
    public static String[] providerFogBlacklist = new String[] {
        "thebetweenlands.common.world.WorldProviderBetweenlands" };

    @Option(
        category = "generation",
        comment = "Replace vanilla oceans and rivers with modern warm, lukewarm, cold, frozen and river variants.",
        legacy = "ocean.generateOceans")
    public static boolean generateOceans = true;

    @Option(
        category = "generation",
        comment = "Generate coral in warm and lukewarm oceans.",
        legacy = "ocean.generateCoral")
    public static boolean generateCoral = true;

    @Option(
        category = "generation",
        comment = "Generate kelp in cold, frozen and deep oceans.",
        legacy = "ocean.generateKelp")
    public static boolean generateKelp = true;

    @Option(
        category = "generation",
        comment = "Generate seagrass and sea pickles on ocean floors.",
        legacy = "ocean.generateSeagrass")
    public static boolean generateSeagrass = true;

    @Option(
        category = "generation",
        comment = "Generate ocean monuments in deep oceans.",
        legacy = "ocean.generateMonuments")
    public static boolean generateMonuments = true;

    @Option(
        category = "generation",
        comment = "Generate ocean ruins and shipwrecks.",
        legacy = "ocean.generateOceanRuins")
    public static boolean generateOceanRuins = true;

    @Option(
        category = "generation",
        comment = "Generate underwater magma clusters and downward bubble columns.",
        legacy = "ocean.generateUnderwaterMagma")
    public static boolean generateUnderwaterMagma = true;

    @Option(category = "mobs", comment = "Spawn fish in ocean biomes.", legacy = "ocean.spawnFish")
    public static boolean spawnFish = true;

    @Option(
        category = "mobs",
        comment = "Fish around a player before new schools stop spawning.",
        min = 0,
        max = 100,
        legacy = "ocean.maxFish")
    public static int maxFish = 20;

    @Option(category = "mobs", comment = "Spawn turtles on the sand of beaches.", legacy = "ocean.spawnTurtles")
    public static boolean spawnTurtles = true;

    @Option(
        category = "mobs",
        comment = "Modern squid rules: only in oceans and rivers, near the surface.",
        legacy = "ocean.modernSquidSpawning")
    public static boolean modernSquidSpawning = true;

    @Option(category = "mobs", comment = "Spawn drowned in ocean biomes.", legacy = "ocean.spawnDrowned")
    public static boolean spawnDrowned = true;

    @Option(category = "mobs", comment = "Spawn guardians near ocean monuments.", legacy = "ocean.spawnGuardians")
    public static boolean spawnGuardians = true;

    @Option(category = "gameplay", comment = "Enable bubble columns.", legacy = "miscellaneous.bubbleColumns")
    public static boolean bubbleColumns = true;

    @Option(
        category = "gameplay",
        comment = "Let dropped items float in water.",
        legacy = "miscellaneous.floatingItems")
    public static boolean floatingItems = true;

    @Option(
        category = "gameplay",
        comment = "Fishing timings, particles, open water rule and loot chances of modern versions.",
        legacy = "ocean.modernFishing")
    public static boolean modernFishing = true;

    @Option(
        category = "gameplay",
        comment = "Show a player outside a map as a pointer on its edge.",
        legacy = "ocean.offMapPlayerPointer")
    public static boolean offMapPlayerPointer = true;

    @Option(category = "gameplay", comment = "Enable tridents and their thrown form.", legacy = "ocean.enableTrident")
    public static boolean enableTrident = true;

    @Option(
        category = "gameplay",
        comment = "Enable the conduit block and its prismarine frame.",
        legacy = "ocean.enableConduit")
    public static boolean enableConduit = true;

    @Option(
        category = "gameplay",
        comment = "Register this mod's magma block (requires a Minecraft restart).",
        legacy = "ocean.enableMagmaBlock")
    public static boolean enableMagmaBlock = true;

    @Option(
        category = "gameplay",
        comment = "Enable Applied Energistics 2 compatibility.",
        legacy = "integration.ae2Integration")
    public static boolean ae2Integration = true;

    @Option(
        category = "ids",
        comment = "DataWatcher id used for boat state.",
        min = 0,
        max = 31,
        legacy = "miscellaneous.boatId")
    public static int boatId = 29;

    @Option(category = "ids", comment = "Biome id for Warm Ocean (-1 allocates automatically).", min = -1, max = 254)
    public static int warmOceanId = -1;

    @Option(
        category = "ids",
        comment = "Biome id for Lukewarm Ocean (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int lukewarmOceanId = -1;

    @Option(category = "ids", comment = "Biome id for Cold Ocean (-1 allocates automatically).", min = -1, max = 254)
    public static int coldOceanId = -1;

    @Option(category = "ids", comment = "Biome id for Frozen Ocean (-1 allocates automatically).", min = -1, max = 254)
    public static int frozenOceanId = -1;

    @Option(
        category = "ids",
        comment = "Biome id for Deep Warm Ocean (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int deepWarmOceanId = -1;

    @Option(
        category = "ids",
        comment = "Biome id for Deep Lukewarm Ocean (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int deepLukewarmOceanId = -1;

    @Option(
        category = "ids",
        comment = "Biome id for Deep Cold Ocean (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int deepColdOceanId = -1;

    @Option(
        category = "ids",
        comment = "Biome id for Deep Frozen Ocean (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int deepFrozenOceanId = -1;

    @Option(category = "ids", comment = "Biome id for Ocean (-1 allocates automatically).", min = -1, max = 254)
    public static int oceanId = -1;

    @Option(category = "ids", comment = "Biome id for Deep Ocean (-1 allocates automatically).", min = -1, max = 254)
    public static int deepOceanId = -1;

    @Option(category = "ids", comment = "Biome id for River (-1 allocates automatically).", min = -1, max = 254)
    public static int riverId = -1;

    @Option(category = "ids", comment = "Biome id for Frozen River (-1 allocates automatically).", min = -1, max = 254)
    public static int frozenRiverId = -1;

    @Option(category = "ids", comment = "Enchantment id for Loyalty (-1 allocates automatically).", min = -1, max = 254)
    public static int loyaltyId = -1;

    @Option(
        category = "ids",
        comment = "Enchantment id for Impaling (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int impalingId = -1;

    @Option(category = "ids", comment = "Enchantment id for Riptide (-1 allocates automatically).", min = -1, max = 254)
    public static int riptideId = -1;

    @Option(
        category = "ids",
        comment = "Enchantment id for Channeling (-1 allocates automatically).",
        min = -1,
        max = 254)
    public static int channelingId = -1;

    private OceanConfig() {}

    public static void save() {
        FILE.save();
    }
}
