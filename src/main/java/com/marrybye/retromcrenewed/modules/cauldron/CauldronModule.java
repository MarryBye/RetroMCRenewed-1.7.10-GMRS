package com.marrybye.retromcrenewed.modules.cauldron;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Cauldrons with lava, powder snow and potions. */
public class CauldronModule extends Module {

    public CauldronModule() {
        super("cauldron");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TileEntityCauldron.class, "retromcrenewed:cauldron");
    }
}
