package com.marrybye.retromcrenewed.modules.accessories.network;

import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player clicked on an eye. */
public class HidePlace implements IMessage {

    private int place;
    private boolean isHidden;

    public HidePlace() {}

    public HidePlace(int place, boolean isHidden) {
        this.place = place;
        this.isHidden = isHidden;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.place = buffer.readUnsignedByte();
        this.isHidden = buffer.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(this.place);
        buffer.writeBoolean(this.isHidden);
    }

    public static class Handler implements IMessageHandler<HidePlace, IMessage> {

        @Override
        public IMessage onMessage(HidePlace message, MessageContext context) {
            if (message.place < PlayerAccessories.SIZE) PlayerAccessories.get(context.getServerHandler().playerEntity)
                .setHidden(message.place, message.isHidden);
            return null;
        }
    }
}
