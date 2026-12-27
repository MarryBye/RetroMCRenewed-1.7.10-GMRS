package com.marrybye.retromcrenewed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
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

/** Music and records are compressed, or the mod grows by more than 100 MB. See "Sounds" in AGENTS.md. */
public class SoundFormatTest {

    private static final Path SOUNDS = Paths.get("src/main/resources/assets/retromcrenewed/sounds");
    private static final int MAX_RATE = 32000;
    private static final int MAX_BITS_PER_SECOND = 64000;

    @Test
    public void musicIsCompressed() throws IOException {
        TreeSet<String> wrong = new TreeSet<>();
        for (String folder : new String[] { "music", "records" }) {
            List<Path> tracks = tracks(folder);
            assertFalse(folder, tracks.isEmpty());
            for (Path track : tracks) {
                byte[] data = Files.readAllBytes(track);
                String text = new String(data, StandardCharsets.ISO_8859_1);
                ByteBuffer buffer = ByteBuffer.wrap(data)
                    .order(ByteOrder.LITTLE_ENDIAN);
                // The rate is in the first header, the number of samples in the last page.
                int rate = buffer.getInt(text.indexOf("\u0001vorbis") + 12);
                long samples = buffer.getLong(text.lastIndexOf("OggS") + 6);
                if (rate > MAX_RATE || data.length * 8L * rate / samples > MAX_BITS_PER_SECOND) {
                    wrong.add(track.toString());
                }
            }
        }
        assertEquals(Collections.emptySet(), wrong);
    }

    private static List<Path> tracks(String folder) throws IOException {
        try (Stream<Path> files = Files.walk(SOUNDS.resolve(folder))) {
            return files.filter(
                file -> file.toString()
                    .endsWith(".ogg"))
                .collect(Collectors.toList());
        }
    }
}
