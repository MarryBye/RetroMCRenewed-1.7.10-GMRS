package com.marrybye.retromcrenewed.modules.trees;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TreeTest {

    @Test
    public void largerTreesNeedMoreBlowsButNotOnePerLog() {
        assertEquals(1, Tree.getRequiredChops(1, 10));
        assertEquals(4, Tree.getRequiredChops(5, 10));
        int last = 0;
        for (int logs = 1; logs < 1000; logs++) {
            int chops = Tree.getRequiredChops(logs, 10);
            assertTrue(chops >= last && chops <= logs);
            last = chops;
        }
        assertTrue(last < 60);
    }

    @Test
    public void everyTreeGivesWood() {
        assertEquals(1, Tree.getWood(1, 1));
        assertEquals(4, Tree.getWood(5, 75));
        assertEquals(100, Tree.getWood(100, 100));
    }
}
