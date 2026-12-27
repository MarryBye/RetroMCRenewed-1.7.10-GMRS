package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.bridges.IBridge;

/** Thaumcraft gets aspects for the content of this mod, and its champions are closer to ordinary mobs. */
public final class ThaumcraftBridge implements IBridge {

    @Override
    public void connect() {
        MinecraftForge.EVENT_BUS.register(new ThaumcraftMobs());
    }

    @Override
    public void init() {
        ThaumcraftAspects.registerMaterials();
    }

    @Override
    public void complete() {
        ThaumcraftBiomes.register();
        ThaumcraftOres.register();
        ThaumcraftAspects.registerAll();
    }
}
