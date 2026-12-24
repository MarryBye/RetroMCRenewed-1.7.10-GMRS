package com.marrybye.retromcrenewed.modules.banners;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Banners, their patterns and the items that make them. Shields and villages use them. */
public class BannersModule extends Module {

    public BannersModule() {
        super("banners");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        Banners.init();
    }
}
