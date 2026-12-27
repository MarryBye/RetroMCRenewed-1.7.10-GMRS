package com.marrybye.retromcrenewed.modules.workstations.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.workstations.anvil.IAnvil;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** How much of a repair kit the player wants to use on the anvil. */
public class PacketRepairPoints implements IMessage {

    private int points;

    public PacketRepairPoints() {}

    public PacketRepairPoints(int points) {
        this.points = points;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.points = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.points);
    }

    public static class Handler implements IMessageHandler<PacketRepairPoints, IMessage> {

        @Override
        public IMessage onMessage(PacketRepairPoints message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player.openContainer instanceof IAnvil anvil)
                anvil.workstations$choosePoints(Math.max(0, message.points));
            return null;
        }
    }
}
