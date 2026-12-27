package com.marrybye.retromcrenewed.bridges.mods;

import java.util.List;
import java.util.function.Supplier;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.bridges.mods.machines.Crusher;
import com.marrybye.retromcrenewed.bridges.mods.machines.EnrichmentChamber;
import com.marrybye.retromcrenewed.bridges.mods.machines.Macerator;
import com.marrybye.retromcrenewed.bridges.mods.machines.Pulverizer;
import com.marrybye.retromcrenewed.bridges.mods.thaumcraft.ThaumcraftBridge;
import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.modules.carry.CarryRules;
import com.marrybye.retromcrenewed.modules.ores.OreMachines;
import com.marrybye.retromcrenewed.modules.ores.Ores;

/** The bridges to other mods, none of which is needed. Options that they lose are in {@code options}. */
public final class ModBridges {

    private ModBridges() {}

    public static void add(List<IBridge> bridges) {
        bridges.add(new FilledItems());
        add(bridges, OtherMod.APPLIED_ENERGISTICS, AppliedEnergisticsBridge::new);
        add(bridges, OtherMod.CARRY_ON, () -> CarryRules::turnOff);
        add(bridges, OtherMod.IMMERSIVE_ENGINEERING, () -> () -> OreMachines.add(Crusher::create));
        add(bridges, OtherMod.INDUSTRIAL_CRAFT, () -> () -> OreMachines.add(Macerator::create));
        add(bridges, OtherMod.MEKANISM, () -> () -> OreMachines.add(EnrichmentChamber::create));
        add(bridges, OtherMod.MORPH, MorphBridge::new);
        add(bridges, OtherMod.THAUMCRAFT, ThaumcraftBridge::new);
        add(bridges, OtherMod.THERMAL_EXPANSION, () -> () -> OreMachines.add(Pulverizer::create));
        add(bridges, OtherMod.TINKERS_CONSTRUCT, () -> () -> Ores.whenReady(TinkersOres::register));
    }

    /** The supplier keeps the class of the bridge from being loaded without its mod. */
    public static void add(List<IBridge> bridges, OtherMod mod, Supplier<IBridge> bridge) {
        if (mod.isLoaded()) bridges.add(bridge.get());
    }
}
