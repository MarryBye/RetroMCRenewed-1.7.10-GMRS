package com.marrybye.retromcrenewed.modules.workstations.block;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** What the blast furnace takes, by the names of the ore dictionary. */
public class BlastingTest {

    private static final List<String> NONE = Collections.emptyList();

    private static boolean isBlasted(List<String> input, String... result) {
        return TileEntityMachineFurnace.isBlasted(input, Arrays.asList(result));
    }

    @Test
    public void ancientDebrisIsBlasted() {
        assertTrue(isBlasted(NONE, "scrapNetherite"));
    }

    @Test
    public void oresWithoutIngotsAreBlasted() {
        for (String ore : new String[] { "oreCoal", "oreDiamond", "oreEmerald", "oreLapis", "oreRedstone",
            "oreQuartz" }) assertTrue(ore, isBlasted(Collections.singletonList(ore)));
    }

    @Test
    public void metalsAndWornThingsAreBlasted() {
        assertTrue(isBlasted(Collections.singletonList("rawIron"), "ingotIron"));
        assertTrue(isBlasted(Collections.singletonList("dustCopper"), "ingotCopper"));
        assertTrue(isBlasted(NONE, "nuggetGold"));
    }

    @Test
    public void nothingElseIsBlasted() {
        assertFalse(isBlasted(NONE));
        assertFalse(isBlasted(NONE, "ingotBrick"));
        assertFalse(isBlasted(NONE, "ingotBrickNether"));
        assertFalse(isBlasted(Collections.singletonList("cobblestone"), "stone"));
        assertFalse(isBlasted(Collections.singletonList("logWood")));
        assertFalse(isBlasted(Collections.singletonList("sand"), "blockGlass"));
    }
}
