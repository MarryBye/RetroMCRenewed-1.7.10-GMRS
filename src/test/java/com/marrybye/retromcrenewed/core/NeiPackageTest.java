package com.marrybye.retromcrenewed.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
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

    /** Forge loads them as parents of our pages, in the game but not in the development client. */
    @Test
    public void copiesKeepTheirNames() throws IOException {
        String name = "original.recipe.TemplateRecipeHandler";
        byte[] bytes = read(name);
        assertSame(bytes, new NeiPackage().transform(NeiPackage.PAGES + name, NeiPackage.PAGES + name, bytes));
    }

    private static ClassReader relocate(String name) throws IOException {
        return new ClassReader(NeiPackage.relocate(read(name)));
    }

    private static byte[] read(String name) throws IOException {
        String path = "/" + NeiPackage.PAGES.replace('.', '/') + name.replace('.', '/') + ".class";
        try (InputStream in = NeiPackageTest.class.getResourceAsStream(path)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) bytes.write(buffer, 0, count);
            return bytes.toByteArray();
        }
    }
}
