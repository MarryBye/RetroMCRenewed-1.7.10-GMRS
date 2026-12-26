package com.marrybye.retromcrenewed.core;

import java.io.IOException;

import net.minecraft.launchwrapper.IClassTransformer;

/**
 * Our pages for Not Enough Items are compiled against a copy of its signatures, since this mod has no dependencies.
 * They get the package of the original while they are loaded, which only happens if that mod is there.
 */
public class NeiPackage implements IClassTransformer {

    private static final String REAL = "codechicken.nei.";
    static final String PAGES = "com.marrybye.retromcrenewed.modules.nei.client.";
    private static final String COPY = PAGES + "original.";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        return bytes != null && name.startsWith(PAGES) ? relocate(bytes) : bytes;
    }

    static byte[] relocate(byte[] bytes) {
        try {
            return BaublesFallback.relocate(bytes, COPY, REAL);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
