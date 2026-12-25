package com.marrybye.retromcrenewed.modules.boats.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** ServerboundMoveVehiclePacket and ServerboundPaddleBoatPacket of 26.4: the player steers the boat on their side. */
public class MoveBoat implements IMessage {

    private double x;
    private double y;
    private double z;
    private float yaw;
    private byte paddles;

    public MoveBoat() {}

    public MoveBoat(EntityModernBoat boat, byte paddles) {
        this.x = boat.posX;
        this.y = boat.posY;
        this.z = boat.posZ;
        this.yaw = boat.rotationYaw;
        this.paddles = paddles;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
        this.yaw = buffer.readFloat();
        this.paddles = buffer.readByte();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.yaw);
        buffer.writeByte(this.paddles);
    }

    /** FML processes mod packets in the network tick of the server, so the boat can be moved right here. */
    public static class Handler implements IMessageHandler<MoveBoat, IMessage> {

        @Override
        public IMessage onMessage(MoveBoat message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            // The sum is no number if one of them is none.
            double sum = message.x + message.y + message.z + message.yaw;
            if (Double.isNaN(sum) || Double.isInfinite(sum)) return null;
            if (!(player.ridingEntity instanceof EntityModernBoat boat) || boat.riddenByEntity != player) return null;
            boat.setPaddles(message.paddles);
            return boat.moveByPlayer(message.x, message.y, message.z, message.yaw) ? null : new CorrectBoat(boat);
        }
    }
}
