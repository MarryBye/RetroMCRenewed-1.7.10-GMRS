package com.marrybye.retromcrenewed.core;

import java.io.File;

import com.marrybye.retromcrenewed.common.config.ConfigFiles;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLModIdMappingEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;

/**
 * A self-contained part of the mod. The common class of a module runs on both sides; its client class extends it and
 * is created instead of it on a client, so methods that need the client are empty here and overridden there.
 */
public abstract class Module {

    private final String id;

    protected Module(String id) {
        this.id = id;
    }

    /** Name of the package, the config file and the language keys of this module. */
    public final String id() {
        return this.id;
    }

    /**
     * {@code config/retromcrenewed/<module>.cfg}. A missing file starts as a copy of the config of the mod that this
     * module was before the merge.
     */
    protected final File configFile(FMLPreInitializationEvent event, String legacyModId) {
        return ConfigFiles.get(event.getModConfigurationDirectory(), this.id, legacyModId);
    }

    /** Config, blocks, items, entities, messages and event handlers. */
    public void preInit(FMLPreInitializationEvent event) {}

    /** Recipes and world generators. */
    public void init(FMLInitializationEvent event) {}

    /** Everything that depends on the content of other modules or mods. */
    public void postInit(FMLPostInitializationEvent event) {}

    public void loadComplete(FMLLoadCompleteEvent event) {}

    public void idMapping(FMLModIdMappingEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {}

    /** All mods have registered their commands. */
    public void serverStarted(FMLServerStartedEvent event) {}

    public void serverStopping(FMLServerStoppingEvent event) {}

    public void serverStopped(FMLServerStoppedEvent event) {}
}
