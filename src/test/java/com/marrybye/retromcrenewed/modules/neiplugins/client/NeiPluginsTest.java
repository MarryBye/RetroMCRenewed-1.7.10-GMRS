package com.marrybye.retromcrenewed.modules.neiplugins.client;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.stream.Stream;

import org.junit.Test;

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
}
