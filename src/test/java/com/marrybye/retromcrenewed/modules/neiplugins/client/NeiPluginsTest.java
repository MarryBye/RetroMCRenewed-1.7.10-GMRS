package com.marrybye.retromcrenewed.modules.neiplugins.client;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.Test;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

public class NeiPluginsTest {

    @Test
    public void pluginsAreFoundByTheirNames() {
        Object[] found = NeiMods
            .select(
                Stream.of(
                    "ic2/neiIntegration/NEIIC2Config.class",
                    "ic2/Config.class",
                    "a/NEIHelper.class",
                    "NEIOwnConfig.class",
                    "META-INF/versions/9/NEIOwnConfig.class",
                    "a/NEINoteConfig.txt"))
            .toArray();
        assertArrayEquals(new Object[] { "NEIOwnConfig", "ic2.neiIntegration.NEIIC2Config" }, found);
    }

    @Test
    public void machinesAreRecognizedByTheKeyOfTheirName() {
        assertTrue(Stations.isKeyOf("ic2.blockMacerator", Stations.toLetters("Macerator")));
        assertTrue(Stations.isKeyOf("tile.canning_machine", Stations.toLetters("Canning Machine")));
        assertFalse(Stations.isKeyOf("ic2.blockMaceratorPart", Stations.toLetters("Macerator")));
    }

    /** The distillery of Witchery. */
    @Test
    public void slotsBesideTheResultBelongToIt() {
        PositionedStack result = at(105, 5);
        PositionedStack second = at(123, 5);
        PositionedStack third = at(105, 23);
        PositionedStack fourth = at(123, 23);
        Set<PositionedStack> found = NeiEmiRecipe
            .findMoreResults(result, Arrays.asList(at(43, 5), at(43, 23), second, third, fourth, at(43, 43)));
        assertEquals(new HashSet<>(Arrays.asList(second, third, fourth)), found);
        assertTrue(
            NeiEmiRecipe.findMoreResults(null, Collections.singletonList(second))
                .isEmpty());
        assertTrue(
            "crafting grid",
            NeiEmiRecipe.findMoreResults(at(119, 24), Arrays.asList(at(25, 6), at(61, 42)))
                .isEmpty());
    }

    @Test
    public void slotsAboveThePageMoveItDown() {
        assertEquals(0, NeiEmiRecipe.getTop(Collections.singletonList(at(0, 5)), 0));
        assertEquals(12, NeiEmiRecipe.getTop(Arrays.asList(at(0, 5), at(0, -11)), 0));
        assertEquals(20, NeiEmiRecipe.getTop(Collections.singletonList(at(0, -11)), 20));
        assertEquals("scrolled out of sight", 0, NeiEmiRecipe.getTop(Collections.singletonList(at(0, -200)), 0));
    }

    private static PositionedStack at(int x, int y) {
        return new PositionedStack.Tank(null, x, y);
    }
}
