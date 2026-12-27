package com.marrybye.retromcrenewed.modules.terrain.biome;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.BiomeManager.BiomeType;

import com.marrybye.retromcrenewed.modules.terrain.TerrainModule;

/**
 * Weighted biome choices for every surface kind and climate. Biomes of other mods join the vanilla ones wherever their
 * registered climate and dictionary types fit.
 */
public final class BiomeTable {

    private static final int VANILLA_WEIGHT = 10;
    private static final int RARE_WEIGHT = 2;
    private static final int BANDS = TerrainKind.BANDS;
    private static final int CLIMATES = BANDS * BANDS * 2;

    private final BiomeGenBase[][] biomes = new BiomeGenBase[TerrainKind.values().length * CLIMATES][];
    private final BiomePlaces places;
    private final int[][] weights = new int[biomes.length][];

    private BiomeTable(BiomePlaces places, Collection<String> included, Collection<String> excluded) {
        this.places = places;
        List<List<BiomeEntry>> slots = new ArrayList<>();
        for (int i = 0; i < biomes.length; i++) {
            slots.add(new ArrayList<>());
        }
        Set<BiomeGenBase> vanilla = Collections.newSetFromMap(new IdentityHashMap<>());
        for (TerrainKind kind : TerrainKind.values()) {
            for (int climate = 0; climate < CLIMATES; climate++) {
                vanilla.add(vanillaFor(kind, climate));
            }
        }
        Set<BiomeGenBase> unwanted = Collections.newSetFromMap(new IdentityHashMap<>());
        for (BiomeGenBase biome : vanilla) {
            if (matches(biome, excluded) || isRemovedByOtherMod(biome)) {
                unwanted.add(biome);
            }
        }
        for (TerrainKind kind : TerrainKind.values()) {
            for (int climate = 0; climate < CLIMATES; climate++) {
                BiomeGenBase biome = vanillaFor(kind, climate);
                if (!unwanted.contains(biome)) {
                    slots.get(index(kind, climate))
                        .add(new BiomeEntry(biome, VANILLA_WEIGHT));
                }
                BiomeGenBase rare = places.rare(kind, climate / 2 / BANDS, climate / 2 % BANDS, (climate & 1) != 0);
                if (rare != null && !unwanted.contains(biome) && !matches(rare, excluded)) {
                    slots.get(index(kind, climate))
                        .add(new BiomeEntry(rare, RARE_WEIGHT));
                }
                List<BiomeEntry> slot = slots.get(index(kind, climate));
                places.addNeighbours(
                    kind,
                    climate / 2 / BANDS,
                    climate / 2 % BANDS,
                    (neighbour, weight) -> {
                        if (!matches(neighbour, excluded)) slot.add(new BiomeEntry(neighbour, weight));
                    });
            }
        }
        for (Candidate candidate : findModded(included, excluded)) {
            candidate.addTo(slots);
        }
        replaceVanillaOceans(TerrainKind.OCEAN, slots);
        replaceVanillaOceans(TerrainKind.DEEP_OCEAN, slots);
        for (int i = 0; i < biomes.length; i++) {
            List<BiomeEntry> entries = slots.get(i);
            if (entries.isEmpty()) {
                TerrainKind kind = TerrainKind.values()[i / CLIMATES];
                entries.add(new BiomeEntry(substitute(kind, i % CLIMATES, slots), VANILLA_WEIGHT));
            }
            biomes[i] = new BiomeGenBase[entries.size()];
            weights[i] = new int[entries.size()];
            int total = 0;
            for (int j = 0; j < biomes[i].length; j++) {
                biomes[i][j] = entries.get(j).biome;
                total += entries.get(j).itemWeight;
                weights[i][j] = total;
            }
        }
    }

