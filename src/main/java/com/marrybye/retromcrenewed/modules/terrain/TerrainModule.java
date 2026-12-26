package com.marrybye.retromcrenewed.modules.terrain;

import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.terrain.world.RealisticWorldType;
import com.marrybye.retromcrenewed.modules.terrain.world.SnowLine;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * World types with the landscapes of Tectonic and with continents, formerly the mod Tectonic Continents. The names of
 * the
 * types, the seeds of the noises and the file with the settings of a world keep the old names, because worlds use them.
 */
public class TerrainModule extends Module {

    public static final Logger LOG = LogManager.getLogger("RetroMC Renewed/terrain");

    public TerrainModule() {
        super("terrain");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TerrainConfig.FILE.load(event.getModConfigurationDirectory());
        new RealisticWorldType("TCRW", false);
        new RealisticWorldType("TCRW_LARGE", true);
        MinecraftForge.EVENT_BUS.register(new SnowLine());
    }
}
