package com.marrybye.retromcrenewed.modules.village;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.village.VillageApi;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.village.entity.RaiderSpawns;
import com.marrybye.retromcrenewed.modules.village.entity.VillageEntities;
import com.marrybye.retromcrenewed.modules.village.item.CrossbowEnchantments;
import com.marrybye.retromcrenewed.modules.village.item.TotemHandler;
import com.marrybye.retromcrenewed.modules.village.item.VillageItems;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncRaidBar;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncTradeState;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncVillagerData;
import com.marrybye.retromcrenewed.modules.village.network.PacketTotemUsed;
import com.marrybye.retromcrenewed.modules.village.network.VillageNetwork;
import com.marrybye.retromcrenewed.modules.village.potion.VillagePotions;
import com.marrybye.retromcrenewed.modules.village.raid.VillageBell;
import com.marrybye.retromcrenewed.modules.village.trade.LegacyVillagers;
import com.marrybye.retromcrenewed.modules.village.trade.ProfessionTrades;
import com.marrybye.retromcrenewed.modules.village.trade.WorkstationRegistry;
import com.marrybye.retromcrenewed.modules.village.world.IllagerStructures;
import com.marrybye.retromcrenewed.modules.village.world.ModernVillage;
import com.marrybye.retromcrenewed.modules.village.world.VillageLootSources;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBell;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Villagers with professions and levels, modern villages, illagers and raids. */
public class VillageModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("village", () -> VillageConfig.debugLogging);

    private static VillageModule instance;

    public VillageModule() {
        super("village");
        instance = this;
    }

    public static VillageModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        VillageApi.install(new VillageBackendImpl());
        VillageConfig.synchronizeConfiguration(configFile(event, "villagertradesbackport"));
        VillagePotions.init();
        VillageNetwork.init();
        VillageEntities.init();
        VillageItems.init();
        CrossbowEnchantments.init();
        IllagerStructures.init();
        ModernVillage.init();
        TileEntityBell.setListener(new VillageBell());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        RaiderSpawns.describe();
        VillageLootSources.describe();
        VillagerEventHandler handler = new VillagerEventHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        MinecraftForge.EVENT_BUS.register(new TotemHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(handler);
    }

    /** Every mod has registered its villagers and items now. */
    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        ProfessionTrades.register();
        LegacyVillagers.register();
        VillageConfig.loadWorkstations();
        WorkstationRegistry.rebuild();
    }

    /** Client only: the offers of the open trading screen changed. */
    public void handleSyncTradeState(PacketSyncTradeState message) {}

    /** Client only: profession, level and clothes of a villager. */
    public void handleSyncVillagerData(PacketSyncVillagerData message) {}

    /** Client only: progress of a raid. */
    public void handleSyncRaidBar(PacketSyncRaidBar message) {}

    /** Client only: a totem saved an entity. */
    public void handleTotemUsed(PacketTotemUsed message) {}
}
