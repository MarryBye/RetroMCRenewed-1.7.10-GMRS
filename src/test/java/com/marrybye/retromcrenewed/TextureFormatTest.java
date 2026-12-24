package com.marrybye.retromcrenewed;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

/**
 * Java 8 ignores the transparent colour of grey and RGB images, which many textures of 26.4 have, and draws it black.
 * Save such a texture with an alpha channel.
 */
public class TextureFormatTest {

    /** Offset of the colour type in a PNG file. */
    private static final int COLOR_TYPE = 25;
    private static final int GREY = 0;
    private static final int RGB = 2;

    @Test
    public void java8KeepsTransparency() throws IOException {
        List<Path> textures;
        try (Stream<Path> files = Files.walk(Paths.get("src/main/resources/assets"))) {
            textures = files.filter(
                file -> file.toString()
                    .endsWith(".png"))
                .collect(Collectors.toList());
        }
        TreeSet<String> wrong = new TreeSet<>();
        for (Path texture : textures) {
            byte[] data = Files.readAllBytes(texture);
            int type = data[COLOR_TYPE];
            if ((type == GREY || type == RGB) && new String(data, StandardCharsets.ISO_8859_1).contains("tRNS")) {
                wrong.add(texture.toString());
            }
        }
        assertEquals(Collections.emptySet(), wrong);
    }
}
