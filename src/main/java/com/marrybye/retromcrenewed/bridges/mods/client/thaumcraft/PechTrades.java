package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ChestGenHooks;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.common.compat.Reading;

/** What the three kinds of pechs give for things that they value, as in ContainerPech.generateContents. */
final class PechTrades {

    private static final String PECH = "thaumcraft.common.entities.monster.EntityPech";
    private static final int MOST = 5;
    private static final int TREASURE = 4;

    private PechTrades() {}

    static void add() {
        Map<Integer, Integer> valued = Reading.getStatic(PECH, "valuedItems");
        Map<Integer, List<List<Object>>> goods = Reading.getStatic(PECH, "tradeInventory");
        goods.forEach((kind, offers) -> valued.forEach((item, value) -> {
            ItemStack price = new ItemStack(Item.getItemById(item));
            LootSources.add(
                LootSource
                    .of("thaumcraft.pech_" + kind + "." + item, () -> price, random -> trade(offers, value, random))
                    .name("loot.thaumcraft.pech_" + kind)
                    .price(() -> price));
        }));
    }

    static List<ItemStack> trade(List<List<Object>> offers, int value, Random random) {
        List<ItemStack> given = new ArrayList<>();
        int left = value;
        if (random.nextInt(5) == 0) left += random.nextInt(3);
        else if (random.nextBoolean()) left -= random.nextInt(3);
        while (left > 0) {
            int worth = Math.min(MOST, Math.max((left + 1) / 2, random.nextInt(left) + 1));
            left -= worth;
            if (worth >= TREASURE && random.nextBoolean()) {
                ItemStack treasure = ChestGenHooks.getOneItem(ChestGenHooks.DUNGEON_CHEST, random);
                if (treasure != null) given.add(treasure);
                continue;
            }
            List<ItemStack> choice = new ArrayList<>();
            for (List<Object> offer : offers) if ((Integer) offer.get(0) == worth) choice.add((ItemStack) offer.get(1));
            if (!choice.isEmpty()) given.add(
                choice.get(random.nextInt(choice.size()))
                    .copy());
        }
        return given;
    }
}
