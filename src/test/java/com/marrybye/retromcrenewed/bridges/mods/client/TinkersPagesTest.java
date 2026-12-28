package com.marrybye.retromcrenewed.bridges.mods.client;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TinkersPagesTest {

    @Test
    public void materialIsRoundedUp() {
        assertEquals(1, TinkersPages.count(1, 2));
        assertEquals(1, TinkersPages.count(2, 2));
        assertEquals(2, TinkersPages.count(3, 2));
        assertEquals(1, TinkersPages.count(16, 18));
        assertEquals(1, TinkersPages.count(2, 0));
    }
}
