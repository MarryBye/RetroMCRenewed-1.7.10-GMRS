package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityFrog;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityTadpole;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Mangrove swamps, mud and frogs. */
public class WetlandsModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("wetlands", () -> WetlandsConfig.debugLogging);

    public WetlandsModule() {
        super("wetlands");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        WetlandsConfig.FILE.load(event.getModConfigurationDirectory());
        WetlandBlocks.register();
        WetlandItems.register();
        ModEntityRegistry.registerMob(EntityFrog.class, "frog");
        ModEntityRegistry.registerMob(EntityTadpole.class, "tadpole");
        MinecraftForge.EVENT_BUS.register(new MudConversionHandler());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        WetlandRecipes.register();
    }
}
