package com.marrybye.retromcrenewed.modules.copper;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Blocks of copper, which oxidize, can be waxed and attract lightning. */
public class CopperModule extends Module {

    /** What a player does to the surface of copper. */
    public enum Change {

        WAX_ON("retromcrenewed:item.honeycomb.wax_on"),
        WAX_OFF("retromcrenewed:item.axe.wax_off"),
        SCRAPE("retromcrenewed:item.axe.scrape");

        public final String sound;

        Change(String sound) {
            this.sound = sound;
        }
    }

    private static CopperModule instance;

    public CopperModule() {
        super("copper");
        instance = this;
    }

    public static CopperModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CopperConfig.FILE.load(event.getModConfigurationDirectory());
        CopperBlocks.init();
        MinecraftForge.EVENT_BUS.register(new CopperEvents());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        CopperRecipes.init();
    }

    // Particles, only on the client

    public void showFlame(World world, double x, double y, double z) {}

    public void showChange(World world, int x, int y, int z, Change change) {}

    public void showSparks(World world, int x, int y, int z, ForgeDirection facing, int count) {}
}
