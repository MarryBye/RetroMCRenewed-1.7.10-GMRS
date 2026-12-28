package com.marrybye.retromcrenewed.modules.camps.world;

import java.util.List;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.modules.camps.CampsModule;
import com.marrybye.retromcrenewed.modules.camps.item.ExplorerTarget;
import com.marrybye.retromcrenewed.modules.village.world.VillageLoot;

/** The maps in the loot tables abandoned_camp_common_chest and abandoned_camp_secret_chest of 26.4. */
public final class CampMaps {

    /** Without ancient cities and trial chambers. */
    private static final ExplorerTarget[] SECRETS = { ExplorerTarget.MINESHAFT, ExplorerTarget.DESERT_PYRAMID,
        ExplorerTarget.JUNGLE_PYRAMID, ExplorerTarget.WARM_OCEAN_RUINS, ExplorerTarget.WOODLAND_MANSION };

    private CampMaps() {}

    /** The chests of camps, for those who want to know what is in them. */
    public static void describe() {
        for (String table : new String[] { "abandoned_camp_barrel", "abandoned_camp_common_chest",
            "abandoned_camp_secret_chest" })
            LootSources.add(
                LootSource.ofChest("retromcrenewed." + table, () -> new ItemStack(Blocks.chest), (chest, random) -> {
                    VillageLoot.fillFrom(chest, random, "chests/" + table);
                    add(chest, random, table, "");
                }));
    }

    /** @param biome where the chest is; no map leads to a camp in the same one */
    static void add(IInventory chest, Random random, String table, String biome) {
        ItemStack map;
        if (table.endsWith("common_chest")) {
            List<String> camps = CampBiome.ON_MAPS;
            String target;
            do target = camps.get(random.nextInt(camps.size())); while (target.equals(biome));
            map = CampsModule.explorerMap.createForCamp(target);
        } else if (table.endsWith("secret_chest")) {
            map = CampsModule.explorerMap.create(SECRETS[random.nextInt(SECRETS.length)]);
        } else return;
        int size = chest.getSizeInventory();
        int first = random.nextInt(size);
        for (int i = 0; i < size; i++) {
            int slot = (first + i) % size;
            if (chest.getStackInSlot(slot) != null) continue;
            chest.setInventorySlotContents(slot, map);
            return;
        }
    }
}
