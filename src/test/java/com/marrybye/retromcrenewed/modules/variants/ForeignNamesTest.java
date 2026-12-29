package com.marrybye.retromcrenewed.modules.variants;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Names are what tells stones and planks from machines in mods that nobody knows. */
public class ForeignNamesTest {

    @Test
    public void stonesAndBricksAreRecognised() {
        for (String name : new String[] { "cragrock cragrock", "mudbricks mudbricks", "shimmerrock shimmerrock",
            "quartztypedark quartztypedark", "marble marble", "custombrick custombrick3" })
            assertTrue(name, ForeignBlocks.isStone(name));
    }

    @Test
    public void machinesAndOresAreNot() {
        for (String name : new String[] { "brickfurnace furnace", "brick casing", "bedrock bedrock", "ore quartz",
            "redstonelamp lamp", "brickslab slab", "cobble generator machine", "gravestone gravestone",
            "alchemy altar" }) assertFalse(name, ForeignBlocks.isStone(name));
    }

    @Test
    public void planksNeedNoOreDictionary() {
        assertTrue(ForeignBlocks.isPlanks("shimmerwoodplanks shimmerwoodplanks"));
        assertFalse(ForeignBlocks.isPlanks("plankslab1 slab"));
        assertFalse(ForeignBlocks.isPlanks("bookshelf bookshelf"));
    }
}
