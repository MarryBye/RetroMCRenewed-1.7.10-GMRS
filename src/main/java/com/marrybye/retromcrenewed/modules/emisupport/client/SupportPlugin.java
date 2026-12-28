package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.function.Consumer;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;

/** Runs all kinds of support that are turned on. */
final class SupportPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        KnownItems.forget();
        run(EmiSupportConfig.stations, registry, StationSupport::register);
        run(EmiSupportConfig.specialCrafting, registry, CraftingSupport::register);
        run(EmiSupportConfig.repairs, registry, RepairSupport::register);
        run(EmiSupportConfig.worldInteractions, registry, WorldSupport::register);
        run(EmiSupportConfig.multiblocks, registry, MultiblockSupport::register);
        run(EmiSupportConfig.areas, registry, AreaSupport::register);
        run(EmiSupportConfig.ores, registry, OreSupport::register);
        run(EmiSupportConfig.blockPlaces, registry, BlockPlaceSupport::register);
        run(EmiSupportConfig.mobLoot, registry, MobSupport::registerLoot);
        run(EmiSupportConfig.mobSpawns, registry, MobSupport::registerSpawns);
        run(EmiSupportConfig.blockDrops, registry, BlockDropSupport::register);
        run(EmiSupportConfig.trades, registry, TradeSupport::register);
        run(EmiSupportConfig.loot, registry, LootSupport::register);
        run(EmiSupportConfig.hints, registry, InfoSupport::register);
        run(EmiSupportConfig.modPages, registry, WaySupport::register);
        run(EmiSupportConfig.hints, registry, UnknownSupport::register);
        KnownItems.forget();
    }

    /** If one of them fails, the others are still there. */
    private static void run(boolean isOn, EmiRegistry registry, Consumer<EmiRegistry> support) {
        if (!isOn) return;
        try {
            support.accept(registry);
        } catch (RuntimeException e) {
            LogManager.getLogger("RetroMC Renewed")
                .error("Some recipes are missing in EMI", e);
        }
    }
}
