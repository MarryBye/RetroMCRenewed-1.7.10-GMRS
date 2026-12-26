package com.marrybye.retromcrenewed.modules.ocean.world;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.OceanModule;
import com.marrybye.retromcrenewed.modules.waterlogging.ModWaters;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BiomeWaterFogColors {

    public static final int DEFAULT_WATER_FOG_COLOR = 329011;
    public static final int DEFAULT_WATER_COLOR = 4159204;
    /** Old water_still colour divided by the grey channel value of the new texture. */
    public static final int LEGACY_WATER_COLOR = 0x3B77FF;

    private static final int UNTINTED = 16777215;
    /** Colours keyed by the lower-case biome name with underscores; 1.7.10 biomes have no registry name. */
    private static final Map<String, Integer> WATER_BY_NAME = new ConcurrentHashMap<>();
    private static final Map<String, Integer> FOG_BY_NAME = new ConcurrentHashMap<>();
    /** Resolved per biome, because chunk meshing asks for 25 biomes per water block. Empty means "no entry". */
    private static final Map<BiomeGenBase, Optional<Integer>> WATER_CACHE = new ConcurrentHashMap<>();
    private static final Map<BiomeGenBase, Optional<Integer>> FOG_CACHE = new ConcurrentHashMap<>();
    // spotless:off
    private static final String[] DEFAULT_COLORS = {
        "minecraft:ocean,0x3F76E4,0x050533",
        "minecraft:deep_ocean,0x3F76E4,0x050533",
        "minecraft:warm_ocean,0x43D5EE,0x041F33",
        "minecraft:deep_warm_ocean,0x43D5EE,0x041F33",
        "minecraft:lukewarm_ocean,0x45ADF2,0x041633",
        "minecraft:deep_lukewarm_ocean,0x45ADF2,0x041633",
        "minecraft:cold_ocean,0x3D57D6,0x050533",
        "minecraft:deep_cold_ocean,0x3D57D6,0x050533",
        "minecraft:frozen_ocean,0x3938C9,0x050533",
        "minecraft:frozenocean,0x3938C9,0x050533",
        "minecraft:deep_frozen_ocean,0x3938C9,0x050533",
        "minecraft:swampland_m,6388580,2302743",
        "minecraft:swampland,6388580,2302743",
        "minecraft:river,0x3F76E4,0x050533",
        "minecraft:frozen_river,3750089,",
        "minecraft:frozenriver,3750089,",
        "minecraft:cold_beach,4020182,",
        "minecraft:cold_taiga,4020182,",
        "minecraft:cold_taiga_hills,4020182,",
        "minecraft:cold_taiga_m,4020182,",
        "minecraft:cherry_grove,0x5DB7EF,0x5DB7EF",
        "minecraft:mangrove_swamp,0x3A7A6A,0x4D7A60",
        "minecraft:dappled_forest,0x375154,0x375154",
        "minecraft:pale_garden,0x76889D,0x556980",
        "biomesoplenty:bayou,0x62AF84,0x0C211C",
        "biomesoplenty:dead_swamp,0x354762,0x040511",
        "biomesoplenty:mangrove,0x448FBD,0x061326",
        "biomesoplenty:mystic_grove,0x9C3FE4,0x2E0533",
        "biomesoplenty:ominous_woods,0x312346,0x0A030C",
        "biomesoplenty:tropical_rainforest,0x1FA14A,0x02271A",
        "biomesoplenty:quagmire,0x433721,0x0C0C03",
        "biomesoplenty:wetland,0x272179,0x0C031B",
        "thebetweenlands:swamplands,1589792,1589792",
        "thebetweenlands:swamplands_clearing,1589792,1589792",
        "thebetweenlands:coarse_islands,1784132,1784132",
        "thebetweenlands:deep_waters,1784132,1784132",
        "thebetweenlands:marsh_0,4742680,4742680",
        "thebetweenlands:marsh_1,4742680,4742680",
        "thebetweenlands:patchy_islands,1589792,1589792",
        "thebetweenlands:raised_isles,1784132,1784132",
        "thebetweenlands:sludge_plains,3813131,3813131",
        "thebetweenlands:sludge_plains_clearing,3813131,3813131",
        "thaumcraft:magical_forest,3035999,",
        "thaumcraft:eerie,3035999,"
    };
    //spotless:on
    /** Biomes that 26.4 does not have, by a word of their name, take the water of a similar one: colour and fog. */
    private static final String[][] RELATED = { { "cherry", "0x5DB7EF", "0x5DB7EF" },
        { "mangrove", "0x3A7A6A", "0x4D7A60" }, { "meadow", "0x0E4ECF", "0x050533" },
        { "coral", "0x43D5EE", "0x041F33" }, { "tropics", "0x43D5EE", "0x041F33" }, { "maple", "0x375154", "0x375154" },
        { "seasonal", "0x375154", "0x375154" }, { "autumn", "0x375154", "0x375154" },
        { "dappled", "0x375154", "0x375154" } };
    private static final int FROZEN = 0x3938C9;
    private static final int COLD = 0x3D57D6;
    private static final int LUKEWARM = 0x45ADF2;
    private static final int LUKEWARM_FOG = 0x041633;
    private static final int SWAMP = 0x617B64;
    private static final int SWAMP_FOG = 0x232317;
    private static final int PALE = 0x76889D;
    private static final int PALE_FOG = 0x556980;
    /** Biomes of the game itself: up to the mesas, and the same again for the mutated ones. */
    private static final int VANILLA_BIOMES = 40;
    private static final int MUTATED = 128;
    /** How dark the water of tinted biomes is from inside, about as in the swamps of 26.4. */
    private static final int FOG_SHARE = 4;

    private static int multiply(int color, int other) {
        int red = (color >> 16 & 255) * (other >> 16 & 255) / 255;
        int green = (color >> 8 & 255) * (other >> 8 & 255) / 255;
        int blue = (color & 255) * (other & 255) / 255;
        return red << 16 | green << 8 | blue;
    }

    /** Water and fog for a biome of a mod that says nothing about its water. */
    private static int[] findRelated(BiomeGenBase biome) {
        int[] normal = { DEFAULT_WATER_COLOR, DEFAULT_WATER_FOG_COLOR };
        if (!OceanConfig.relatedWaterColors || biome.biomeName == null || biome.biomeID % MUTATED < VANILLA_BIOMES)
            return normal;
        String name = biome.biomeName.toLowerCase(Locale.ROOT);
        for (String[] related : RELATED) {
            if (name.contains(related[0])) return new int[] { Integer.decode(related[1]), Integer.decode(related[2]) };
        }
        boolean isOpen = is(biome, BiomeDictionary.Type.OCEAN) || is(biome, BiomeDictionary.Type.RIVER);
        if (is(biome, BiomeDictionary.Type.NETHER) || is(biome, BiomeDictionary.Type.END)) return normal;
        if (is(biome, BiomeDictionary.Type.SNOWY)) return new int[] { isOpen ? FROZEN : COLD, DEFAULT_WATER_FOG_COLOR };
        // Some mods call every wet meadow a swamp.
        if (is(biome, BiomeDictionary.Type.SWAMP) && !is(biome, BiomeDictionary.Type.PLAINS))
            return new int[] { SWAMP, SWAMP_FOG };
        if (is(biome, BiomeDictionary.Type.DEAD) && is(biome, BiomeDictionary.Type.FOREST))
            return new int[] { PALE, PALE_FOG };
        if (is(biome, BiomeDictionary.Type.HOT) && (isOpen || is(biome, BiomeDictionary.Type.BEACH)))
            return new int[] { LUKEWARM, LUKEWARM_FOG };
        return normal;
    }

    private static boolean is(BiomeGenBase biome, BiomeDictionary.Type type) {
        // Asking about a biome that no mod has described adds it to the dictionary, and chunks are built in threads.
        synchronized (BiomeDictionary.class) {
            return BiomeDictionary.isBiomeOfType(biome, type);
        }
    }

    private static void processStringColor(String colorEntry) {
        String[] fields = colorEntry.split(",", -1);
        if (fields.length != 3) {
            OceanModule.LOG
                .error("Ignoring biome colour \"{}\": expected \"name,water colour,water fog colour\"", colorEntry);
            return;
        }
        String name = new ResourceLocation(fields[0].trim()).getResourcePath();
        WATER_BY_NAME.put(name, parseColor(fields[1], DEFAULT_WATER_COLOR));
        FOG_BY_NAME.put(name, parseColor(fields[2], DEFAULT_WATER_FOG_COLOR));
    }

    private static int parseColor(String value, int fallback) {
        try {
            return value.trim()
                .isEmpty() ? fallback : Integer.decode(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void recomputeColors() {
        WATER_BY_NAME.clear();
        FOG_BY_NAME.clear();
        for (String colorEntry : DEFAULT_COLORS) {
            processStringColor(colorEntry);
        }
        for (String colorEntry : OceanConfig.customBiomeWaterColors) {
            if (colorEntry != null) processStringColor(colorEntry);
        }
        WATER_CACHE.clear();
        FOG_CACHE.clear();
        ModWaters.load(OceanConfig.modWaters);
    }

    private static Optional<Integer> lookup(Map<BiomeGenBase, Optional<Integer>> cache, Map<String, Integer> byName,
        BiomeGenBase biome) {
        Optional<Integer> color = cache.get(biome);
        if (color == null) {
            String name = biome.biomeName == null ? "ocean"
                : biome.biomeName.toLowerCase(Locale.ROOT)
                    .replace(' ', '_');
            color = Optional.ofNullable(byName.get(name));
            cache.put(biome, color);
        }
        return color;
    }

    /**
     * Averages the water colour over a 5x5 biome neighbourhood instead of the vanilla 3x3 one. Only used by the modern
     * water palette.
     */
    @SideOnly(Side.CLIENT)
    public static int getBlendedWaterColor(IBlockAccess access, int x, int y, int z) {
        if (access == null) return DEFAULT_WATER_COLOR;
        long red = 0L;
        long green = 0L;
        long blue = 0L;
        int count = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BiomeGenBase biome = access.getBiomeGenForCoords(x + dx, z + dz);
                if (biome == null) continue;
                int color = biome.getWaterColorMultiplier();
                red += (color >> 16) & 255;
                green += (color >> 8) & 255;
                blue += color & 255;
                count++;
            }
        }
        if (count == 0) return DEFAULT_WATER_COLOR;
        int r = (int) (red / count) & 255;
        int g = (int) (green / count) & 255;
        int b = (int) (blue / count) & 255;
        return (r << 16) | (g << 8) | b;
    }

    /** Water without a place in the world: tanks, items and other mods' fluid displays. */
    public static int getItemWaterColor() {
        return OceanConfig.newWaterColors ? DEFAULT_WATER_COLOR : LEGACY_WATER_COLOR;
    }

    public static int getWaterFogColorForBiome(BiomeGenBase biome) {
        Optional<Integer> color = lookup(FOG_CACHE, FOG_BY_NAME, biome);
        if (color.isPresent()) return color.get();
        int fog;
        if (biome.waterColorMultiplier == UNTINTED) fog = findRelated(biome)[1];
        else {
            int water = multiply(biome.waterColorMultiplier, LEGACY_WATER_COLOR);
            fog = (water >> 16 & 255) / FOG_SHARE << 16 | (water >> 8 & 255) / FOG_SHARE << 8
                | (water & 255) / FOG_SHARE;
        }
        FOG_CACHE.put(biome, Optional.of(fog));
        return fog;
    }

    /** Biomes without an entry keep the tint their own mod gave them, as 1.7.10 mixed it with its blue texture. */
    public static int getWaterColorForBiome(BiomeGenBase biome, int oldColor) {
        Optional<Integer> color = lookup(WATER_CACHE, WATER_BY_NAME, biome);
        if (color.isPresent()) return color.get();
        if (oldColor != UNTINTED) return multiply(oldColor, LEGACY_WATER_COLOR);
        int related = findRelated(biome)[0];
        WATER_CACHE.put(biome, Optional.of(related));
        return related;
    }
}
