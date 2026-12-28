package com.marrybye.retromcrenewed.modules.trees;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import org.junit.Test;

public class PlacedLeavesTest {

    /** Keeps the kind in the bits of the mask. */
    private static final class Leaves extends Block {

        private final int kinds;

        Leaves(int kinds) {
            super(Material.leaves);
            this.kinds = kinds;
        }

        @Override
        public int damageDropped(int meta) {
            return meta & this.kinds;
        }
    }

    @Test
    public void theBitMeansPlacedOnlyWhereItIsNoKind() {
        assertTrue(Tree.isPlaced(new Leaves(3), 5));
        assertFalse(Tree.isPlaced(new Leaves(3), 9));
        assertFalse(Tree.isPlaced(new Leaves(7), 5));
    }
}
