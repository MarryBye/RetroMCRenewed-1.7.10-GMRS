package com.marrybye.retromcrenewed.modules.camps.world;

import java.util.Random;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.camps.CampsModule;
import com.marrybye.retromcrenewed.modules.camps.item.ExplorerTarget;

/** The maps in the loot tables abandoned_camp_common_chest and abandoned_camp_secret_chest of 26.4. */
final class CampMaps {

    /** Without the pale garden, which 1.7.10 does not have. */
    private static final CampBiome[] CAMPS = { CampBiome.BAMBOO_JUNGLE, CampBiome.CHERRY_GROVE, CampBiome.BIRCH_FOREST,
        CampBiome.DAPPLED_FOREST, CampBiome.FLOWER_FOREST, CampBiome.SWAMP, CampBiome.WINDSWEPT_FOREST };
    /** Without ancient cities and trial chambers. */
    private static final ExplorerTarget[] SECRETS = { ExplorerTarget.MINESHAFT, ExplorerTarget.DESERT_PYRAMID,
        ExplorerTarget.JUNGLE_PYRAMID, ExplorerTarget.WARM_OCEAN_RUINS, ExplorerTarget.WOODLAND_MANSION };

    private CampMaps() {}

    /** @param biome where the chest is; no map leads to a camp in the same one */
    static void add(IInventory chest, Random random, String table, String biome) {
        ItemStack map;
        if (table.endsWith("common_chest")) {
            CampBiome target;
            do target = CAMPS[random.nextInt(CAMPS.length)]; while (target.id.equals(biome));
            map = CampsModule.explorerMap.createForCamp(target.id);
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
