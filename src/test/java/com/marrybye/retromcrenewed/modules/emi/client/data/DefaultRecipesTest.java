package com.marrybye.retromcrenewed.modules.emi.client.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

import net.minecraft.util.ResourceLocation;

import org.junit.Test;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class DefaultRecipesTest {

    private static final String FILE = "/assets/retromcrenewed/emi/recipe/defaults/minecraft.json";

    @Test
    public void namesAreThoseOfThisVersion() throws Exception {
        RecipeDefaults defaults = new RecipeDefaults();
        try (InputStreamReader reader = new InputStreamReader(
            DefaultRecipesTest.class.getResourceAsStream(FILE),
            StandardCharsets.UTF_8)) {
            RecipeDefaultLoader.loadDefaults(defaults, new Gson().fromJson(reader, JsonObject.class));
        }
        assertTrue(defaults.added.size() > 250);
        assertEquals(defaults.added.size(), new HashSet<>(defaults.added).size());
        // Recipes of the crafting table are named by their size, all ingredients and the result.
        for (ResourceLocation id : defaults.added) if (id.getResourceDomain()
            .startsWith("shaped"))
            assertTrue(
                id.toString(),
                id.getResourcePath()
                    .split("/").length > 2);
    }
}
