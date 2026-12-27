package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.modules.ores.Ores;

/** Thaumcraft gets aspects for the content of this mod, and its champions are closer to ordinary mobs. */
public final class ThaumcraftBridge implements IBridge {

    @Override
    public void connect() {
        MinecraftForge.EVENT_BUS.register(new ThaumcraftMobs());
        Ores.whenReady(ThaumcraftOres::register);
    }

    @Override
    public void init() {
        ThaumcraftAspects.registerBase();
    }

    @Override
    public void complete() {
        ThaumcraftAspects.registerAll();
    }
}
