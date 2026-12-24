package com.marrybye.retromcrenewed.modules.mobs.network;

import com.marrybye.retromcrenewed.modules.mobs.MobsModule;
import com.marrybye.retromcrenewed.modules.mobs.entity.EntityLooks;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The look of an animal or a biome mob, see {@link EntityLooks}. */
public class PacketEntityLook implements IMessage {

    private int entityId;
    private int look;

    public PacketEntityLook() {}

    public PacketEntityLook(int entityId, int look) {
        this.entityId = entityId;
        this.look = look;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.look = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeByte(this.look);
    }

    public static class Handler implements IMessageHandler<PacketEntityLook, IMessage> {

        @Override
        public IMessage onMessage(PacketEntityLook message, MessageContext ctx) {
            if (ctx.side.isClient()) MobsModule.get()
                .onEntityLook(message.entityId, message.look);
            return null;
        }
    }
}
