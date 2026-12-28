package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Counts what comes out of many tries, to find out how often and how many. */
public final class LootTally {

    /** One kind of thing. */
    public static final class Line {

        private final ItemStack item;
        private int hits;
        private int min = Integer.MAX_VALUE;
        private int max;

        private Line(ItemStack item) {
            this.item = item.copy();
            this.item.stackSize = 1;
        }

        public ItemStack getItem() {
            return this.item;
        }

        /** The least when there is any at all. */
        public int getMin() {
            return this.min;
        }

        public int getMax() {
            return this.max;
        }
    }

    private final Map<Object, Line> lines = new LinkedHashMap<>();
    private int tries;

    /** @param content everything that came out of one try */
    public void add(Collection<ItemStack> content) {
        this.tries++;
        Map<Object, Integer> counts = new LinkedHashMap<>();
        for (ItemStack stack : content) {
            if (stack == null || stack.getItem() == null || stack.stackSize <= 0) continue;
            Object kind = kindOf(stack);
            this.lines.computeIfAbsent(kind, key -> new Line(stack));
            counts.merge(kind, stack.stackSize, Integer::sum);
        }
        counts.forEach((kind, count) -> {
            Line line = this.lines.get(kind);
            line.hits++;
            line.min = Math.min(line.min, count);
            line.max = Math.max(line.max, count);
        });
    }

    /** Worn and enchanted tools are the same thing. */
    public static Object kindOf(ItemStack stack) {
        Item item = stack.getItem();
        int damage = item.isDamageable() ? 0 : stack.getItemDamage();
        List<Object> kind = new ArrayList<>();
        kind.add(item);
        kind.add(damage);
        return kind;
    }

    /** From 0 to 1. */
    public double getChance(Line line) {
        return (double) line.hits / this.tries;
    }

    public Collection<Line> getLines() {
        return this.lines.values();
    }

    /** Null if it never came. */
    public Line find(ItemStack stack) {
        return this.lines.get(kindOf(stack));
    }
}
