package com.marrybye.retromcrenewed.modules.materials;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Copper and netherite with everything made of them, nuggets and dyes of 26.4. */
public class MaterialsModule extends Module {

    public MaterialsModule() {
        super("materials");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MaterialsConfig.FILE.load(event.getModConfigurationDirectory());
        MaterialItems.init();
        MinecraftForge.EVENT_BUS.register(new DyeHandler());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MaterialRecipes.init();
    }
}
