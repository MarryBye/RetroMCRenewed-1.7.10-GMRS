package com.marrybye.retromcrenewed.api.info;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import org.junit.Test;

public class MultiblockTest {

    private static final class Plain extends Block {

        private Plain() {
            super(Material.rock);
        }
    }

    private final Block stone = new Plain();
    private final Block core = new Plain();

    @Test
    public void layersGoUpAndSpacesStayFree() {
        Multiblock altar = Multiblock.of("altar", null)
            .where('S', this.stone, 0)
            .where('C', this.core, 3)
            .layer("SS", " S")
            .layer("C ");
        assertEquals(
            4,
            altar.getCells()
                .size());
        assertTrue(
            altar.getCells()
                .stream()
                .anyMatch(cell -> cell.x == 1 && cell.y == 0 && cell.z == 1));
        Multiblock.Cell top = altar.getCells()
            .stream()
            .filter(cell -> cell.y == 1)
            .findFirst()
            .get();
        assertEquals(3, top.states.get(0).meta);
    }

    @Test
    public void placesWithTheSameChoiceAreCountedTogether() {
        Multiblock.State[] choice = { new Multiblock.State(this.stone, 0), new Multiblock.State(this.core, 0) };
        Multiblock wall = Multiblock.of("wall", null)
            .put(0, 0, 0, choice)
            .put(1, 0, 0, choice)
            .put(2, 0, 0, choice[0]);
        assertEquals(
            Integer.valueOf(2),
            wall.getMaterials()
                .get(java.util.Arrays.asList(choice)));
        assertEquals(
            2,
            wall.getMaterials()
                .size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void anUnknownLetterIsAMistake() {
        Multiblock.of("altar", null)
            .layer("X");
    }

    @Test
    public void statesOfTheSameBlockDifferByTheirMeta() {
        assertEquals(new Multiblock.State(this.stone, 1), new Multiblock.State(this.stone, 1));
        assertNotEquals(new Multiblock.State(this.stone, 1), new Multiblock.State(this.stone, 2));
        assertNotEquals(new Multiblock.State(this.stone, 1), Multiblock.State.appearing(this.stone, 1));
    }
}
