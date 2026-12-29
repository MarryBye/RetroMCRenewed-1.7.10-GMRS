package com.marrybye.retromcrenewed.modules.carry.network;

import com.marrybye.retromcrenewed.modules.carry.CarryRules;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What can be carried on this server. */
public class RulesMessage implements IMessage {

    private CarryRules rules;

    public RulesMessage() {}

    public RulesMessage(CarryRules rules) {
        this.rules = rules;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.rules = new CarryRules(buffer.readBoolean(), buffer.readBoolean(), readNames(buffer), readNames(buffer));
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(this.rules.isEnabled);
        buffer.writeBoolean(this.rules.machines);
        writeNames(buffer, this.rules.others);
        writeNames(buffer, this.rules.forbidden);
    }

    private static String[] readNames(ByteBuf buffer) {
        String[] names = new String[buffer.readUnsignedShort()];
        for (int i = 0; i < names.length; i++) names[i] = ByteBufUtils.readUTF8String(buffer);
        return names;
    }

    private static void writeNames(ByteBuf buffer, String[] names) {
        buffer.writeShort(names.length);
        for (String name : names) ByteBufUtils.writeUTF8String(buffer, name);
    }

    public CarryRules getRules() {
        return this.rules;
    }

    public static class Handler implements IMessageHandler<RulesMessage, IMessage> {

        @Override
        public IMessage onMessage(RulesMessage message, MessageContext context) {
            CarryRules.receive(message.rules);
            return null;
        }
    }
}
