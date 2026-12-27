package com.marrybye.retromcrenewed.modules.carry.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.carry.Carrying;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player wants to pick up the block at which they look, or to put theirs down there. */
public class CarryRequest implements IMessage {

    private boolean isPickUp;
    private int x;
    private int y;
    private int z;
    private int side;

    public CarryRequest() {}

    public CarryRequest(boolean isPickUp, int x, int y, int z, int side) {
        this.isPickUp = isPickUp;
        this.x = x;
        this.y = y;
        this.z = z;
        this.side = side;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.isPickUp = buffer.readBoolean();
        this.x = buffer.readInt();
        this.y = buffer.readUnsignedByte();
        this.z = buffer.readInt();
        this.side = buffer.readUnsignedByte();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(this.isPickUp);
        buffer.writeInt(this.x);
        buffer.writeByte(this.y);
        buffer.writeInt(this.z);
        buffer.writeByte(this.side);
    }

    public static class Handler implements IMessageHandler<CarryRequest, IMessage> {

        @Override
        public IMessage onMessage(CarryRequest message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Carrying.Result result = message.isPickUp
                ? Carrying.pickUp(player, message.x, message.y, message.z, message.side)
                : Carrying.putDown(player, message.x, message.y, message.z, message.side);
            return result == Carrying.Result.IGNORED ? null : new CarryAnswer(result);
        }
    }
}
