package com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.network;

import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Empty: the clients are told about every change anyway. */
public class PacketSyncBauble implements IMessage, IMessageHandler<PacketSyncBauble, IMessage> {

    public PacketSyncBauble() {}

    public PacketSyncBauble(EntityPlayer player, int slot) {}

    @Override
    public void fromBytes(ByteBuf buffer) {}

    @Override
    public void toBytes(ByteBuf buffer) {}

    @Override
    public IMessage onMessage(PacketSyncBauble message, MessageContext context) {
        return null;
    }
}
