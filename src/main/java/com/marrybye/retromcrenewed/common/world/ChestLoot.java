package com.marrybye.retromcrenewed.common.world;

import java.util.Random;

import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import org.apache.commons.lang3.ArrayUtils;

/**
 * Loot of 26.4 in the chests of 1.7.10. Their lists have other sums of weights and no pools of their own, so things are
 * added by how often they are found.
 */
public final class ChestLoot {

    /** Forge has no category for these chests. */
    public static final String NETHER_FORTRESS = "netherFortress";
    /** 2 to 5 stacks. */
    private static final double FORTRESS_STACKS = 3.5D;

    /** Sum of the weights of 1.7.10 in these chests. */
    private static final int FORTRESS_WEIGHT = 71;

    private static WeightedRandomChestContent[] fortressItems = {};

    private ChestLoot() {}

    /** @param share part of all stacks in these chests */
    public static void add(String category, ItemStack stack, int min, int max, double share) {
        boolean fortress = NETHER_FORTRESS.equals(category);
        int total = fortress ? FORTRESS_WEIGHT + WeightedRandom.getTotalWeight(fortressItems)
            : WeightedRandom.getTotalWeight(ChestGenHooks.getItems(category, new Random()));
        WeightedRandomChestContent content = new WeightedRandomChestContent(stack, min, max, getWeight(total, share));
        if (fortress) fortressItems = ArrayUtils.add(fortressItems, content);
        else ChestGenHooks.addItem(category, content);
    }

    /** @param chance how many of the chests have it */
    public static void addToChests(String category, ItemStack stack, int count, double chance) {
        add(category, stack, count, count, chance / getAverageStacks(category));
    }

    static int getWeight(int total, double share) {
        return (int) Math.max(1, Math.round(total * share / (1 - share)));
    }

    public static WeightedRandomChestContent[] addFortressItems(WeightedRandomChestContent[] items) {
        return ArrayUtils.addAll(items, fortressItems);
    }

    private static double getAverageStacks(String category) {
        if (NETHER_FORTRESS.equals(category)) return FORTRESS_STACKS;
        ChestGenHooks info = ChestGenHooks.getInfo(category);
        return Math.max(1, (info.getMin() + Math.max(info.getMin(), info.getMax() - 1)) / 2.0D);
    }
}
