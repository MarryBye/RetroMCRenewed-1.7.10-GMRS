package com.marrybye.retromcrenewed.modules.tweaks;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

import com.marrybye.retromcrenewed.bridges.mods.thaumcraft.ThaumcraftAspects;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class ThaumcraftAspectsTest {

    private static final Path EN_US = Paths.get("src/main/resources/assets/retromcrenewed/lang/en_US.lang");
    private static final Pattern ENTRY = Pattern.compile("^(tile|item|entity)\\.retromcrenewed\\.([^.=]+)\\.name=");

    private static void assertValidAspects(String label, Map<String, Integer> aspects) {
        assertFalse("Missing aspects for " + label, aspects.isEmpty());
        for (Map.Entry<String, Integer> e : aspects.entrySet()) {
            assertTrue(
                "Unknown TC4 aspect '" + e.getKey() + "' on " + label,
                ThaumcraftAspects.VALID_ASPECTS.contains(e.getKey()));
            assertTrue("Non-positive aspect amount on " + label + " for " + e.getKey(), e.getValue() > 0);
        }
    }

    @Test
    public void everyLocalizedBlockItemAndEntityResolvesToValidAspects() throws IOException {
        List<String> lines = Files.readAllLines(EN_US, StandardCharsets.UTF_8);
        int checkedItems = 0;
        int checkedEntities = 0;
        for (String line : lines) {
            Matcher m = ENTRY.matcher(line);
            if (!m.find()) continue;
            String kind = m.group(1);
            String name = m.group(2);
            if ("entity".equals(kind)) {
                assertValidAspects("entity:" + name, ThaumcraftAspects.resolveEntityAspects(name));
                checkedEntities++;
            } else {
                assertValidAspects(kind + ":" + name, ThaumcraftAspects.resolveItemAspects(name));
                checkedItems++;
            }
        }
        assertTrue("Expected hundreds of RetroMC blocks/items to be verified", checkedItems > 800);
        assertTrue("Expected dozens of RetroMC entities to be verified", checkedEntities > 80);
    }

    @Test
    public void shapeDerivationProducesValidScaledAspectsForEveryShape() {
        Map<String, Integer> stone = ThaumcraftAspects.resolveItemAspects("deepslate");
        List<Shape> shapes = new ArrayList<>();
        for (Shape shape : Shape.values()) {
            if (shape == Shape.DOUBLE_SLAB || shape == Shape.WALL_SIGN) continue;
            shapes.add(shape);
            Map<String, Integer> derived = ThaumcraftAspects.deriveShapeAspects(stone, shape, ShapeKind.STONE);
            assertValidAspects("shape:" + shape, derived);
        }
        assertFalse(shapes.isEmpty());
        Map<String, Integer> slab = ThaumcraftAspects.deriveShapeAspects(stone, Shape.SLAB, ShapeKind.STONE);
        assertTrue("Slab should have less or equal terra than full block", slab.get("terra") <= stone.get("terra"));
        Map<String, Integer> door = ThaumcraftAspects
            .deriveShapeAspects(ThaumcraftAspects.resolveItemAspects("cherry_planks"), Shape.DOOR, ShapeKind.WOOD);
        assertTrue("Door should include motus", door.containsKey("motus"));
        Map<String, Integer> hanging = ThaumcraftAspects.deriveShapeAspects(
            ThaumcraftAspects.resolveItemAspects("cherry_planks"),
            Shape.HANGING_SIGN,
            ShapeKind.WOOD);
        assertTrue(
            "Hanging sign should include cognitio and metallum",
            hanging.containsKey("cognitio") && hanging.containsKey("metallum"));
    }

    @Test
    public void keyItemsHaveDistinctThematicAspects() {
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("copper_ingot")
                .containsKey("metallum"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("netherite_ingot")
                .containsKey("ignis"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("amethyst_shard")
                .containsKey("vitreus"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("elytra")
                .containsKey("volatus"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("totem_of_undying")
                .containsKey("victus"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("netherite_satchel")
                .containsKey("vacuos"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("waxed_oxidized_copper_bulb")
                .containsKey("lux"));
        assertTrue(
            ThaumcraftAspects.resolveItemAspects("waxed_oxidized_copper_bulb")
                .containsKey("ordo"));
        assertTrue(
            ThaumcraftAspects.resolveEntityAspects("rabbit")
                .containsKey("bestia"));
        assertTrue(
            ThaumcraftAspects.resolveEntityAspects("drowned")
                .containsKey("aqua"));
        assertTrue(
            ThaumcraftAspects.resolveEntityAspects("creaking")
                .containsKey("tenebrae"));
    }
}
