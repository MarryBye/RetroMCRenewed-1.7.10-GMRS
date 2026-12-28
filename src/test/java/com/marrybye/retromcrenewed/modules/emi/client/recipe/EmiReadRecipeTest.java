package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class EmiReadRecipeTest {

    @Test
    public void smallRecipesKeepTheirRows() {
        assertEquals(
            Arrays.asList("a", "b", "", "c", "d", "", "", "", ""),
            EmiReadRecipe.place(Arrays.asList("a", "b", "c", "d"), 2, ""));
    }

    @Test
    public void whatIsLargerThanTheGridIsNoRecipe() {
        assertNull(EmiReadRecipe.place(Collections.nCopies(4, "a"), 1, ""));
    }
}
