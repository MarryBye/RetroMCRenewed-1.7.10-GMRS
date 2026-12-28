package com.marrybye.retromcrenewed.modules.village.world;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;

/** The chests of villages, outposts and mansions, for those who want to know what is in them. */
public final class VillageLootSources {

    private static final String[] VILLAGE_CHESTS = { "armorer", "butcher", "cartographer", "desert_house", "fisher",
        "fletcher", "mason", "plains_house", "savanna_house", "shepherd", "snowy_house", "taiga_house", "tannery",
        "temple", "toolsmith", "weaponsmith" };

    private VillageLootSources() {}

    public static void describe() {
        for (String chest : VILLAGE_CHESTS) LootSources.add(
            LootSource.ofChest(
                "retromcrenewed.village_" + chest,
                () -> new ItemStack(Blocks.chest),
                (inventory, random) -> VillageLoot.fill(inventory, random, "village_" + chest)));
        LootSources.add(
            LootSource
                .ofChest("retromcrenewed.outpost", () -> new ItemStack(Blocks.chest), StructureLoot::fillOutpostChest));
        LootSources.add(
            LootSource
                .ofChest("retromcrenewed.mansion", () -> new ItemStack(Blocks.chest), StructureLoot::fillMansionChest));
    }

    /** @param table name in the folder loot/chests, and in the language files */
    public static void add(String table, ItemStack icon) {
        LootSources.add(
            LootSource.ofChest(
                "retromcrenewed." + table,
                () -> icon,
                (inventory, random) -> VillageLoot.fillFrom(inventory, random, "chests/" + table)));
    }
}
