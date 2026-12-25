package com.marrybye.retromcrenewed.modules.storage;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Blocks of 26.4 that show what is in them: chiseled bookshelves, shelves and decorated pots. */
public class StorageModule extends Module {

    public StorageModule() {
        super("storage");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        StorageBlocks.init();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        StorageBlocks.addRecipes();
    }
}
