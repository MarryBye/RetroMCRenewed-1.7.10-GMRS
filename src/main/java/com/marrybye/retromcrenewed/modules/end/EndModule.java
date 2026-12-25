package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.end.world.EndBiomes;
import com.marrybye.retromcrenewed.modules.end.world.EndFeatures;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The End as it became with 1.9. */
public class EndModule extends Module {

    private static EndModule instance;

    public EndModule() {
        super("end");
        instance = this;
    }

    public static EndModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        EndConfig.FILE.load(event.getModConfigurationDirectory());
        EndBlocks.init();
        EndBiomes.init();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        EndRecipes.init();
        GameRegistry.registerWorldGenerator(new EndFeatures(), 0);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        EndBiomes.checkIds();
    }

    /** The particle end_rod; only on the client. */
    public void showEndRod(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {}
}
