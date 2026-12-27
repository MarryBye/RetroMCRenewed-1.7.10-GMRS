package com.marrybye.retromcrenewed;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.bridges.mods.options.ModOptions;
import com.marrybye.retromcrenewed.common.registry.ModGuis;
import com.marrybye.retromcrenewed.core.LegacyIds;
import com.marrybye.retromcrenewed.core.ModuleManager;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLModIdMappingEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

/** The mod itself. It only passes the events of Forge on to the modules, all content lives in them. */
@Mod(
    modid = RetroMCRenewed.MODID,
    name = RetroMCRenewed.NAME,
    version = RetroMCRenewed.VERSION,
    guiFactory = "com.marrybye.retromcrenewed.core.config.RetroGuiFactory",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:Forge@[10.13.4.1614,);required-after:unimixins@[0.3.2,)")
public class RetroMCRenewed {

    /** Also the resource domain and the registry prefix of everything in this mod. */
    public static final String MODID = "retromcrenewed";
    public static final String NAME = "RetroMC Renewed";
    public static final String VERSION = Tags.VERSION;

    @Mod.Instance(MODID)
    public static RetroMCRenewed instance;

    @SidedProxy(
        clientSide = "com.marrybye.retromcrenewed.core.ClientModuleManager",
        serverSide = "com.marrybye.retromcrenewed.core.ModuleManager")
    public static ModuleManager modules;

    public RetroMCRenewed() {
        ModOptions.turnOff();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        modules.create();
        modules.forEach(module -> module.preInit(event));
        modules.connect();
        LegacyIds.aliasEntities();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new ModGuis());
        modules.forEach(module -> module.init(event));
        modules.forEachBridge(IBridge::init);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        modules.forEach(module -> module.postInit(event));
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        modules.forEach(module -> module.loadComplete(event));
        modules.forEachBridge(IBridge::complete);
        LegacyIds.onLoadComplete();
    }

    @Mod.EventHandler
    public void idMapping(FMLModIdMappingEvent event) {
        modules.forEach(module -> module.idMapping(event));
    }

    @Mod.EventHandler
    public void missingMappings(FMLMissingMappingsEvent event) {
        LegacyIds.remap(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        modules.forEach(module -> module.serverStarting(event));
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        modules.forEach(module -> module.serverStarted(event));
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        modules.forEach(module -> module.serverStopping(event));
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        modules.forEach(module -> module.serverStopped(event));
    }
}
