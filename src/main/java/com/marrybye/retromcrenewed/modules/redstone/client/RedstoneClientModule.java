package com.marrybye.retromcrenewed.modules.redstone.client;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneConfig;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class RedstoneClientModule extends RedstoneModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(RedstoneConfig.FILE, UiIcons.BUILD));
        PlacedModels.add("observer", "observer_on");
    }
}
