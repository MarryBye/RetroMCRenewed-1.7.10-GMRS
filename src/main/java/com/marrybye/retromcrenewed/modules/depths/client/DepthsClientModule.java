package com.marrybye.retromcrenewed.modules.depths.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.depths.DepthsConfig;
import com.marrybye.retromcrenewed.modules.depths.DepthsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class DepthsClientModule extends DepthsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(DepthsConfig.FILE, UiIcons.TERRAIN));
    }
}
