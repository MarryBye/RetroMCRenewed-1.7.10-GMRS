package com.marrybye.retromcrenewed.modules.redstone;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Observers, targets, slime blocks and what pistons do with them. */
public class RedstoneModule extends Module {

    public RedstoneModule() {
        super("redstone");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        RedstoneConfig.FILE.load(event.getModConfigurationDirectory());
        RedstoneBlocks.init();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        RedstoneBlocks.addRecipes();
    }
}
