package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityFrog;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityTadpole;
import com.marrybye.retromcrenewed.modules.wetlands.entity.FrogSpawns;
import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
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
        BoatWoods.add("mangrove", false, WetlandBlocks.mangrovePlanks);
        ModEntityRegistry.registerMob(EntityFrog.class, "frog");
        ModEntityRegistry.registerMob(EntityTadpole.class, "tadpole");
        WetlandBiomes.init();
        MinecraftForge.EVENT_BUS.register(new MudConversionHandler());
        FrogSpawns.init();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        WetlandRecipes.register();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        WetlandBiomes.checkId();
    }

    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        FrogSpawns.addToBiomes();
    }
}
