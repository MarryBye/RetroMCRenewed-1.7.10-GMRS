package com.marrybye.retromcrenewed.modules.combat.network;

import com.marrybye.retromcrenewed.modules.combat.CombatModule;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class PacketSyncCooldown implements IMessage {

    public int ticksSinceLastSwing;
    public int shieldCooldown;

    public PacketSyncCooldown() {}

    public PacketSyncCooldown(int ticksSinceLastSwing, int shieldCooldown) {
        this.ticksSinceLastSwing = ticksSinceLastSwing;
        this.shieldCooldown = shieldCooldown;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.ticksSinceLastSwing = buf.readInt();
        this.shieldCooldown = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.ticksSinceLastSwing);
        buf.writeInt(this.shieldCooldown);
    }

    public static class Handler implements IMessageHandler<PacketSyncCooldown, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncCooldown message, MessageContext ctx) {
            CombatModule.get()
                .handleSyncCooldown(message.ticksSinceLastSwing, message.shieldCooldown);
            return null;
        }
    }
}
