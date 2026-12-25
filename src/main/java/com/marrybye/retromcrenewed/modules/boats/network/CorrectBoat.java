package com.marrybye.retromcrenewed.modules.boats.network;

import com.marrybye.retromcrenewed.modules.boats.BoatsModule;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** ClientboundMoveVehiclePacket of 26.4: where the boat of the player really is. */
public class CorrectBoat implements IMessage {

    public double x;
    public double y;
    public double z;
    public float yaw;

    public CorrectBoat() {}

    public CorrectBoat(EntityModernBoat boat) {
        this.x = boat.posX;
        this.y = boat.posY;
        this.z = boat.posZ;
        this.yaw = boat.rotationYaw;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.x = buffer.readDouble();
        this.y = buffer.readDouble();
        this.z = buffer.readDouble();
        this.yaw = buffer.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.yaw);
    }

    public static class Handler implements IMessageHandler<CorrectBoat, IMessage> {

        @Override
        public IMessage onMessage(CorrectBoat message, MessageContext context) {
            BoatsModule.get()
                .onCorrection(message);
            return null;
        }
    }
}
