package com.marrybye.retromcrenewed.modules.materials.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.materials.MaterialsConfig;
import com.marrybye.retromcrenewed.modules.materials.MaterialsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class MaterialsClientModule extends MaterialsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.EQUIPMENT, new OptionScreen(MaterialsConfig.FILE, UiIcons.BUILD));
    }
}
