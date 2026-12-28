package com.marrybye.retromcrenewed.modules.ocean.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.ocean.OceanItems;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemTreasureMap;

public final class OceanLoot {

    private interface StackFactory {

        ItemStack create(Random random);
    }

    private OceanLoot() {}

    /** All these chests, for those who want to know what is in them. */
    public static void describe() {
        describe("ocean_ruin_big", (chest, random) -> fillRuinChest(chest, random, true));
        describe("ocean_ruin_small", (chest, random) -> fillRuinChest(chest, random, false));
        describe("shipwreck_map", OceanLoot::fillShipwreckMap);
        describe("shipwreck_treasure", OceanLoot::fillShipwreckTreasure);
        describe("shipwreck_supply", OceanLoot::fillShipwreckSupply);
        describe("buried_treasure", OceanLoot::fillBuriedTreasure);
    }

    private static void describe(String name, BiConsumer<TileEntityChest, Random> fill) {
        LootSources.add(LootSource.of("retromcrenewed." + name, () -> new ItemStack(Blocks.chest), random -> {
            TileEntityChest chest = new TileEntityChest();
            fill.accept(chest, random);
            return LootSource.getContent(chest);
        }));
    }

    public static void fillRuinChest(TileEntityChest chest, Random random, boolean large) {
        clear(chest);
        if (large) {
            int rolls = 2 + random.nextInt(7);
            for (int i = 0; i < rolls; i++) {
                int roll = random.nextInt(33);
                if (roll < 10) put(chest, random, new ItemStack(Items.coal, 1 + random.nextInt(4)));
                else if (roll < 20) put(chest, random, new ItemStack(Items.gold_nugget, 1 + random.nextInt(3)));
                else if (roll < 21) put(chest, random, new ItemStack(Items.emerald));
                else if (roll < 23) put(chest, random, ModernItems.find("stone_spear", 1));
                else put(chest, random, new ItemStack(Items.wheat, 2 + random.nextInt(2)));
            }
            int special = random.nextInt(23);
            if (special < 1) put(chest, random, new ItemStack(Items.golden_apple));
            else if (special < 6) put(chest, random, enchantRandomly(Items.book, random));
            else if (special < 7) put(chest, random, new ItemStack(Items.leather_chestplate));
            else if (special < 8) put(chest, random, new ItemStack(Items.golden_helmet));
            else if (special < 13) put(chest, random, enchantRandomly(Items.fishing_rod, random));
            else {
                ItemStack map = createTreasureMap(chest);
                if (map != null) put(chest, random, map);
            }
            return;
        }
        int rolls = 2 + random.nextInt(7);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(30);
            if (roll < 10) put(chest, random, new ItemStack(Items.coal, 1 + random.nextInt(4)));
            else if (roll < 12) put(chest, random, new ItemStack(Items.stone_axe));
            else if (roll < 14) put(chest, random, ModernItems.find("stone_spear", 1));
            else if (roll < 19) put(chest, random, new ItemStack(Items.rotten_flesh));
            else if (roll < 20) put(chest, random, new ItemStack(Items.emerald));
            else put(chest, random, new ItemStack(Items.wheat, 2 + random.nextInt(2)));
        }
        int special = random.nextInt(12);
        if (special < 1) put(chest, random, new ItemStack(Items.leather_chestplate));
        else if (special < 2) put(chest, random, new ItemStack(Items.golden_helmet));
        else if (special < 7) put(chest, random, enchantRandomly(Items.fishing_rod, random));
        else {
            ItemStack map = createTreasureMap(chest);
            if (map != null) put(chest, random, map);
        }
    }

    public static void fillShipwreckMap(TileEntityChest chest, Random random) {
        clear(chest);
        addTrim(chest, random);
        ItemStack treasureMap = createTreasureMap(chest);
        if (treasureMap != null) putRandomSlot(chest, random, treasureMap);
        for (int i = 0; i < 3; i++) {
            int roll = random.nextInt(38);
            if (roll < 1) put(chest, random, new ItemStack(Items.compass));
            else if (roll < 2) put(chest, random, new ItemStack(Items.map));
            else if (roll < 3) put(chest, random, new ItemStack(Items.clock));
            else if (roll < 23) put(chest, random, new ItemStack(Items.paper, 1 + random.nextInt(10)));
            else if (roll < 33) put(chest, random, new ItemStack(Items.feather, 1 + random.nextInt(5)));
            else put(chest, random, new ItemStack(Items.book, 1 + random.nextInt(5)));
        }
    }

    public static void fillShipwreckTreasure(TileEntityChest chest, Random random) {
        clear(chest);
        addTrim(chest, random);
        int rolls = 3 + random.nextInt(4);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(150);
            if (roll < 90) put(chest, random, new ItemStack(Items.iron_ingot, 1 + random.nextInt(5)));
            else if (roll < 100) put(chest, random, new ItemStack(Items.gold_ingot, 1 + random.nextInt(5)));
            else if (roll < 140) put(chest, random, new ItemStack(Items.emerald, 1 + random.nextInt(5)));
            else if (roll < 145) put(chest, random, new ItemStack(Items.diamond));
            else put(chest, random, new ItemStack(Items.experience_bottle));
        }
        int nuggetRolls = 2 + random.nextInt(4);
        for (int i = 0; i < nuggetRolls; i++) {
            int roll = random.nextInt(30);
            if (roll < 10) put(chest, random, new ItemStack(Items.gold_nugget, 1 + random.nextInt(10)));
            else put(chest, random, new ItemStack(Items.dye, 1 + random.nextInt(10), 4));
        }
    }

    public static void fillShipwreckSupply(TileEntityChest chest, Random random) {
        clear(chest);
        addTrim(chest, random);
        int rolls = 3 + random.nextInt(8);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(65);
            if (roll < 8) put(chest, random, new ItemStack(Items.paper, 1 + random.nextInt(12)));
            else if (roll < 15) put(chest, random, new ItemStack(Items.potato, 2 + random.nextInt(5)));
            else if (roll < 22) put(chest, random, new ItemStack(Items.poisonous_potato, 2 + random.nextInt(5)));
            else if (roll < 29) put(chest, random, new ItemStack(Items.carrot, 4 + random.nextInt(5)));
            else if (roll < 36) put(chest, random, new ItemStack(Items.wheat, 8 + random.nextInt(14)));
            else if (roll < 42) put(chest, random, new ItemStack(Items.coal, 2 + random.nextInt(7)));
            else if (roll < 47) put(chest, random, new ItemStack(Items.rotten_flesh, 5 + random.nextInt(20)));
            else if (roll < 49) put(chest, random, new ItemStack(Blocks.pumpkin, 1 + random.nextInt(3)));
            else if (roll < 52) put(chest, random, new ItemStack(Items.gunpowder, 1 + random.nextInt(5)));
            else if (roll < 53) put(chest, random, new ItemStack(Blocks.tnt, 1 + random.nextInt(2)));
            else if (roll < 56) put(chest, random, enchantRandomly(Items.leather_helmet, random));
            else if (roll < 59) put(chest, random, enchantRandomly(Items.leather_chestplate, random));
            else if (roll < 62) put(chest, random, enchantRandomly(Items.leather_leggings, random));
            else put(chest, random, enchantRandomly(Items.leather_boots, random));
        }
    }

    /** Every chest of a shipwreck. */
    private static void addTrim(TileEntityChest chest, Random random) {
        if (random.nextInt(6) == 0) put(chest, random, ModernItems.find("coast_armor_trim_smithing_template", 2));
    }

    public static void fillBuriedTreasure(TileEntityChest chest, Random random) {
        clear(chest);
        putRandomSlot(chest, random, new ItemStack(OceanItems.heartOfTheSea));
        int rolls = 5 + random.nextInt(4);
        for (int i = 0; i < rolls; i++) {
            int roll = random.nextInt(35);
            if (roll < 20) put(chest, random, new ItemStack(Items.iron_ingot, 1 + random.nextInt(4)));
            else if (roll < 30) put(chest, random, new ItemStack(Items.gold_ingot, 1 + random.nextInt(4)));
            else put(chest, random, new ItemStack(Blocks.tnt, 1 + random.nextInt(2)));
        }
        int valuableRolls = 1 + random.nextInt(3);
        for (int i = 0; i < valuableRolls; i++) {
            int roll = random.nextInt(15);
            if (roll < 5) put(chest, random, new ItemStack(Items.emerald, 4 + random.nextInt(5)));
            else if (roll < 10) put(chest, random, new ItemStack(Items.diamond, 1 + random.nextInt(2)));
            else put(chest, random, new ItemStack(OceanItems.prismarineCrystals, 1 + random.nextInt(5)));
        }
        if (random.nextInt(2) == 0) {
            int equipment = random.nextInt(3);
            if (equipment == 0) put(chest, random, new ItemStack(Items.leather_chestplate));
            else put(
                chest,
                random,
                equipment == 1 ? new ItemStack(Items.iron_sword) : ModernItems.find("iron_spear", 1));
        }
        for (int i = 0; i < 2; i++) {
            put(
                chest,
                random,
                random.nextBoolean() ? new ItemStack(Items.cooked_fished, 2 + random.nextInt(3), 0)
                    : new ItemStack(Items.cooked_fished, 2 + random.nextInt(3), 1));
        }
        int potions = random.nextInt(3);
        for (int i = 0; i < potions; i++) {
            put(chest, random, new ItemStack(Items.potionitem, 1, 8205));
        }
    }

    /** 26.4 {@code enchant_randomly}: one suitable enchantment of a random level. */
    private static ItemStack enchantRandomly(Item item, Random random) {
        ItemStack stack = new ItemStack(item);
        List<Enchantment> options = new ArrayList<>();
        for (Enchantment enchantment : Enchantment.enchantmentsList) {
            if (enchantment == null) continue;
            if (item == Items.book ? enchantment.isAllowedOnBooks() : enchantment.canApply(stack)) {
                options.add(enchantment);
            }
        }
        if (options.isEmpty()) return stack;
        Enchantment enchantment = options.get(random.nextInt(options.size()));
        int level = MathHelper.getRandomIntegerInRange(random, enchantment.getMinLevel(), enchantment.getMaxLevel());
        if (item == Items.book) {
            return Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, level));
        }
        stack.addEnchantment(enchantment, level);
        return stack;
    }

    private static ItemStack createTreasureMap(TileEntityChest chest) {
        if (chest == null || OceanItems.treasureMap == null) return null;
        // Nobody has placed this chest: it is only asked what may be in it.
        if (chest.getWorldObj() == null) return new ItemStack(OceanItems.treasureMap);
        World world = chest.getWorldObj();
        OceanStructureData structureData = OceanStructureData.get(world);
        int[] target = WorldGenBuriedTreasure
            .findNearestUnclaimedTarget(world, chest.xCoord, chest.zCoord, 96, structureData);
        // The 26.4 loot tables discard the map when no treasure is in range.
        if (target == null) return null;
        structureData.claimTreasureTarget(target[0], target[1]);
        int sourceChunkX = chest.xCoord >> 4;
        int sourceChunkZ = chest.zCoord >> 4;
        int targetChunkX = target[0] >> 4;
        int targetChunkZ = target[1] >> 4;
        WorldGenBuriedTreasure.ensureGenerated(world, targetChunkX, targetChunkZ, sourceChunkX, sourceChunkZ);

        ItemStack stack = new ItemStack(OceanItems.treasureMap);
        // 26.4 ExplorationMapFunction with zoom 1
        ItemTreasureMap.draw(stack, world, target[0], target[1], 1);
        return stack;
    }

    private static void clear(TileEntityChest chest) {
        for (int slot = 0; slot < chest.getSizeInventory(); slot++) chest.setInventorySlotContents(slot, null);
    }

    private static void put(TileEntityChest chest, Random random, ItemStack stack) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int slot = random.nextInt(chest.getSizeInventory());
            if (chest.getStackInSlot(slot) == null) {
                chest.setInventorySlotContents(slot, stack);
                return;
            }
        }
    }

    private static void putRandomSlot(TileEntityChest chest, Random random, ItemStack stack) {
        put(chest, random, stack);
    }
}
