package com.marrybye.retromcrenewed.modules.emisupport.client;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class UnknownSupportTest {

    @Test
    public void namesOfSpawnEggsAndCreativeThings() {
        assertTrue(UnknownSupport.isCreative("ItemSpawnerEgg"));
        assertTrue(UnknownSupport.isCreative("natura.spawnegg"));
        assertTrue(UnknownSupport.isCreative("item.creativeModifier"));
        assertFalse(UnknownSupport.isCreative("item.egg"));
        assertFalse(UnknownSupport.isCreative("tile.mobSpawner"));
    }

    @Test
    public void naturalThingsAreFoundByOreName() {
        assertTrue(UnknownSupport.isNatural(Arrays.asList("something", "oreCertusQuartz")));
        assertTrue(UnknownSupport.isNatural(Collections.singletonList("logWood")));
        assertFalse(UnknownSupport.isNatural(Collections.singletonList("ingotIron")));
        assertFalse(UnknownSupport.isNatural(Collections.<String>emptyList()));
    }
}
