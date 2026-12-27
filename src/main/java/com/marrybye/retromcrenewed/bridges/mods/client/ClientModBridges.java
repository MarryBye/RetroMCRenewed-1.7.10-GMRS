package com.marrybye.retromcrenewed.bridges.mods.client;

import java.util.List;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.bridges.mods.ModBridges;
import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.modules.weather.client.SnowGuiElements;

/** The bridges to other mods that only a client needs. */
public final class ClientModBridges {

    private ClientModBridges() {}

    public static void add(List<IBridge> bridges) {
        ModBridges.add(bridges, OtherMod.ANGELICA, AngelicaBridge::new);
        ModBridges.add(bridges, OtherMod.NOT_ENOUGH_ITEMS, () -> () -> SnowGuiElements.addSource(NeiSnow::collect));
        ModBridges
            .add(bridges, OtherMod.XAEROS_MINIMAP, () -> () -> SnowGuiElements.addHudSource(XaeroSnow::collectHud));
    }
}
