package com.marrybye.retromcrenewed.modules.commands.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.CommandsConfig;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The client opens the chat: if its commands have changed, for example because it became an operator, it gets them. */
public final class TreeRequest implements IMessage {

    @Override
    public void fromBytes(ByteBuf in) {}

    @Override
    public void toBytes(ByteBuf out) {}

    public static final class Handler implements IMessageHandler<TreeRequest, IMessage> {

        @Override
        public IMessage onMessage(TreeRequest message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (CommandsConfig.modernCommands) CommandsNetwork.runOnServer(() -> Commands.sendTree(player));
            return null;
        }
    }
}
