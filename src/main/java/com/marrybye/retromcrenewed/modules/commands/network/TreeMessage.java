package com.marrybye.retromcrenewed.modules.commands.network;

import com.marrybye.retromcrenewed.modules.commands.CommandsModule;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class TreeMessage implements IMessage {

    private byte[] tree;

    public TreeMessage() {}

    public TreeMessage(byte[] tree) {
        this.tree = tree;
    }

    @Override
    public void fromBytes(ByteBuf in) {
        this.tree = new byte[in.readableBytes()];
        in.readBytes(this.tree);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeBytes(this.tree);
    }

    public static final class Handler implements IMessageHandler<TreeMessage, IMessage> {

        @Override
        public IMessage onMessage(TreeMessage message, MessageContext context) {
            CommandsModule.getInstance()
                .receiveTree(message.tree);
            return null;
        }
    }
}
