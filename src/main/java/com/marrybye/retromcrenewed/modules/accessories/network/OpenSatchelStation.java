package com.marrybye.retromcrenewed.modules.accessories.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.accessories.SatchelStations;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player opens a station that is built into the worn satchel. */
public class OpenSatchelStation implements IMessage {

    private String station;

    public OpenSatchelStation() {}

    public OpenSatchelStation(String station) {
        this.station = station;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.station = ByteBufUtils.readUTF8String(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeUTF8String(buffer, this.station);
    }

    public static class Handler implements IMessageHandler<OpenSatchelStation, IMessage> {

        @Override
        public IMessage onMessage(OpenSatchelStation message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player.isEntityAlive()) SatchelStations.open(player, message.station);
            return null;
        }
    }
}
