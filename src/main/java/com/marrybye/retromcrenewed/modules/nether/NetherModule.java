package com.marrybye.retromcrenewed.modules.nether;

import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.nether.world.NetherOres;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The Nether as it became with 1.16. */
public class NetherModule extends Module {

    public NetherModule() {
        super("nether");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        NetherConfig.FILE.load(event.getModConfigurationDirectory());
        NetherBlocks.init();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        NetherBlocks.addRecipes();
        GameRegistry.registerWorldGenerator(new NetherOres(), 0);
    }
}
