package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.minecraft.util.StatCollector;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.DimensionManager;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.survey.DimensionSurvey;
import com.marrybye.retromcrenewed.modules.survey.KnownOres;

/** Names of dimensions and lists of biomes. */
public final class Places {

    public static final int NETHER = -1;
    public static final int END = 1;
    private static final int TOOLTIP_ROWS = 16;

    private Places() {}

    public static String getDimension(int id) {
        String key = "dimension.retromcrenewed." + id;
        if (StatCollector.canTranslate(key)) return StatCollector.translateToLocal(key);
        try {
            return DimensionManager.createProviderFor(id)
                .getDimensionName();
        } catch (RuntimeException e) {
            return String.valueOf(id);
        }
    }

    public static String getDimensions(int[] ids) {
        List<String> names = new ArrayList<>();
        for (int id : ids) names.add(getDimension(id));
        return String.join(", ", names);
    }

    /** Those of the game, and those of other mods of which the server knows enough. */
    static Set<Integer> getDimensions() {
        Set<Integer> dimensions = new LinkedHashSet<>(Arrays.asList(0, NETHER, END));
        for (DimensionSurvey survey : KnownOres.get()
            .getAll()) if (survey.isEnough()) dimensions.add(survey.dimension);
        return dimensions;
    }

    /** Null if nobody has been there. */
    private static DimensionSurvey getSurvey(int dimension) {
        for (DimensionSurvey survey : KnownOres.get()
            .getAll()) if (survey.dimension == dimension && survey.isEnough()) return survey;
        return null;
    }

    /** Whether the server only met this biome in dimensions of other mods. */
    private static boolean isElsewhere(BiomeGenBase biome) {
        boolean isFound = false;
        for (DimensionSurvey survey : KnownOres.get()
            .getAll()) {
            if (!survey.getBiomes()
                .contains(biome.biomeID)) continue;
            if (isOfTheGame(survey.dimension)) return false;
            isFound = true;
        }
        return isFound;
    }

    private static boolean isOfTheGame(int dimension) {
        return dimension == 0 || dimension == NETHER || dimension == END;
    }

    /** Where this biome is, out of the dimensions of the game. */
    public static int getDimension(BiomeGenBase biome) {
        if (BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.NETHER)) return NETHER;
        return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.END) ? END : 0;
    }

    public static List<BiomeGenBase> getBiomes(int dimension, Predicate<BiomeGenBase> which) {
        Set<BiomeGenBase> biomes = new LinkedHashSet<>();
        DimensionSurvey survey = isOfTheGame(dimension) ? null : getSurvey(dimension);
        int home = isOfTheGame(dimension) ? dimension : 0;
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null || biome.biomeName == null) continue;
            boolean isThere = survey != null ? survey.getBiomes()
                .contains(biome.biomeID) : getDimension(biome) == home && !isElsewhere(biome);
            if (isThere && which.test(biome)) biomes.add(biome);
        }
        return new ArrayList<>(biomes);
    }

    /** One line about these biomes. */
    public static String describe(Collection<BiomeGenBase> biomes, int dimension) {
        List<String> names = getNames(biomes);
        if (names.size() >= getNames(getBiomes(dimension, biome -> true)).size())
            return StatCollector.translateToLocal("emi.retromcrenewed.biomes.all");
        String all = String.join(", ", names);
        return names.size() <= 2 ? StatCollector.translateToLocalFormatted("emi.retromcrenewed.biomes", all)
            : StatCollector.translateToLocalFormatted("emi.retromcrenewed.biomes.count", names.size());
    }

    private static List<String> getNames(Collection<BiomeGenBase> biomes) {
        return biomes.stream()
            .map(biome -> biome.biomeName)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    /** All names, several in a row if there are many. */
    public static List<Text> list(Collection<BiomeGenBase> biomes, int dimension) {
        List<String> names = getNames(biomes);
        if (names.size() <= 2 || names.size() >= getNames(getBiomes(dimension, biome -> true)).size())
            return Collections.emptyList();
        int columns = (names.size() + TOOLTIP_ROWS - 1) / TOOLTIP_ROWS;
        List<Text> rows = new ArrayList<>();
        for (int i = 0; i < names.size(); i += columns)
            rows.add(Text.literal(String.join(", ", names.subList(i, Math.min(names.size(), i + columns)))));
        return rows;
    }

    static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
    }
}
