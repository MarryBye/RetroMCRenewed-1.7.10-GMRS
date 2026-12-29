package com.marrybye.retromcrenewed.modules.hud.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.junit.Test;

public class UseActionsTest {

    private static class Plain extends Block {

        Plain() {
            super(Material.rock);
        }
    }

    private static class Clicked extends Plain {

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
            float hitY, float hitZ) {
            return true;
        }
    }

    private static final class Derived extends Clicked {
    }

    @Test
    public void theMetadataComesBeforeTheName() {
        Map<String, String> actions = UseActions.read();
        assertEquals("open", UseActions.find(actions, "minecraft:furnace", 3));
        assertEquals("harvest", UseActions.find(actions, "retromcrenewed:sweet_berry_bush", 3));
        assertNull(UseActions.find(actions, "retromcrenewed:sweet_berry_bush", 1));
        assertNull(UseActions.find(actions, "minecraft:stone", 0));
    }

    @Test
    public void blocksThatAnswerAClickAreFound() {
        assertFalse(UseActions.reacts(new Plain()));
        assertTrue(UseActions.reacts(new Clicked()));
        assertTrue(UseActions.reacts(new Derived()));
    }

    @Test
    public void everyActionHasAText() throws IOException {
        for (String language : new String[] { "en_US", "ru_RU", "zh_CN" }) {
            String texts = new String(
                Files.readAllBytes(Paths.get("src/main/resources/assets/retromcrenewed/lang/" + language + ".lang")),
                StandardCharsets.UTF_8);
            for (String action : UseActions.read()
                .values()) assertTrue(language + " " + action, texts.contains("\nretromcrenewed.use." + action + "="));
        }
    }
}
