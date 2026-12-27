package com.marrybye.retromcrenewed.modules.skins.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.junit.Test;

public class DefaultPlayerSkinsTest {

    @Test
    public void hasAllEighteen26_4DefaultSkinsOnDisk() throws IOException {
        assertEquals(18, DefaultPlayerSkins.count());
        for (DefaultPlayerSkins.Entry entry : DefaultPlayerSkins.SKINS) {
            File file = new File(
                "src/main/resources/assets/retromcrenewed/textures/entity/player/" + entry.name + ".png");
            assertTrue("Missing default player skin: " + file.getPath(), file.isFile());
            BufferedImage image = ImageIO.read(file);
            assertNotNull("Unreadable PNG: " + file.getPath(), image);
            assertEquals("Expected 64x64 player skin: " + entry.name, 64, image.getWidth());
            assertEquals("Expected 64x64 player skin: " + entry.name, 64, image.getHeight());
            SkinImage skin = new SkinImage(image);
            assertNotNull(skin.modern);
            assertNotNull(skin.legacy);
        }
    }

    @Test
    public void matches26_4UuidSelectionAndDistributesAcrossOfflinePlayers() {
        assertEquals(6, DefaultPlayerSkins.indexFor(null));
        assertEquals("slim/steve", DefaultPlayerSkins.nameFor(null));
        assertTrue(DefaultPlayerSkins.isSlimFor(null));

        Set<String> seenNames = new HashSet<>();
        boolean sawSlim = false;
        boolean sawWide = false;
        for (int i = 0; i < 60; i++) {
            UUID offlineId = UUID.nameUUIDFromBytes(("OfflinePlayer:TestUser" + i).getBytes(StandardCharsets.UTF_8));
            int expected = Math.floorMod(offlineId.hashCode(), 18);
            assertEquals(expected, DefaultPlayerSkins.indexFor(offlineId));
            seenNames.add(DefaultPlayerSkins.nameFor(offlineId));
            if (DefaultPlayerSkins.isSlimFor(offlineId)) sawSlim = true;
            else sawWide = true;
        }
        assertTrue(
            "Expected offline players to span many default skins, got " + seenNames.size(),
            seenNames.size() >= 12);
        assertTrue("Expected at least one slim default skin", sawSlim);
        assertTrue("Expected at least one wide default skin", sawWide);
        assertFalse(DefaultPlayerSkins.SKINS[15].slim);
    }
}