    /**
     * Vanilla has one ocean for all climates except the coldest. When mods add oceans for every climate, it would only
     * mix temperate water into the others.
     */
    private static void replaceVanillaOceans(TerrainKind kind, List<List<BiomeEntry>> slots) {
        List<List<BiomeEntry>> oceans = slots.subList(index(kind, 0), index(kind, 0) + CLIMATES);
        for (List<BiomeEntry> entries : oceans) {
            if (entries.stream()
                .allMatch(entry -> isFromGame(entry.biome))) {
                return;
            }
        }
        for (List<BiomeEntry> entries : oceans) {
            entries.removeIf(entry -> isFromGame(entry.biome));
        }
    }

    /** The biomes of {@link RegionBiomeLayer}. */
    public static BiomeTable ofRegions(Collection<String> included, Collection<String> excluded) {
        return new BiomeTable(new RegionPlaces(), included, excluded);
    }

    /** The biomes of {@link ClimateBiomeLayer}. */
    public static BiomeTable ofColumns(Collection<String> included, Collection<String> excluded) {
        return new BiomeTable(VanillaBiomes.PLACES, included, excluded);
    }

    /** @param choice random number from 0 to 1 that is the same for a whole region */
    public BiomeGenBase pick(TerrainKind kind, int t, int h, boolean variant, double choice) {
        int index = index(kind, climate(t, h, variant));
        int[] limits = weights[index];
        int last = limits.length - 1;
        double value = choice * limits[last];
        for (int i = 0; i < last; i++) {
            if (value < limits[i]) {
                return biomes[index][i];
            }
        }
        return biomes[index][last];
    }

    /** All biomes this table can produce. */
    public Set<BiomeGenBase> all() {
        Set<BiomeGenBase> result = Collections.newSetFromMap(new IdentityHashMap<>());
        for (BiomeGenBase[] slot : biomes) {
            Collections.addAll(result, slot);
        }
        return result;
    }

    private static int climate(int t, int h, boolean variant) {
        return (t * BANDS + h) * 2 + (variant ? 1 : 0);
    }

    private static int index(TerrainKind kind, int climate) {
        return kind.ordinal() * CLIMATES + climate;
    }

    private BiomeGenBase vanillaFor(TerrainKind kind, int climate) {
        return places.get(kind, climate / 2 / BANDS, climate / 2 % BANDS, (climate & 1) != 0);
    }

    /** The nearest filled climate of the same kind, or the vanilla biome when everything was excluded. */
    private BiomeGenBase substitute(TerrainKind kind, int climate, List<List<BiomeEntry>> slots) {
        BiomeGenBase best = null;
        int bestDistance = Integer.MAX_VALUE;
        TerrainKind[] kinds = { kind, TerrainKind.MIDDLE };
        for (int k = 0; k < kinds.length && best == null; k++) {
            if (k > 0 && (kind == TerrainKind.OCEAN || kind == TerrainKind.DEEP_OCEAN || kind == TerrainKind.RIVER)) {
                break;
            }
            for (int other = 0; other < CLIMATES; other++) {
                List<BiomeEntry> entries = slots.get(index(kinds[k], other));
                int dt = other / 2 / BANDS - climate / 2 / BANDS;
                int dh = other / 2 % BANDS - climate / 2 % BANDS;
                int distance = 2 * dt * dt + dh * dh;
                if (!entries.isEmpty() && distance < bestDistance) {
                    bestDistance = distance;
                    best = entries.get(0).biome;
                }
            }
        }
        return best != null ? best : vanillaFor(kind, climate);
    }

