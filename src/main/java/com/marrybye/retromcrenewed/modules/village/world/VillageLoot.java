package com.marrybye.retromcrenewed.modules.village.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.potions.PotionType;
import com.marrybye.retromcrenewed.modules.village.trade.TradeItems;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;

/**
 * Loot tables of 26.4 for the chests of villages and other structures without the items that 1.7.10 and the installed
 * mods do not have.
 */
public final class VillageLoot {

    private static final class Entry {

        /** Item, or null for nothing. */
        private final ItemStack stack;
        private final int weight;
        private final int min;
        private final int max;

        /** What else is done to the item: enchanting, wearing out. */
        private final List<BiFunction<ItemStack, Random, ItemStack>> modifiers = new ArrayList<>();

        private Entry(ItemStack stack, int weight, int min, int max) {
            this.stack = stack;
            this.weight = weight;
            this.min = min;
            this.max = max;
        }
    }

    private static final class Pool {

        private final List<Entry> entries = new ArrayList<Entry>();
        private int minRolls;
        private int maxRolls;
        private int totalWeight;
    }

    private static final Map<String, ItemStack> RENAMED = new HashMap<String, ItemStack>();
    private static final Map<String, List<Pool>> CACHE = new HashMap<String, List<Pool>>();

    static {
        RENAMED.put("dandelion", new ItemStack(Blocks.yellow_flower));
        RENAMED.put("poppy", new ItemStack(Blocks.red_flower));
        RENAMED.put("spruce_sign", new ItemStack(Items.sign));
        RENAMED.put("short_grass", new ItemStack(Blocks.tallgrass, 1, 1));
        RENAMED.put("fern", new ItemStack(Blocks.tallgrass, 1, 2));
        RENAMED.put("tall_grass", new ItemStack(Blocks.double_plant, 1, 2));
        RENAMED.put("large_fern", new ItemStack(Blocks.double_plant, 1, 3));
        RENAMED.put("dead_bush", new ItemStack(Blocks.deadbush));
        RENAMED.put("white_wool", new ItemStack(Blocks.wool));
        RENAMED.put("gray_wool", new ItemStack(Blocks.wool, 1, 7));
        RENAMED.put("light_gray_wool", new ItemStack(Blocks.wool, 1, 8));
        RENAMED.put("brown_wool", new ItemStack(Blocks.wool, 1, 12));
        RENAMED.put("black_wool", new ItemStack(Blocks.wool, 1, 15));
        RENAMED.put("lapis_lazuli", new ItemStack(Items.dye, 1, 4));
        RENAMED.put("cod", new ItemStack(Items.fish));
        RENAMED.put("salmon", new ItemStack(Items.fish, 1, 1));
        RENAMED.put("stone_bricks", new ItemStack(Blocks.stonebrick));
        RENAMED.put("snow_block", new ItemStack(Blocks.snow));
        RENAMED.put("map", new ItemStack(Items.map));
        RENAMED.put("enchanted_golden_apple", new ItemStack(Items.golden_apple, 1, 1));
        RENAMED.put("glistering_melon_slice", new ItemStack(Items.speckled_melon));
        String[] flowers = { "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip",
            "pink_tulip", "oxeye_daisy" };
        for (int i = 0; i < flowers.length; i++) RENAMED.put(flowers[i], new ItemStack(Blocks.red_flower, 1, i + 1));
        String[] woods = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak" };
        for (int i = 0; i < woods.length; i++) {
            RENAMED.put(woods[i] + "_sapling", new ItemStack(Blocks.sapling, 1, i));
            RENAMED.put(woods[i] + "_log", new ItemStack(i < 4 ? Blocks.log : Blocks.log2, 1, i & 3));
        }
        for (int i = 0; i < DyeColors.COUNT; i++)
            RENAMED.put(DyeColors.getName(i) + "_dye", new ItemStack(Items.dye, 1, 15 - i));
        RENAMED.put("podzol", new ItemStack(Blocks.dirt, 1, 2));
        RENAMED.put("red_sand", new ItemStack(Blocks.sand, 1, 1));
        RENAMED.put("lily_pad", new ItemStack(Blocks.waterlily));
        RENAMED.put("sugar_cane", new ItemStack(Items.reeds));
        RENAMED.put("cobweb", new ItemStack(Blocks.web));
    }

    private VillageLoot() {}

    /** @param table name of the loot table without its folder */
    static void fill(IInventory chest, Random random, String table) {
        fillFrom(chest, random, "village/" + table);
    }

    /** @param table path below the folder loot */
    public static void fillFrom(IInventory chest, Random random, String table) {
        List<Pool> pools = CACHE.get(table);
        if (pools == null) {
            pools = read(JsonData.read("loot/" + table));
            CACHE.put(table, pools);
        }
        for (Pool pool : pools) {
            int rolls = pool.minRolls + random.nextInt(pool.maxRolls - pool.minRolls + 1);
            for (int i = 0; i < rolls && pool.totalWeight > 0; ++i) {
                roll(chest, random, pool);
            }
        }
    }

    private static void roll(IInventory chest, Random random, Pool pool) {
        int pick = random.nextInt(pool.totalWeight);
        for (Entry entry : pool.entries) {
            pick -= entry.weight;
            if (pick < 0) {
                if (entry.stack != null) {
                    ItemStack stack = entry.stack.copy();
                    stack.stackSize = entry.min + random.nextInt(entry.max - entry.min + 1);
                    for (BiFunction<ItemStack, Random, ItemStack> modifier : entry.modifiers)
                        stack = modifier.apply(stack, random);
                    StructureLoot.put(chest, random, stack);
                }
                return;
            }
        }
    }

