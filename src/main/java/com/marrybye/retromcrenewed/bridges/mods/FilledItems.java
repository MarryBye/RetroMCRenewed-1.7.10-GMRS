package com.marrybye.retromcrenewed.bridges.mods;

import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.api.repair.RepairableItems;
import com.marrybye.retromcrenewed.bridges.IBridge;

import cpw.mods.fml.common.registry.GameData;

/** Items of other mods whose damage is what they hold: fuel, paint, ink. A repair kit would fill them for nothing. */
public final class FilledItems implements IBridge {

    private static final String[] NAMES = { "IC2:itemArmorJetpack", "IC2:itemArmorCFPack", "IC2:itemWeedEx",
        "Thaumcraft:ItemInkwell", "BiomesOPlenty:enderporter" };
    private static final String PAINTERS = "IC2:itemToolPainter";

    @Override
    public void connect() {}

    @Override
    public void complete() {
        for (String name : NAMES) exclude(name);
        for (Object name : GameData.getItemRegistry()
            .getKeys()) if (((String) name).startsWith(PAINTERS)) exclude((String) name);
    }

    private static void exclude(String name) {
        Item item = GameData.getItemRegistry()
            .getObject(name);
        if (item != null && !RepairableItems.isSet(item)) RepairableItems.set(item, null);
    }
}
