package com.marrybye.retromcrenewed.modules.terrain.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.terrain.TerrainConfig;
import com.marrybye.retromcrenewed.modules.terrain.TerrainModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class TerrainClientModule extends TerrainModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(TerrainConfig.FILE, UiIcons.TERRAIN));
    }
}
