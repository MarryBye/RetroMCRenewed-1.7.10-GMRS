package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

public class AspectsTest {

    /** The 48 aspects of Thaumcraft 4.2.3.5. */
    private static final Set<String> VALID = new HashSet<>(
        Arrays.asList(
            ("aer terra ignis aqua ordo perditio vacuos lux potentia motus victus vitreus tempestas gelum venenum "
                + "permutatio metallum mortuus volatus tenebrae spiritus sano iter alienis praecantatio auram vitium "
                + "limus herba arbor bestia corpus exanimis cognitio sensus humanus messis perfodio instrumentum meto "
                + "telum tutamen fames lucrum fabrico pannus machina vinculum").split(" ")));
    /** What Thaumcraft itself only gives for something special. */
    private static final List<String> RARE = Arrays
        .asList("praecantatio", "alienis", "spiritus", "tenebrae", "auram", "vitium", "permutatio", "lucrum");

    private final Map<String, Map<String, Integer>> known = new HashMap<>();
    private final AspectRules<String> rules = new AspectRules<>(this.known::get);

    private static Map<String, Integer> of(String aspect, int amount) {
        return Collections.singletonMap(aspect, amount);
    }

    private void craft(String result, int count, String... inputs) {
        List<List<String>> choices = new ArrayList<>();
        for (String input : inputs) choices.add(Arrays.asList(input.split("\\|")));
        this.rules.addWay(result, count, choices, Collections.emptyList(), Collections.emptyMap());
    }

    @Test
    public void craftedThingsKeepThreeQuarters() {
        this.known.put("ingot", of("metallum", 4));
        craft("block", 1, "ingot", "ingot", "ingot", "ingot", "ingot", "ingot", "ingot", "ingot", "ingot");
        craft("bars", 16, "ingot", "ingot", "ingot", "ingot", "ingot", "ingot");
        Map<String, Map<String, Integer>> found = this.rules.solve();
        assertEquals(of("metallum", 27), found.get("block"));
        assertEquals(of("metallum", 1), found.get("bars"));
    }

    @Test
    public void roundingLeavesOnePointOfTheMainAspect() {
        Map<String, Integer> flower = new HashMap<>();
        flower.put("herba", 2);
        flower.put("sensus", 1);
        this.known.put("flower", flower);
        craft("dye", 4, "flower");
        assertEquals(
            of("herba", 1),
            this.rules.solve()
                .get("dye"));
    }

    @Test
    public void cheapestRecipeAndCheapestIngredientCount() {
        this.known.put("gold", of("lucrum", 20));
        this.known.put("wood", of("arbor", 4));
        this.known.put("log", of("arbor", 8));
        craft("box", 1, "gold");
        craft("box", 1, "log|wood", "wood");
        assertEquals(
            of("arbor", 6),
            this.rules.solve()
                .get("box"));
    }

    @Test
    public void recipesThatLeadBackDoNotHinder() {
        this.known.put("chunk", of("terra", 4));
        craft("ingot", 9, "block");
        craft("block", 1, "ingot", "ingot", "ingot", "ingot", "ingot", "ingot", "ingot", "ingot", "ingot");
        craft("ingot", 1, "chunk");
        craft("alone", 2, "alone");
        Map<String, Map<String, Integer>> found = this.rules.solve();
        assertEquals(of("terra", 3), found.get("ingot"));
        assertEquals(of("terra", 20), found.get("block"));
        assertNull(found.get("alone"));
    }

    @Test
    public void bucketsStayAndTwinsAreWorthTheSame() {
        this.known.put("bucket", of("metallum", 8));
        Map<String, Integer> milk = new HashMap<>(of("metallum", 8));
        milk.put("fames", 4);
        this.known.put("milk", milk);
        this.rules.addWay(
            "cheese",
            1,
            Collections.singletonList(Collections.singletonList("milk")),
            Collections.singletonList("bucket"),
            of("ignis", 1));
        this.rules.addTwin("old_cheese", "cheese");
        craft("sandwich", 1, "old_cheese", "unknown");
        Map<String, Map<String, Integer>> found = this.rules.solve();
        Map<String, Integer> cheese = new HashMap<>(of("fames", 3));
        cheese.put("ignis", 1);
        assertEquals(cheese, found.get("cheese"));
        assertEquals(cheese, found.get("old_cheese"));
        assertEquals(of("fames", 2), found.get("sandwich"));
    }

    @Test
    public void materialsAreOnTheScaleOfThaumcraft() {
        MaterialAspects.getAll()
            .forEach((name, aspects) -> {
                checkAspects(name, aspects);
                int size = aspects.values()
                    .stream()
                    .mapToInt(Integer::intValue)
                    .sum();
                assertTrue(name + " has " + size, size <= 20);
            });
    }

    @Test
    public void thingsThatGrowHaveNoMoreThanATraceOfRareAspects() {
        for (String name : ("kelp seagrass sea_pickle coral_plant moss_block bamboo azalea spore_blossom big_dripleaf "
            + "crimson_fungus warped_fungus nether_wart_block warped_wart_block shroomlight chorus_flower chorus_fruit "
            + "amethyst_cluster amethyst_shard resin_clump honeycomb glow_berries sweet_berries basalt crying_obsidian "
            + "pointed_dripstone closed_eyeblossom open_eyeblossom prismarine_shard").split(" ")) {
            Map<String, Integer> aspects = MaterialAspects.getAll()
                .get(name);
            for (String rare : RARE) assertTrue(name + " " + rare, aspects.getOrDefault(rare, 0) <= 1);
        }
    }

    @Test
    public void everyMobHasAspects() throws IOException {
        Pattern entry = Pattern.compile("^entity\\.retromcrenewed\\.([^.=]+)\\.name=");
        int mobs = 0;
        for (String line : Files.readAllLines(
            Paths.get("src/main/resources/assets/retromcrenewed/lang/en_US.lang"),
            StandardCharsets.UTF_8)) {
            Matcher matcher = entry.matcher(line);
            if (!matcher.find() || "boat_seat".equals(matcher.group(1))) continue;
            checkAspects(matcher.group(1), MobAspects.of(matcher.group(1)));
            mobs++;
        }
        assertTrue(mobs > 80);
        assertTrue(
            MobAspects.of("boat_seat")
                .isEmpty());
    }

    private static void checkAspects(String name, Map<String, Integer> aspects) {
        assertFalse(name, aspects.isEmpty());
        aspects.forEach((aspect, amount) -> assertTrue(name + " " + aspect, VALID.contains(aspect) && amount > 0));
    }
}
