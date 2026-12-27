package com.marrybye.retromcrenewed.modules.camps.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.camps.CampsConfig;
import com.marrybye.retromcrenewed.modules.camps.CampsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CampsClientModule extends CampsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(CampsConfig.FILE, UiIcons.MAP));
    }
}
