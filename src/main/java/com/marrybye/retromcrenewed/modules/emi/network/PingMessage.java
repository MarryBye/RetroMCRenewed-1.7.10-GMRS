package com.marrybye.retromcrenewed.modules.emi.network;

import com.marrybye.retromcrenewed.modules.emi.EmiModule;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The server has this module as well and can fill recipes and create items. */
public final class PingMessage implements IMessage {

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static final class Handler implements IMessageHandler<PingMessage, IMessage> {

        @Override
        public IMessage onMessage(PingMessage message, MessageContext context) {
            EmiModule.get()
                .onServerFound();
            return null;
        }
    }
}
