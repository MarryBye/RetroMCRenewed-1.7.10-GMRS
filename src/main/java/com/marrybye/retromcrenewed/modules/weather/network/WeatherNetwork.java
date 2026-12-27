package com.marrybye.retromcrenewed.modules.weather.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;
import com.marrybye.retromcrenewed.modules.weather.WeatherModule;

import cpw.mods.fml.relauncher.Side;

public final class WeatherNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("weather");

    private WeatherNetwork() {}

    /** Registers server-side placeholder handlers. Client handlers are registered by the client proxy. */
    public static void registerNoopHandlers() {
        INSTANCE.registerMessage(SnowNoopLayerHandler.class, SnowLayerMessage.class, 0, Side.CLIENT);
        INSTANCE.registerMessage(SnowNoopChunkHandler.class, SnowChunkMessage.class, 1, Side.CLIENT);
        INSTANCE.registerMessage(SnowNoopConfigHandler.class, SnowConfigSyncMessage.class, 2, Side.CLIENT);
        INSTANCE.registerMessage(OriginalBiomesNoopHandler.class, OriginalBiomesMessage.class, 3, Side.CLIENT);
        WeatherModule.LOG.debug("Registered snow network placeholders on the server side.");
    }
}
