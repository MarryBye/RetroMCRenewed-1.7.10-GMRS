package com.marrybye.retromcrenewed;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.ByteBuffer;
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

/** Textures that the game loads without an error message, but draws wrong. */
public class TextureFormatTest {

    /** Offset of the colour type in a PNG file. */
    private static final int COLOR_TYPE = 25;
    private static final int GREY = 0;
    private static final int RGB = 2;
    private static final int GREY_WITH_ALPHA = 4;

    /** Offset of the width, which the height follows. */
    private static final int WIDTH = 16;

    /**
     * Java 8 ignores the transparent colour of grey and RGB images, which many textures of 26.4 have, and draws it
     * black. Save such a texture with an alpha channel.
     */
    @Test
    public void java8KeepsTransparency() throws IOException {
        TreeSet<String> wrong = new TreeSet<>();
        for (Path texture : textures("")) {
            byte[] data = Files.readAllBytes(texture);
            int type = data[COLOR_TYPE];
            if ((type == GREY || type == RGB) && new String(data, StandardCharsets.ISO_8859_1).contains("tRNS")) {
                wrong.add(texture.toString());
            }
        }
        assertEquals(Collections.emptySet(), wrong);
    }

    /** Java draws the pixels of grey images brighter than they are saved, 26.4 does not. */
    @Test
    public void greysKeepTheirBrightness() throws IOException {
        TreeSet<String> wrong = new TreeSet<>();
        for (Path texture : textures("")) {
            int type = Files.readAllBytes(texture)[COLOR_TYPE];
            if (type == GREY || type == GREY_WITH_ALPHA) wrong.add(texture.toString());
        }
        assertEquals(Collections.emptySet(), wrong);
    }

    /** Blocks and items only accept a texture with several frames if a .mcmeta file animates it. */
    @Test
    public void framesAreAnimated() throws IOException {
        List<Path> textures = textures("assets/retromcrenewed/textures/blocks");
        textures.addAll(textures("assets/retromcrenewed/textures/items"));
        textures.addAll(textures("modern_textures/assets/minecraft/textures/blocks"));
        textures.addAll(textures("modern_textures/assets/minecraft/textures/items"));
        TreeSet<String> wrong = new TreeSet<>();
        for (Path texture : textures) {
            ByteBuffer data = ByteBuffer.wrap(Files.readAllBytes(texture));
            if (data.getInt(WIDTH) != data.getInt(WIDTH + 4) && !Files.exists(Paths.get(texture + ".mcmeta"))) {
                wrong.add(texture.toString());
            }
        }
        assertEquals(Collections.emptySet(), wrong);
    }

    private static List<Path> textures(String folder) throws IOException {
        try (Stream<Path> files = Files.walk(Paths.get("src/main/resources", folder))) {
            return files.filter(
                file -> file.toString()
                    .endsWith(".png"))
                .collect(Collectors.toList());
        }
    }
}
