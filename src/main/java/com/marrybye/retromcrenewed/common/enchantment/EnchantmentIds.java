package com.marrybye.retromcrenewed.common.enchantment;

import net.minecraft.enchantment.Enchantment;

/** Finds ids for the enchantments of all modules, so that no two of them take the same one. */
public final class EnchantmentIds {

    /** Ids the game and most mods leave alone, then those above the game's own, then the rest. */
    private static final int[][] SEARCH = { { 128, 256 }, { 64, 128 }, { 1, 64 } };

    private EnchantmentIds() {}

    public static boolean isValid(int id) {
        return id >= 0 && id < Enchantment.enchantmentsList.length;
    }

    public static boolean isFree(int id) {
        return isValid(id) && Enchantment.enchantmentsList[id] == null;
    }

    /**
     * The wanted id while nothing uses it, otherwise a free one. An enchantment takes its id in its constructor, so
     * it has to be created before the next call.
     *
     * @return -1 when every id is taken
     */
    public static int allocate(int wanted) {
        if (isFree(wanted)) return wanted;
        for (int[] range : SEARCH) {
            for (int id = range[0]; id < range[1]; id++) {
                if (isFree(id)) return id;
            }
        }
        return -1;
    }
}
