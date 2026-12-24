package com.marrybye.retromcrenewed.modules.commands.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class SuggestionRequest implements IMessage {

    private static final int MAX_LENGTH = 32500;

    private int id;
    private String command;

    public SuggestionRequest() {}

    public SuggestionRequest(int id, String command) {
        this.id = id;
        this.command = command;
    }

    @Override
    public void fromBytes(ByteBuf in) {
        this.id = in.readInt();
        this.command = ByteBufUtils.readUTF8String(in);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(this.id);
        ByteBufUtils.writeUTF8String(out, this.command);
    }

    public static final class Handler implements IMessageHandler<SuggestionRequest, IMessage> {

        @Override
        public IMessage onMessage(SuggestionRequest message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (message.command.length() > MAX_LENGTH) return null;
            CommandsNetwork.runOnServer(
                () -> Commands.suggest(new CommandSource(player), message.command)
                    .thenAccept(
                        suggestions -> CommandsNetwork.INSTANCE
                            .sendTo(new SuggestionReply(message.id, suggestions), player)));
            return null;
        }
    }
}
