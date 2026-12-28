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

public class BaublesFallbackTest {

    private static final String BRIDGE = "com/marrybye/retromcrenewed/modules/accessories/baubles/";

    @Test
    public void ourClassesGetThePackageOfBaubles() throws IOException {
        ClassReader bauble = relocate("original/api/IBauble");
        assertEquals("baubles/api/IBauble", bauble.getClassName());
        ClassReader expanded = relocate("original/api/expanded/IBaubleExpanded");
        assertEquals("baubles/api/IBauble", expanded.getInterfaces()[0]);
    }

    @Test
    public void theBridgeKeepsItsNameAndUsesThem() throws IOException {
        ClassReader bridge = relocate("Baubles");
        assertEquals(BRIDGE + "Baubles", bridge.getClassName());
        String constants = new String(bridge.b, StandardCharsets.ISO_8859_1);
        assertTrue(constants.contains("baubles/api/BaublesApi"));
        assertFalse(constants.contains(BRIDGE + "original"));
    }

    @Test
    public void pluginsForNotEnoughItemsFindItsApi() throws IOException {
        String name = "com/marrybye/retromcrenewed/modules/neiplugins/client/original/nei/recipe/TemplateRecipeHandler";
        ClassReader handler = new ClassReader(ApiFallback.Api.NEI.relocate(read(name)));
        assertEquals("codechicken/nei/recipe/TemplateRecipeHandler", handler.getClassName());
        assertFalse(new String(handler.b, StandardCharsets.ISO_8859_1).contains("neiplugins/client/original"));
    }

    /** Stands for the downloader in Thaumcraft. */
    public static class Downloader {

        public static Object search(String path) {
            return Downloader.class.getResource(path);
        }
    }

    @Test
    public void theSearchOfDownloadersIsRedirected() throws IOException {
        String name = Downloader.class.getName()
            .replace('.', '/');
        String changed = new String(BaublesFallback.redirectSearch(read(name)), StandardCharsets.ISO_8859_1);
        assertTrue(changed.contains("com/marrybye/retromcrenewed/core/BaublesFallback"));
    }

    private static ClassReader relocate(String name) throws IOException {
        return new ClassReader(ApiFallback.Api.BAUBLES.relocate(read(BRIDGE + name)));
    }

    private static byte[] read(String name) throws IOException {
        try (InputStream in = BaublesFallbackTest.class.getResourceAsStream("/" + name + ".class")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) bytes.write(buffer, 0, count);
            return bytes.toByteArray();
        }
    }
}
