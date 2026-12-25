package com.marrybye.retromcrenewed.modules.commands.network;

import com.marrybye.retromcrenewed.modules.commands.CommandsModule;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The entity through whose eyes the player looks: ClientboundSetCameraPacket of 26.4. */
public final class CameraMessage implements IMessage {

    private int entity;

    public CameraMessage() {}

    public CameraMessage(int entity) {
        this.entity = entity;
    }

    @Override
    public void fromBytes(ByteBuf in) {
        this.entity = in.readInt();
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(this.entity);
    }

    public static final class Handler implements IMessageHandler<CameraMessage, IMessage> {

        @Override
        public IMessage onMessage(CameraMessage message, MessageContext context) {
            CommandsModule.getInstance()
                .receiveCamera(message.entity);
            return null;
        }
    }
}
