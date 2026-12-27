package com.marrybye.retromcrenewed.modules.building;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Building blocks of newer versions. */
public class BuildingModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("building", () -> BuildingConfig.debugLogging);

    public BuildingModule() {
        super("building");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        BuildingConfig.FILE.load(event.getModConfigurationDirectory());
        BuildingBlocks.init();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        ModernStonecutting.register();
    }
}
