package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.LanguageRegistry;

/** Finds the machine whose recipes a page shows. The plugins do not tell it, but both have the same name. */
final class Stations {

    /** Pages whose name is not the one of their machine: the class of the plugin, then the items. */
    private static final String LIST = "/assets/retromcrenewed/nei/stations.txt";
    private static Map<String, List<ItemStack>> listed;

    private Stations() {}

    /** @param plugin its class in small letters */
    static List<ItemStack> getListed(String plugin) {
        if (listed == null) listed = read();
        return listed.getOrDefault(plugin, Collections.emptyList());
    }

    private static Map<String, List<ItemStack>> read() {
        Map<String, List<ItemStack>> stations = new HashMap<>();
        try (Scanner lines = new Scanner(Stations.class.getResourceAsStream(LIST), "UTF-8")) {
            while (lines.hasNextLine()) {
                String line = lines.nextLine();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] words = line.split(" ");
                List<ItemStack> items = new ArrayList<>();
                for (int i = 1; i < words.length; i++) {
                    String[] parts = words[i].split("@");
                    Item item = (Item) Item.itemRegistry.getObject(parts[0]);
                    if (item != null)
                        items.add(new ItemStack(item, 1, parts.length > 1 ? Integer.parseInt(parts[1]) : 0));
                }
                if (!items.isEmpty()) stations.put(words[0], items);
            }
        }
        return stations;
    }

    /** @return null if nothing has this name */
    static ItemStack find(String page, List<ItemStack> items) {
        ItemStack found = find(items, stack -> page.equalsIgnoreCase(stack.getDisplayName()));
        // Some plugins are only in English, whatever language the player has.
        if (found == null) found = find(
            items,
            stack -> page.equalsIgnoreCase(
                LanguageRegistry.instance()
                    .getStringLocalization(stack.getUnlocalizedName() + ".name", "en_US")));
        String letters = toLetters(page);
        if (found == null && letters.length() > 3)
            found = find(items, stack -> isKeyOf(stack.getUnlocalizedName(), letters));
        return found;
    }

    private static ItemStack find(List<ItemStack> items, Function<ItemStack, Boolean> fits) {
        for (ItemStack stack : items) {
            try {
                if (fits.apply(stack)) return stack;
            } catch (RuntimeException e) {
                // There is no such variant.
            }
        }
        return null;
    }

    /** {@code ic2.blockMacerator} for "Macerator". */
    static boolean isKeyOf(String key, String letters) {
        return toLetters(key).endsWith(letters);
    }

    static String toLetters(String text) {
        return text.toLowerCase(Locale.ROOT)
            .replaceAll("[^\\p{L}]", "");
    }
}
