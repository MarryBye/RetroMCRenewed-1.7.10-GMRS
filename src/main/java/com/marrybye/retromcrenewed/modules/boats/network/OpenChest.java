package com.marrybye.retromcrenewed.modules.boats.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.common.inventory.ContainerWideChest;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityChestBoat;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The key of the inventory opens the chest of the boat the player sits in. */
public class OpenChest implements IMessage {

    @Override
    public void fromBytes(ByteBuf buffer) {}

    @Override
    public void toBytes(ByteBuf buffer) {}

    public static class Handler implements IMessageHandler<OpenChest, IMessage> {

        @Override
        public IMessage onMessage(OpenChest message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player.ridingEntity instanceof EntityChestBoat boat) ContainerWideChest.open(player, boat);
            return null;
        }
    }
}
