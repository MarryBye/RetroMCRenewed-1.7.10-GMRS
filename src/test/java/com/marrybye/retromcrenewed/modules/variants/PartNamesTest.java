package com.marrybye.retromcrenewed.modules.variants;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapePattern;

public class PartNamesTest {

    private static PartNames read(String name) {
        return new PartNames(name, "TwilightForest");
    }

    private static void checkShape(String planks, String part, Shape shape) {
        assertEquals(part, shape, read(part).getShape());
        assertEquals(part, read(planks).getMaterial(), read(part).getMaterial());
    }

    private static void checkPattern(String stone, String part, ShapePattern pattern) {
        assertNull(part, read(part).getShape());
        assertEquals(part, pattern, read(part).getPattern());
        assertEquals(part, read(stone).getMaterial(), read(part).getOrigin());
    }

    @Test
    public void findsShapes() {
        checkShape("Twilight Oak Planks", "Twilight Oak Door", Shape.DOOR);
        checkShape("Twilight Oak Planks", "Twilight Oak Trapdoor", Shape.TRAPDOOR);
        checkShape("Sacred Oak Wood Planks", "Sacred Oak Fence Gate", Shape.FENCE_GATE);
        checkShape("Sacred Oak Wood Planks", "Stripped Sacred Oak Log", Shape.STRIPPED_LOG);
        checkShape("Livingrock Brick", "Livingrock Brick Stairs", Shape.STAIRS);
        checkShape("Arcane Stone Block", "Arcane Stone Slab", Shape.SLAB);
        checkShape("planks.sacredoakPlank", "sacredoakStairs", Shape.STAIRS);
    }

    @Test
    public void findsPatterns() {
        checkPattern("Livingrock", "Livingrock Brick", ShapePattern.BRICKS);
        checkPattern("Livingrock", "Cracked Livingrock Bricks", ShapePattern.CRACKED_BRICKS);
        checkPattern("Livingrock", "Chiseled Livingrock Brick", ShapePattern.CHISELED);
        checkPattern("Limestone", "Polished Limestone", ShapePattern.POLISHED);
        checkPattern("Limestone", "Small Limestone Tiles", ShapePattern.TILES);
    }

    @Test
    public void keepsMaterialsApart() {
        assertEquals("livingrock mossy", read("Mossy Livingrock Brick").getOrigin());
        assertEquals("cherry", read("Cherry Slab").getMaterial());
        assertEquals("glass", read("Glass Slab").getMaterial());
        assertEquals("endstone", read("End Stone Bricks").getStone());
        assertEquals("endstone", read("Endstone Brick").getStone());
    }
}
