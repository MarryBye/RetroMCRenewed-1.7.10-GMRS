package com.marrybye.retromcrenewed.common.client.gui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.ItemStack;

/**
 * 1.7.10 lists the items of a creative tab in the order of their registration, which puts everything of the mod behind
 * vanilla. This sorts the vanilla tabs like those of 26.4. Items that are not in the list, such as those of other mods,
 * follow in their own order.
 */
public final class CreativeOrder {

    private static final String FILE = "/assets/retromcrenewed/creative/order.txt";
    private static final String TAB = "# ";
    /** All spawn eggs stand where the list has those of vanilla. */
    private static final String VANILLA_EGG = "item.monsterPlacer";
    private static final String OUR_EGGS = "item.retromcrenewed.spawn_egg.";

    private static Map<String, Map<String, Integer>> tabs;

    private CreativeOrder() {}

    public static void sort(String tab, List<ItemStack> stacks) {
        if (tabs == null) tabs = read();
        Map<String, Integer> places = tabs.get(tab);
        if (places == null) return;
        stacks.sort(
            Comparator.comparingInt((ItemStack stack) -> places.getOrDefault(getName(stack), Integer.MAX_VALUE))
                .thenComparing(stack -> getName(stack).equals(VANILLA_EGG) ? stack.getDisplayName() : ""));
    }

    private static String getName(ItemStack stack) {
        String name = String.valueOf(stack.getUnlocalizedName());
        return name.startsWith(OUR_EGGS) ? VANILLA_EGG : name;
    }

    private static Map<String, Map<String, Integer>> read() {
        Map<String, Map<String, Integer>> result = new HashMap<>();
        try (InputStream stream = CreativeOrder.class.getResourceAsStream(FILE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            Map<String, Integer> places = Collections.emptyMap();
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (line.startsWith(TAB)) result.put(line.substring(TAB.length()), places = new HashMap<>());
                else if (!line.isEmpty()) places.put(line, places.size());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + FILE, e);
        }
        return result;
    }
}
