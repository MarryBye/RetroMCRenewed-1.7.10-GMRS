package com.marrybye.retromcrenewed.modules.spears;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

final class SpearsNetwork {

    /** What an entity does with its spear. */
    static final int STOP = 0;
    static final int START = 1;
    static final int HIT = 2;

    private static final ModuleChannel CHANNEL = ModuleChannel.create("spears");

    private SpearsNetwork() {}

    static void init() {
        CHANNEL.toServer(StabHandler.class, Stab.class)
            .toClient(EventHandler.class, Event.class);
    }

    static void sendStab() {
        CHANNEL.sendToServer(new Stab());
    }

    /** To everybody who sees the entity, and to itself. */
    static void send(Entity entity, int event) {
        if (!(entity.worldObj instanceof WorldServer world)) return;
        Packet packet = CHANNEL.getPacketFrom(new Event(entity.getEntityId(), event));
        world.getEntityTracker()
            .func_151248_b(entity, packet);
    }

    /** A left click with a spear. */
    public static final class Stab implements IMessage {

        @Override
        public void fromBytes(ByteBuf buffer) {}

        @Override
        public void toBytes(ByteBuf buffer) {}
    }

    public static final class StabHandler implements IMessageHandler<Stab, IMessage> {

        @Override
        public IMessage onMessage(Stab message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            SpearsModule.get()
                .stab(player);
            return null;
        }
    }

    public static final class Event implements IMessage {

        private int entity;
        private int event;

        public Event() {}

        private Event(int entity, int event) {
            this.entity = entity;
            this.event = event;
        }

        @Override
        public void fromBytes(ByteBuf buffer) {
            this.entity = buffer.readInt();
            this.event = buffer.readByte();
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            buffer.writeInt(this.entity);
            buffer.writeByte(this.event);
        }
    }

    public static final class EventHandler implements IMessageHandler<Event, IMessage> {

        @Override
        public IMessage onMessage(Event message, MessageContext context) {
            SpearsModule.get()
                .onSpearEvent(message.entity, message.event);
            return null;
        }
    }
}
