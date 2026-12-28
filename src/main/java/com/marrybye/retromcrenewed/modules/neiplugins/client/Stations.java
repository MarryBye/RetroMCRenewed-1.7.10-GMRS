package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.LanguageRegistry;

/** Finds the machine whose recipes a page shows. The plugins do not tell it, but both have the same name. */
final class Stations {

    private Stations() {}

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
