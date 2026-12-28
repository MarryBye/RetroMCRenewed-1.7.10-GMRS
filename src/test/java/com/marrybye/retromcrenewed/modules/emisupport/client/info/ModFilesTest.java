package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

import com.google.gson.JsonParser;

public class ModFilesTest {

    @Test
    public void oneTextOrSeveral() {
        assertTrue(
            ModFiles.toTexts(null)
                .isEmpty());
        assertEquals(Collections.singletonList("a@1"), ModFiles.toTexts(new JsonParser().parse("\"a@1\"")));
        assertEquals(Arrays.asList("a", "b"), ModFiles.toTexts(new JsonParser().parse("[\"a\", \"b\"]")));
    }

    @Test
    public void nameAndNumber() {
        assertEquals("IC2:blockAlloy", ModFiles.getName("IC2:blockAlloy"));
        assertEquals(0, ModFiles.getNumber("IC2:blockAlloy"));
        assertEquals("IC2:blockGenerator", ModFiles.getName("IC2:blockGenerator@5"));
        assertEquals(5, ModFiles.getNumber("IC2:blockGenerator@5"));
    }
}
