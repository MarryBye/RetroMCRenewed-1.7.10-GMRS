package com.marrybye.retromcrenewed.modules.inventory.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.inventory.InventoryConfig;
import com.marrybye.retromcrenewed.modules.inventory.InventoryModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class InventoryClientModule extends InventoryModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(InventoryConfig.FILE, UiIcons.LIST));
    }
}
