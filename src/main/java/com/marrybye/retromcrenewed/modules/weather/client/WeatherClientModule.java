package com.marrybye.retromcrenewed.modules.weather.client;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.weather.WeatherModule;
import com.marrybye.retromcrenewed.modules.weather.client.network.OriginalBiomesClientHandler;
import com.marrybye.retromcrenewed.modules.weather.client.network.SnowChunkClientHandler;
import com.marrybye.retromcrenewed.modules.weather.client.network.SnowConfigSyncClientHandler;
import com.marrybye.retromcrenewed.modules.weather.client.network.SnowLayerClientHandler;
import com.marrybye.retromcrenewed.modules.weather.network.OriginalBiomesMessage;
import com.marrybye.retromcrenewed.modules.weather.network.SnowChunkMessage;
import com.marrybye.retromcrenewed.modules.weather.network.SnowConfigSyncMessage;
import com.marrybye.retromcrenewed.modules.weather.network.SnowLayerMessage;
import com.marrybye.retromcrenewed.modules.weather.network.WeatherNetwork;
import com.marrybye.retromcrenewed.modules.weather.world.SnowChunkStorage;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;

public class WeatherClientModule extends WeatherModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new WeatherConfigProvider());
        MinecraftForge.EVENT_BUS.register(new FrostedLeafIcons());
        Tooltips.addListener(place -> SnowGuiElements.addOccludingRect(place.x, place.y, place.width, place.height));
    }

    @Override
    protected void registerNetworkHandlers() {
        WeatherNetwork.INSTANCE.registerMessage(SnowLayerClientHandler.class, SnowLayerMessage.class, 0, Side.CLIENT);
        WeatherNetwork.INSTANCE.registerMessage(SnowChunkClientHandler.class, SnowChunkMessage.class, 1, Side.CLIENT);
        WeatherNetwork.INSTANCE
            .registerMessage(SnowConfigSyncClientHandler.class, SnowConfigSyncMessage.class, 2, Side.CLIENT);
        WeatherNetwork.INSTANCE
            .registerMessage(OriginalBiomesClientHandler.class, OriginalBiomesMessage.class, 3, Side.CLIENT);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(new SnowOverlayRenderer());
        MinecraftForge.EVENT_BUS.register(new SnowClientSyncHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(new SnowClientSyncHandler());
        MinecraftForge.EVENT_BUS.register(new SnowGuiOverlayHandler());
        MinecraftForge.EVENT_BUS.register(new SnowHudOverlayHandler());
        registerOnBoth(new FrostOverlayHandler());
        registerOnBoth(new SandstormRenderer());
    }

    private static void registerOnBoth(Object handler) {
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance()
            .bus()
            .register(handler);
    }

    @Override
    public int getClientSnowLayers(int x, int y, int z) {
        return SnowClientData.get(x, y, z);
    }

    @Override
    public SnowChunkStorage.ChunkSnow getClientSnowChunk(int chunkX, int chunkZ) {
        return SnowClientData.getChunk(chunkX, chunkZ);
    }

    @Override
    public BiomeGenBase getClientOriginalBiome(int x, int z) {
        return OriginalBiomes.get(x, z);
    }
}
