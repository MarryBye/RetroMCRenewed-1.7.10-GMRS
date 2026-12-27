package com.marrybye.retromcrenewed.modules.ores.client;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.ores.OresModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class OresClientModule extends OresModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.ORES, new OresConfigProvider());
        MinecraftForge.EVENT_BUS.register(new OreTooltipHandler());
        MinecraftForge.EVENT_BUS.register(new OreSprites());
    }
}
