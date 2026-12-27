package com.marrybye.retromcrenewed.modules.weather.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

/** Server-side placeholder handler; the server only sends these messages. */
public class OriginalBiomesNoopHandler implements IMessageHandler<OriginalBiomesMessage, IMessage> {

    @Override
    public IMessage onMessage(OriginalBiomesMessage message, MessageContext ctx) {
        return null;
    }
}
