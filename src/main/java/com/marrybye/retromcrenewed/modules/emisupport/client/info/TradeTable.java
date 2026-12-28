package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

import com.marrybye.retromcrenewed.api.village.TradeGenerator;
import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.modules.village.trade.WanderingTrades;

/**
 * What villagers trade. An offer is made by code when a villager gets it, with random things and prices in it, so it is
 * made many times to see what it may be.
 */
public final class TradeTable {

    /** What one offer may be. */
    public static final class Offer {

        /** Null for wandering traders. */
        public final VillagerProfession profession;
        /** From 1 to 5, or 0. */
        public final int level;
        /** Clothes of the villagers that have it. Empty if all have it. */
        public final List<VillagerBiomeType> biomes = new ArrayList<>();
        public final List<MerchantRecipe> examples;
        /** Of a wandering trader having it. */
        public final double chance;

        private Offer(VillagerProfession profession, int level, List<MerchantRecipe> examples, double chance) {
            this.profession = profession;
            this.level = level;
            this.examples = examples;
            this.chance = chance;
        }
    }

    private static final int TRIES = 80;
    /** Trades never change after the game has started. */
    private static List<Offer> offers;

    private TradeTable() {}

    public static synchronized List<Offer> getAll() {
        if (offers != null) return offers;
        List<Offer> found = new ArrayList<>();
        EntityVillager villager = new EntityVillager(MobLoot.getWorld());
        for (VillagerProfession profession : VillagerProfession.values()) {
            for (int level = 1; level <= VillagerProfession.MAX_LEVEL; level++)
                for (TradeGenerator trade : profession.getTrades(level))
                    found.addAll(find(profession, level, trade, villager));
        }
        Random random = new Random(0);
        for (WanderingTrades.Pool pool : WanderingTrades.Pool.values()) {
            List<MerchantRecipe> all = pool.getAll(random);
            double chance = Math.min(1, (double) pool.count / all.size());
            for (MerchantRecipe offer : all) found.add(new Offer(null, 0, Collections.singletonList(offer), chance));
        }
        return offers = found;
    }

    private static List<Offer> find(VillagerProfession profession, int level, TradeGenerator trade,
        EntityVillager villager) {
        Map<Object, Offer> found = new LinkedHashMap<>();
        for (VillagerBiomeType biome : VillagerBiomeType.values()) {
            // Offers with other prices are other offers, those with other goods for the same price are one.
            Map<Object, List<MerchantRecipe>> byPrice = new LinkedHashMap<>();
            for (int i = 0; i < TRIES; i++) {
                MerchantRecipe offer = make(trade, villager, biome, level, i);
                if (offer != null) byPrice
                    .computeIfAbsent(
                        Arrays.asList(kindOf(offer.getItemToBuy()), kindOf(offer.getSecondItemToBuy())),
                        key -> new ArrayList<>())
                    .add(offer);
            }
            byPrice.forEach((price, examples) -> {
                Set<Object> goods = new HashSet<>();
                for (MerchantRecipe example : examples) goods.add(kindOf(example.getItemToSell()));
                found.computeIfAbsent(
                    Arrays.asList(price, goods),
                    key -> new Offer(profession, level, examples, 1)).biomes.add(biome);
            });
        }
        for (Offer offer : found.values())
            if (offer.biomes.size() == VillagerBiomeType.values().length) offer.biomes.clear();
        return new ArrayList<>(found.values());
    }

    /** The same number gives the same offer in every biome that does not matter to it. */
    private static MerchantRecipe make(TradeGenerator trade, EntityVillager villager, VillagerBiomeType biome,
        int level, int number) {
        try {
            MerchantRecipe offer = trade.generate(villager, biome, level, new Random(number * 7919L));
            return offer == null || offer.getItemToBuy() == null || offer.getItemToSell() == null ? null : offer;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Object kindOf(ItemStack stack) {
        return stack == null ? null : LootTally.kindOf(stack);
    }
}
