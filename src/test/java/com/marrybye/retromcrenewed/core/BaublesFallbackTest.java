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

    private static ClassReader relocate(String name) throws IOException {
        try (InputStream in = BaublesFallbackTest.class.getResourceAsStream("/" + BRIDGE + name + ".class")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) bytes.write(buffer, 0, count);
            return new ClassReader(BaublesFallback.relocate(bytes.toByteArray()));
        }
    }
}
