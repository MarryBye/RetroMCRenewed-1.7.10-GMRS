package com.marrybye.retromcrenewed.bridges.mods.client;

import java.util.List;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.bridges.mods.ModBridges;
import com.marrybye.retromcrenewed.bridges.mods.client.structurelib.BuiltStructures;
import com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft.ThaumcraftPages;
import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPluginsClientModule;
import com.marrybye.retromcrenewed.modules.weather.client.SnowGuiElements;

/** The bridges to other mods that only a client needs. */
public final class ClientModBridges {

    private ClientModBridges() {}

    public static void add(List<IBridge> bridges) {
        ModBridges.add(bridges, OtherMod.ANGELICA, AngelicaBridge::new);
        ModBridges.add(
            bridges,
            OtherMod.APPLIED_ENERGISTICS,
            () -> () -> NeiPluginsClientModule.addPlugin("appliedenergistics2", () -> {
                Object plugin = Class.forName("appeng.integration.modules.NEI")
                    .newInstance();
                return plugin.getClass()
                    .getMethod("init")
                    .invoke(plugin);
            }));
        ModBridges.add(bridges, OtherMod.BOTANIA, BotaniaPages::new);
        ModBridges.add(bridges, OtherMod.STRUCTURE_LIB, BuiltStructures::new);
        ModBridges.add(bridges, OtherMod.THAUMCRAFT, ThaumcraftPages::new);
        ModBridges.add(bridges, OtherMod.TINKERS_CONSTRUCT, TinkersPages::new);
        ModBridges.add(bridges, OtherMod.WITCHERY, WitcheryPages::new);
        ModBridges
            .add(bridges, OtherMod.XAEROS_MINIMAP, () -> () -> SnowGuiElements.addHudSource(XaeroSnow::collectHud));
    }
}
