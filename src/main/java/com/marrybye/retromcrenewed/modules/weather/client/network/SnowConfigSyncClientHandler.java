package com.marrybye.retromcrenewed.modules.weather.client.network;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.WeatherModule;
import com.marrybye.retromcrenewed.modules.weather.network.SnowConfigSyncMessage;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Applies the gameplay configuration sent by the server on the client thread. */
public class SnowConfigSyncClientHandler implements IMessageHandler<SnowConfigSyncMessage, IMessage> {

    @Override
    public IMessage onMessage(final SnowConfigSyncMessage message, MessageContext ctx) {
        if (!ctx.side.isClient() || message == null) {
            return null;
        }
        final WeatherConfig.Snapshot incoming = message.getSnapshot();
        Minecraft.getMinecraft()
            .func_152344_a(() -> {
                if (Minecraft.getMinecraft()
                    .isIntegratedServerRunning()) {
                    // The host shares these fields with its own server.
                    return;
                }
                boolean beforeWinter = WeatherConfig.absoluteWinter;
                boolean beforeEnabled = WeatherConfig.enabled;
                boolean beforeLogging = WeatherConfig.snowLogging;
                boolean beforeReal = WeatherConfig.realSnowLogging;
                boolean beforeLeaves = WeatherConfig.snowyLeaves;
                boolean beforePlants = WeatherConfig.snowyPlants;
                WeatherConfig.applyServerSync(incoming);
                boolean visualChanged = beforeWinter != WeatherConfig.absoluteWinter
                    || beforeEnabled != WeatherConfig.enabled
                    || beforeLogging != WeatherConfig.snowLogging
                    || beforeReal != WeatherConfig.realSnowLogging
                    || beforeLeaves != WeatherConfig.snowyLeaves
                    || beforePlants != WeatherConfig.snowyPlants;
                Minecraft mc = Minecraft.getMinecraft();
                if (visualChanged && mc.renderGlobal != null) {
                    mc.renderGlobal.loadRenderers();
                }
                WeatherModule.LOG.debug(
                    "Applied server configuration snapshot: absoluteWinter=" + WeatherConfig.absoluteWinter
                        + ", snowLogging="
                        + WeatherConfig.snowLogging
                        + ", realSnowLogging="
                        + WeatherConfig.realSnowLogging
                        + ".");
            });
        return null;
    }
}
