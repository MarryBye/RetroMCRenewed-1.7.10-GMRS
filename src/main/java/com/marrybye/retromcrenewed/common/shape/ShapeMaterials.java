package com.marrybye.retromcrenewed.common.shape;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/** All materials. Their number is the damage of the items, so {@link #NUMBERS} only grows at its end. */
public final class ShapeMaterials {

    static final int FIRST_FOREIGN = 1024;

    /** Own materials by number. */
    private static final List<String> NUMBERS = Arrays.asList(
        ("stone cobblestone oak spruce birch jungle acacia dark_oak crimson warped cherry bamboo bamboo_mosaic mangrove "
            + "granite polished_granite diorite polished_diorite andesite polished_andesite smooth_sandstone "
            + "mossy_cobblestone mossy_stone_brick stone_brick brick sandstone red_sandstone cut_red_sandstone "
            + "cut_sandstone smooth_red_sandstone prismarine blackstone polished_blackstone polished_blackstone_brick "
            + "red_nether_brick nether_brick smooth_quartz end_stone_brick purpur sulfur polished_sulfur sulfur_brick "
            + "cinnabar polished_cinnabar cinnabar_brick packed_ice_brick snow_brick scorched_stone scorched_stone_brick "
            + "deepslate cobbled_deepslate polished_deepslate deepslate_brick deepslate_tile tuff polished_tuff "
            + "tuff_brick calcite dripstone red_dripstone basalt smooth_basalt end_stone netherrack quartz quartz_brick "
            + "obsidian prismarine_brick dark_prismarine mud_brick packed_mud terracotta white_terracotta "
            + "orange_terracotta magenta_terracotta light_blue_terracotta yellow_terracotta lime_terracotta "
            + "pink_terracotta gray_terracotta light_gray_terracotta cyan_terracotta purple_terracotta blue_terracotta "
            + "brown_terracotta green_terracotta red_terracotta black_terracotta "
            + "polished_calcite polished_calcite_brick poplar white_wool orange_wool magenta_wool light_blue_wool "
            + "yellow_wool lime_wool pink_wool gray_wool light_gray_wool cyan_wool purple_wool blue_wool brown_wool "
            + "green_wool red_wool black_wool pale_oak resin_brick").split(" "));

    private static final Map<String, ShapeMaterial> BY_NAME = new LinkedHashMap<>();
    private static ShapeMaterial[] byNumber = new ShapeMaterial[ShapeMaterial.MAX_MATERIALS];
    /** Items in recipes, whose damage changes with the numbers of foreign materials. */
    private static final Map<ItemStack, ShapeMaterial> STACKS = Collections
        .synchronizedMap(new java.util.IdentityHashMap<>());

    private ShapeMaterials() {}

    /** Adds an own material, or returns it if another module was first. */
    public static ShapeMaterial add(String name, Block block, int meta) {
        ShapeMaterial known = BY_NAME.get(name);
        if (known != null) return known;
        int number = NUMBERS.indexOf(name);
        if (number < 0) throw new IllegalArgumentException("No number for the material " + name);
        return put(new ShapeMaterial(name, block, meta, number));
    }

    /** Adds a block of another mod, or returns null if there are too many. */
    public static ShapeMaterial addForeign(Block block, int meta) {
        String name = Block.blockRegistry.getNameForObject(block) + "/" + meta;
        ShapeMaterial known = BY_NAME.get(name);
        if (known != null) return known;
        for (int number = FIRST_FOREIGN; number < byNumber.length; number++) {
            if (byNumber[number] == null) return put(new ShapeMaterial(name, block, meta, number));
        }
        return null;
    }

    private static ShapeMaterial put(ShapeMaterial material) {
        BY_NAME.put(material.name, material);
        byNumber[material.getNumber()] = material;
        return material;
    }

    public static Collection<ShapeMaterial> getAll() {
        return BY_NAME.values();
    }

    /** The material with this damage. Never null: an unknown number is stone. */
    public static ShapeMaterial byNumber(int number) {
        ShapeMaterial origin = byNumber[number & ShapeMaterial.MAX_MATERIALS - 1];
        ShapePattern pattern = ShapePattern.byNumber(number / ShapeMaterial.MAX_MATERIALS);
        return origin == null ? getDefault() : pattern == null ? origin : origin.with(pattern);
    }

    /** By {@link ShapeMaterial#getId()}, or null for one that is not installed. */
    public static ShapeMaterial byId(String id) {
        int split = id.lastIndexOf('#');
        ShapeMaterial origin = BY_NAME.get(split < 0 ? id : id.substring(0, split));
        if (origin == null || split < 0) return origin;
        ShapePattern pattern = ShapePattern.byId(id.substring(split + 1));
        return pattern == null ? origin : origin.with(pattern);
    }

    static ShapeMaterial getDefault() {
        ShapeMaterial stone = BY_NAME.get("stone");
        return stone != null ? stone : add("stone", Blocks.stone, 0);
    }

    /** Recipes give their items here if the material may be foreign. */
    public static ItemStack follow(ItemStack stack, ShapeMaterial material) {
        if (material.isForeign()) STACKS.put(stack, material);
        return stack;
    }

    /** The names of the foreign materials by number, for the world and for clients. */
    public static Map<String, Integer> getForeignNumbers() {
        Map<String, Integer> numbers = new LinkedHashMap<>();
        for (ShapeMaterial material : BY_NAME.values()) {
            if (material.isForeign()) numbers.put(material.name, material.getNumber());
        }
        return numbers;
    }

    /**
     * Gives the foreign materials the numbers that a world has saved or a server uses. Materials that are not listed
     * get
     * free ones; numbers of missing mods stay reserved.
     */
    public static void setForeignNumbers(Map<String, Integer> numbers) {
        ShapeMaterial[] table = Arrays.copyOf(byNumber, FIRST_FOREIGN);
        table = Arrays.copyOf(table, byNumber.length);
        List<ShapeMaterial> others = new ArrayList<>();
        for (ShapeMaterial material : BY_NAME.values()) {
            if (!material.isForeign()) continue;
            Integer number = numbers.get(material.name);
            if (number == null || number < FIRST_FOREIGN || number >= table.length) others.add(material);
            else {
                material.setNumber(number);
                table[number] = material;
            }
        }
        int next = FIRST_FOREIGN;
        for (ShapeMaterial material : others) {
            while (next < table.length && (table[next] != null || numbers.containsValue(next))) next++;
            // More materials than numbers: the last ones share one, their blocks keep the name.
            int number = Math.min(next, table.length - 1);
            material.setNumber(number);
            table[number] = material;
        }
        byNumber = table;
        synchronized (STACKS) {
            STACKS.forEach((stack, material) -> stack.setItemDamage(material.getNumber()));
        }
    }
}
