package com.marrybye.retromcrenewed.modules.ores;

import net.minecraftforge.common.config.Configuration;

import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.ores.config.OresConfig;
import com.marrybye.retromcrenewed.modules.ores.world.OreInfo;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Raw ores with their own generation, drops and smelting. */
public class OresModule extends Module {

    public OresModule() {
        super("ores");
        Ores.create();
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        new OresConfig(new Configuration(configFile(event, "fortuneores")));
        Ores.preInit();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        Ores.init();
        OreInfo.register();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        Ores.postInit();
        if (Ores.itemChunk != null) RawBlocks.addRecipes();
    }
}
