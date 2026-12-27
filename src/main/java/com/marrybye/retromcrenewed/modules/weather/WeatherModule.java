package com.marrybye.retromcrenewed.modules.weather;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.weather.block.SnowBlocks;
import com.marrybye.retromcrenewed.modules.weather.handler.SnowChunkHandler;
import com.marrybye.retromcrenewed.modules.weather.handler.SnowInteractionHandler;
import com.marrybye.retromcrenewed.modules.weather.handler.SnowSyncHandler;
import com.marrybye.retromcrenewed.modules.weather.handler.SnowTickHandler;
import com.marrybye.retromcrenewed.modules.weather.item.SnowItems;
import com.marrybye.retromcrenewed.modules.weather.network.WeatherNetwork;
import com.marrybye.retromcrenewed.modules.weather.world.SnowChunkStorage;
import com.marrybye.retromcrenewed.modules.weather.world.SnowWorldGenerator;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Snow that piles up and melts, powder snow, frost and sandstorms. */
public class WeatherModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("weather", () -> WeatherConfig.debugLogging);

    private static WeatherModule instance;

    public WeatherModule() {
        super("weather");
        instance = this;
    }

    public static WeatherModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        WeatherConfig.synchronizeConfiguration(configFile(event, "snowfall"));
        registerNetworkHandlers();
        SnowBlocks.init();
        SnowItems.init();
    }

    protected void registerNetworkHandlers() {
        WeatherNetwork.registerNoopHandlers();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        GameRegistry.registerWorldGenerator(new SnowWorldGenerator(), 10000);
        FMLCommonHandler.instance()
            .bus()
            .register(new SnowTickHandler());
        MinecraftForge.EVENT_BUS.register(new SnowChunkHandler());
        SnowInteractionHandler interactionHandler = new SnowInteractionHandler();
        MinecraftForge.EVENT_BUS.register(interactionHandler);
        MinecraftForge.TERRAIN_GEN_BUS.register(interactionHandler);
        SnowSyncHandler syncHandler = new SnowSyncHandler();
        MinecraftForge.EVENT_BUS.register(syncHandler);
        FMLCommonHandler.instance()
            .bus()
            .register(syncHandler);
    }

    @Override
    public void serverStopped(FMLServerStoppedEvent event) {
        SnowChunkStorage.clearAll();
    }

    /** The snow map of the client; a dedicated server has none. */
    public int getClientSnowLayers(int x, int y, int z) {
        return 0;
    }

    /** What the server told about a column with a changed biome, or null. */
    public BiomeGenBase getClientOriginalBiome(int x, int z) {
        return null;
    }

    /** The snow map of one chunk on the client, or null. */
    public SnowChunkStorage.ChunkSnow getClientSnowChunk(int chunkX, int chunkZ) {
        return null;
    }
}