    private static List<Pool> read(JsonObject table) {
        List<Pool> pools = new ArrayList<Pool>();
        for (JsonElement element : table.getAsJsonArray("pools")) {
            JsonObject json = element.getAsJsonObject();
            Pool pool = new Pool();
            int[] rolls = readRange(json.get("rolls"));
            pool.minRolls = rolls[0];
            pool.maxRolls = rolls[1];
            for (JsonElement choice : json.getAsJsonArray("entries")) {
                JsonObject entry = choice.getAsJsonObject();
                boolean isNothing = "empty".equals(
                    JsonData.stripDomain(
                        entry.get("type")
                            .getAsString()));
                ItemStack stack = isNothing ? null
                    : findItem(
                        JsonData.stripDomain(
                            entry.get("name")
                                .getAsString()));
                if (stack == null && !isNothing) {
                    continue;
                }
                int weight = entry.has("weight") ? entry.get("weight")
                    .getAsInt() : 1;
                List<JsonObject> modifiers = getModifiers(entry);
                int[] count = { 1, 1 };
                for (JsonObject modifier : modifiers) {
                    if (modifier.has("count")) {
                        count = readRange(modifier.get("count"));
                    }
                }
                Entry result = new Entry(stack, weight, count[0], count[1]);
                for (JsonObject modifier : modifiers) {
                    addModifier(result, modifier);
                }
                pool.entries.add(result);
                pool.totalWeight += weight;
            }
            pools.add(pool);
        }
        return pools;
    }

    private static List<JsonObject> getModifiers(JsonObject entry) {
        List<JsonObject> modifiers = new ArrayList<JsonObject>();
        JsonElement json = entry.get("modifier");
        if (json != null && json.isJsonArray()) {
            for (JsonElement modifier : json.getAsJsonArray()) {
                modifiers.add(modifier.getAsJsonObject());
            }
        } else if (json != null) {
            modifiers.add(json.getAsJsonObject());
        }
        return modifiers;
    }

    private static void addModifier(Entry entry, JsonObject modifier) {
        String type = JsonData.stripDomain(
            modifier.get("type")
                .getAsString());
        if ("enchant_randomly".equals(type)) {
            boolean soulSpeed = modifier.get("options")
                .getAsString()
                .endsWith("soul_speed");
            entry.modifiers.add((stack, random) -> enchant(stack, random, soulSpeed));
        } else if ("enchant_with_levels".equals(type)) {
            int[] levels = readRange(modifier.get("levels"));
            entry.modifiers.add(
                (stack, random) -> EnchantmentHelper
                    .addRandomEnchantment(random, stack, levels[0] + random.nextInt(levels[1] - levels[0] + 1)));
        } else if ("set_potion".equals(type)) {
            String potion = JsonData.stripDomain(
                modifier.get("id")
                    .getAsString());
            entry.modifiers.add((stack, random) -> getPotion(potion));
        } else if ("set_damage".equals(type)) {
            // The part of the durability that is left.
            JsonObject range = modifier.getAsJsonObject("damage");
            float min = range.get("min")
                .getAsFloat();
            float max = range.get("max")
                .getAsFloat();
            entry.modifiers.add((stack, random) -> {
                float left = min + random.nextFloat() * (max - min);
                stack.setItemDamage((int) ((1 - left) * stack.getMaxDamage()));
                return stack;
            });
        }
    }

    private static ItemStack getPotion(String name) {
        return switch (name) {
            case "healing" -> new ItemStack(Items.potionitem, 1, 8261);
            case "night_vision" -> new ItemStack(Items.potionitem, 1, 8230);
            case "swiftness" -> new ItemStack(Items.potionitem, 1, 8194);
            case "leaping" -> PotionType.LEAPING.create(false);
            default -> throw new IllegalArgumentException("Unknown potion " + name);
        };
    }

    /** EnchantRandomlyFunction. Soul speed belongs to the Nether and is only found where the table names it. */
    private static ItemStack enchant(ItemStack stack, Random random, boolean soulSpeed) {
        boolean book = stack.getItem() == Items.book;
        List<Enchantment> choices = new ArrayList<Enchantment>();
        for (Enchantment enchantment : Enchantment.enchantmentsList) {
            if (enchantment != null && enchantment.getName()
                .endsWith("soul_speed") == soulSpeed && (book || enchantment.canApply(stack))) {
                choices.add(enchantment);
            }
        }
        if (choices.isEmpty()) {
            return stack;
        }
        Enchantment enchantment = choices.get(random.nextInt(choices.size()));
        int level = 1 + random.nextInt(enchantment.getMaxLevel());
        if (!book) {
            stack.addEnchantment(enchantment, level);
            return stack;
        }
        ItemStack enchanted = new ItemStack(Items.enchanted_book);
        Items.enchanted_book.addEnchantment(enchanted, new EnchantmentData(enchantment, level));
        return enchanted;
    }

    private static int[] readRange(JsonElement number) {
        if (number.isJsonPrimitive()) {
            return new int[] { number.getAsInt(), number.getAsInt() };
        }
        JsonObject range = number.getAsJsonObject();
        return new int[] { range.get("min")
            .getAsInt(),
            range.get("max")
                .getAsInt() };
    }

    public static ItemStack findItem(String name) {
        ItemStack renamed = RENAMED.get(name);
        if (renamed != null) {
            return renamed;
        }
        if ("barrel".equals(name) && WorkstationBlocks.barrel != null) {
            return new ItemStack(WorkstationBlocks.barrel);
        }
        if (Item.itemRegistry.getObject("minecraft:" + name) instanceof Item vanilla) return new ItemStack(vanilla);
        ItemStack own = ModernItems.find(name, 1);
        return own != null ? own : TradeItems.getModern(name, 1, null);
    }
}
