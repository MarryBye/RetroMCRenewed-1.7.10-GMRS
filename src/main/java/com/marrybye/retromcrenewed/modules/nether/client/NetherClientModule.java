package com.marrybye.retromcrenewed.modules.nether.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class NetherClientModule extends NetherModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(NetherConfig.FILE, UiIcons.TERRAIN));
    }
}
