package com.marrybye.retromcrenewed.modules.weather.client.network;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.modules.weather.client.OriginalBiomes;
import com.marrybye.retromcrenewed.modules.weather.network.OriginalBiomesMessage;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

public class OriginalBiomesClientHandler implements IMessageHandler<OriginalBiomesMessage, IMessage> {

    @Override
    public IMessage onMessage(OriginalBiomesMessage message, MessageContext ctx) {
        Minecraft.getMinecraft()
            .func_152344_a(() -> OriginalBiomes.put(message.getChunkX(), message.getChunkZ(), message.getIds()));
        return null;
    }
}