    /** Mods remove unwanted vanilla biomes from Forge's lists. Only these biomes are listed there by default. */
    private static boolean isRemovedByOtherMod(BiomeGenBase biome) {
        if (biome != BiomeGenBase.forest && biome != BiomeGenBase.roofedForest
            && biome != BiomeGenBase.extremeHills
            && biome != BiomeGenBase.plains
            && biome != BiomeGenBase.birchForest
            && biome != BiomeGenBase.swampland
            && biome != BiomeGenBase.taiga
            && biome != BiomeGenBase.icePlains
            && biome != BiomeGenBase.coldTaiga) {
            return false;
        }
        for (BiomeType type : BiomeType.values()) {
            for (BiomeEntry entry : listed(type)) {
                // A mod that replaces a vanilla biome leaves the old object in the list.
                if (entry.biome.biomeID == biome.biomeID) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<BiomeEntry> listed(BiomeType type) {
        try {
            List<BiomeEntry> list = BiomeManager.getBiomes(type);
            return list == null ? Collections.emptyList() : list;
        } catch (IndexOutOfBoundsException e) {
            // Forge has no list for climate types that mods add to the enum.
            return Collections.emptyList();
        }
    }

    private static boolean matches(BiomeGenBase biome, Collection<String> names) {
        for (String name : names) {
            if (name.equalsIgnoreCase(biome.biomeName) || name.equals(Integer.toString(biome.biomeID))) {
                return true;
            }
        }
        return false;
    }

    private static Collection<Candidate> findModded(Collection<String> included, Collection<String> excluded) {
        Map<BiomeGenBase, Candidate> found = new java.util.LinkedHashMap<>();
        for (BiomeType type : BiomeType.values()) {
            for (BiomeEntry entry : listed(type)) {
                if (isUsable(entry.biome, excluded) && entry.itemWeight > 0) {
                    Candidate candidate = found.computeIfAbsent(entry.biome, Candidate::new);
                    candidate.weight = Math.max(candidate.weight, entry.itemWeight);
                    candidate.addTemperatures(type);
                }
            }
        }
        // Mods with their own world types skip the lists, but still tell Forge where players and structures may appear.
        Set<BiomeGenBase> overworld = new HashSet<>(BiomeManager.oceanBiomes);
        overworld.addAll(BiomeManager.strongHoldBiomes);
        overworld.addAll(WorldChunkManager.allowedBiomes);
        for (Object biome : MapGenVillage.villageSpawnBiomes) {
            overworld.add((BiomeGenBase) biome);
        }
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome != null && isUsable(biome, excluded) && (overworld.contains(biome) || matches(biome, included))) {
                found.computeIfAbsent(biome, Candidate::new);
            }
        }
        return found.values();
    }

    private static boolean isUsable(BiomeGenBase biome, Collection<String> excluded) {
        return biome != null && !matches(biome, excluded)
            && !isFromGame(biome)
            && !VanillaBiomes.isPlaced(biome)
            && BiomeGenBase.getBiomeGenArray()[biome.biomeID] == biome;
    }

    /** Mods may replace a vanilla biome by one of their own class, which keeps the id. */
    static boolean isFromGame(BiomeGenBase biome) {
        return biome.biomeID <= BiomeGenBase.mesaPlateau.biomeID || biome.getClass()
            .getName()
            .startsWith("net.minecraft.");
    }

    /** A biome of another mod with the climates and surfaces it fits. */
    private static final class Candidate {

        final BiomeGenBase biome;
        int weight;
        private int temperatures;

        Candidate(BiomeGenBase biome) {
            this.biome = biome;
        }

        void addTemperatures(BiomeType type) {
            String name = type.name()
                .toUpperCase(Locale.ROOT);
            switch (name) {
                case "ICY":
                    temperatures |= 1;
                    break;
                case "COOL":
                    temperatures |= 1 << 1;
                    break;
                case "WARM":
                    temperatures |= 1 << 2 | 1 << 3;
                    break;
                case "DESERT":
                    temperatures |= 1 << 3 | 1 << 4;
                    break;
                default:
                    break;
            }
        }

        void addTo(List<List<BiomeEntry>> slots) {
            if (weight == 0) {
                weight = VANILLA_WEIGHT;
            }
            if (temperatures == 0) {
                temperatures = 1 << (isOcean() ? oceanTemperature() : landTemperature());
            }
            int humidities = humidities();
            List<TerrainKind> kinds = kinds();
            if (kinds.contains(TerrainKind.MUSHROOM_ISLAND) || kinds.contains(TerrainKind.STONY_SHORE)) {
                // These surfaces are too rare to divide by climate.
                humidities = 0b11111;
                temperatures = 0b11111;
            } else if (!kinds.contains(TerrainKind.MIDDLE) && !kinds.contains(TerrainKind.PLATEAU)) {
                humidities = 0b11111;
            }
            for (TerrainKind kind : kinds) {
                for (int climate = 0; climate < CLIMATES; climate++) {
                    int t = climate / 2 / BANDS;
                    int h = climate / 2 % BANDS;
                    if ((temperatures & 1 << t) != 0 && (humidities & 1 << h) != 0) {
                        slots.get(index(kind, climate))
                            .add(new BiomeEntry(biome, weight));
                    }
                }
            }
            TerrainModule.LOG.debug("Biome {} is placed as {}", biome.biomeName, kinds);
        }

        private boolean isOcean() {
            return is(Type.OCEAN) && !isWetland() || BiomeManager.oceanBiomes.contains(biome);
        }

        /** The old type WATER stands for ocean and river at once. Mods also gave it to swamps and lakeland. */
        private boolean isWetland() {
            return is(Type.OCEAN) && is(Type.RIVER) && biome.rootHeight > BiomeGenBase.river.rootHeight;
        }

        private int landTemperature() {
            float t = biome.temperature;
            return t < 0.15F ? 0 : t < 0.45F ? 1 : t < 0.9F ? 2 : t < 1.5F ? 3 : 4;
        }

        /** Oceans differ less than land: the vanilla one has 0.5. Deep frozen oceans have 0.5 too, but are snowy. */
        private int oceanTemperature() {
            float t = biome.temperature;
            return is(Type.SNOWY) || t < 0.15F ? 0 : t < 0.45F ? 1 : t < 0.65F ? 2 : t < 0.9F ? 3 : 4;
        }

        /** The limit lies between the heights of the vanilla ocean, -1.0, and deep ocean, -1.8. */
        private boolean isDeep() {
            return biome.rootHeight <= -1.4F;
        }

        private int humidities() {
            if (is(Type.DRY)) {
                return 0b00011;
            } else if (is(Type.WET)) {
                return 0b11000;
            }
            float rain = biome.rainfall;
            return rain < 0.3F ? 0b00011 : rain < 0.7F ? 0b01110 : 0b11100;
        }

        private List<TerrainKind> kinds() {
            List<TerrainKind> kinds = new ArrayList<>();
            if (isOcean()) {
                kinds.add(isDeep() ? TerrainKind.DEEP_OCEAN : TerrainKind.OCEAN);
            } else if (is(Type.RIVER) && !isWetland()) {
                kinds.add(TerrainKind.RIVER);
            } else if (is(Type.BEACH)) {
                kinds.add(biome.topBlock == Blocks.stone ? TerrainKind.STONY_SHORE : TerrainKind.BEACH);
            } else if (is(Type.MUSHROOM) && biome.topBlock == Blocks.mycelium) {
                kinds.add(TerrainKind.MUSHROOM_ISLAND);
            } else if (is(Type.SWAMP)) {
                kinds.add(TerrainKind.SWAMP);
                if (biome.temperature < 0.15F) {
                    kinds.add(TerrainKind.MIDDLE);
                }
            } else if (is(Type.MESA)) {
                kinds.add(TerrainKind.BADLANDS);
                kinds.add(TerrainKind.PLATEAU);
                temperatures = 1 << 4;
            } else if (is(Type.MOUNTAIN) || biome.rootHeight >= 1.0F) {
                kinds.add(TerrainKind.PLATEAU);
                kinds.add(TerrainKind.SHATTERED);
                kinds.add(TerrainKind.SLOPE);
                if (is(Type.SNOWY) || biome.temperature < 0.15F) {
                    kinds.add(TerrainKind.PEAK);
                }
            } else {
                kinds.add(TerrainKind.MIDDLE);
                if (is(Type.HILLS)) {
                    kinds.add(TerrainKind.PLATEAU);
                }
            }
            return kinds;
        }

        private boolean is(Type type) {
            return BiomeDictionary.isBiomeRegistered(biome) && BiomeDictionary.isBiomeOfType(biome, type);
        }
    }
}
