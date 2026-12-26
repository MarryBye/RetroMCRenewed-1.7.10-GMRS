package com.marrybye.retromcrenewed.modules.inventory;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.inventory.network.SortSlots;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Moves items with the mouse as Mouse Tweaks does, and sorts them. */
public class InventoryModule extends Module {

    public static final ModuleChannel CHANNEL = ModuleChannel.create("inventory");

    public InventoryModule() {
        super("inventory");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        InventoryConfig.FILE.load(event.getModConfigurationDirectory());
        CHANNEL.toServer(SortSlots.Handler.class, SortSlots.class);
    }
}
