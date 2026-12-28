package com.marrybye.retromcrenewed.modules.camps;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.world.ChestLoot;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.camps.item.ExplorerTarget;
import com.marrybye.retromcrenewed.modules.camps.item.ItemExplorerMap;
import com.marrybye.retromcrenewed.modules.camps.world.CampMaps;
import com.marrybye.retromcrenewed.modules.camps.world.Camps;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Abandoned camps of 26.4 and the maps that lead to them and to other structures. */
public class CampsModule extends Module {

    public static ItemExplorerMap explorerMap;

    public CampsModule() {
        super("camps");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CampsConfig.FILE.load(event.getModConfigurationDirectory());
        explorerMap = new ItemExplorerMap();
        GameRegistry.registerItem(explorerMap, "explorer_map");
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new Camps());
        Camps.init();
        CampMaps.describe();
        if (CampsConfig.dimensionMaps) addDimensionMaps();
    }

    /**
     * 26.4 has no maps to these structures. The names are also in the loot tables of bastions, end cities and ruined
     * portals, which leave them out when they are unknown.
     */
    private static void addDimensionMaps() {
        for (ExplorerTarget target : new ExplorerTarget[] { ExplorerTarget.END_CITY, ExplorerTarget.BASTION,
            ExplorerTarget.FORTRESS }) ModernItems.add(target.name, explorerMap.create(target));
        ItemStack endCity = explorerMap.create(ExplorerTarget.END_CITY);
        ChestLoot.addToChests(ChestGenHooks.STRONGHOLD_CORRIDOR, endCity, 1, 0.1D);
        ChestLoot.addToChests(ChestGenHooks.STRONGHOLD_CROSSING, endCity, 1, 0.1D);
        ChestLoot.addToChests(ChestGenHooks.STRONGHOLD_LIBRARY, endCity, 1, 0.25D);
        ChestLoot.addToChests(ChestLoot.NETHER_FORTRESS, explorerMap.create(ExplorerTarget.BASTION), 1, 0.1D);
    }
}
