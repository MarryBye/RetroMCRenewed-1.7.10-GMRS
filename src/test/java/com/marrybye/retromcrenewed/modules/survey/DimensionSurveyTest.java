package com.marrybye.retromcrenewed.modules.survey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.Set;

import org.junit.Test;

public class DimensionSurveyTest {

    private static final int HILLS = 3;
    private static final int PLAINS = 1;
    private static final int RIVER = 7;

    private static OreCount count(DimensionSurvey survey, int biome, int blocks) {
        OreCount count = survey.getOre(null, 0);
        for (int i = 0; i < blocks; i++) count.add(20, biome);
        return count;
    }

    private static DimensionSurvey survey() {
        DimensionSurvey survey = new DimensionSurvey(0);
        survey.columns.put(HILLS, 256 * 40);
        survey.columns.put(PLAINS, 256 * 100);
        survey.columns.put(RIVER, 20);
        return survey;
    }

    @Test
    public void anOreOfOneBiomeIsOnlyThere() {
        DimensionSurvey survey = survey();
        count(survey, HILLS, 200);
        // From a vein at the border.
        OreCount count = count(survey, PLAINS, 2);
        assertEquals(Collections.singleton(HILLS), survey.findBiomes(Collections.singletonList(count)));
    }

    @Test
    public void aBiomeWithFewColumnsProvesNothing() {
        DimensionSurvey survey = survey();
        count(survey, HILLS, 200);
        Set<Integer> biomes = survey.findBiomes(Collections.singletonList(count(survey, PLAINS, 480)));
        assertTrue(biomes.isEmpty());
    }

    @Test
    public void blocksAreCountedByHeight() {
        OreCount count = count(survey(), HILLS, 5);
        assertEquals(5, count.getTotal());
        assertEquals(5, count.byHeight[20]);
    }

    @Test
    public void aBlockInFewChunksCanBeAHouse() {
        DimensionSurvey survey = survey();
        BlockCount count = survey.getBlock(null, 1);
        count.add(70, HILLS);
        count.add(64, HILLS);
        count.chunks = 1;
        assertFalse(count.isNatural());
        count.chunks = 3;
        assertTrue(count.isNatural());
        assertEquals(64, count.getMinY());
        assertEquals(70, count.getMaxY());
    }

    @Test
    public void onlyNamesOfOresCount() {
        assertTrue(OreBlocks.isOreName("oreIron"));
        assertFalse(OreBlocks.isOreName("oreberry"));
        assertFalse(OreBlocks.isOreName("ore"));
        assertFalse(OreBlocks.isOreName("ingotIron"));
    }
}
