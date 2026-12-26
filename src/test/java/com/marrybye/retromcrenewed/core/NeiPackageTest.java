package com.marrybye.retromcrenewed.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;
import org.objectweb.asm.ClassReader;

public class NeiPackageTest {

    @Test
    public void ourPagesUseTheRealClasses() throws IOException {
        ClassReader handler = relocate("StationHandler");
        assertEquals("codechicken/nei/recipe/TemplateRecipeHandler", handler.getSuperName());
        assertEquals("com/marrybye/retromcrenewed/modules/nei/client/StationHandler", handler.getClassName());
        String pages = new String(relocate("RecipePages").b, StandardCharsets.ISO_8859_1);
        assertTrue(pages.contains("codechicken/nei/api/API"));
        assertFalse(pages.contains("client/original"));
    }

    private static ClassReader relocate(String name) throws IOException {
        String path = "/" + NeiPackage.PAGES.replace('.', '/') + name + ".class";
        try (InputStream in = NeiPackageTest.class.getResourceAsStream(path)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) bytes.write(buffer, 0, count);
            return new ClassReader(NeiPackage.relocate(bytes.toByteArray()));
        }
    }
}
