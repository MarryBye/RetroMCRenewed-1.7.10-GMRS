package com.marrybye.retromcrenewed.modules.foliage.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.foliage.FoliageModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class FoliageClientModule extends FoliageModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.INTERFACE, new FoliageConfigProvider());
    }
}
