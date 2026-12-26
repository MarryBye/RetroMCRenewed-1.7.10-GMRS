package com.marrybye.retromcrenewed.modules.accessories.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player begins or stops to look through the worn spyglass. */
public class UseSpyglass implements IMessage {

    private boolean isUsed;

    public UseSpyglass() {}

    public UseSpyglass(boolean isUsed) {
        this.isUsed = isUsed;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.isUsed = buffer.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeBoolean(this.isUsed);
    }

    public static class Handler implements IMessageHandler<UseSpyglass, IMessage> {

        @Override
        public IMessage onMessage(UseSpyglass message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            PlayerAccessories accessories = PlayerAccessories.get(player);
            boolean before = accessories.isScoping();
            accessories.setScoping(message.isUsed);
            if (accessories.isScoping() != before) ItemSpyglass.play(player, message.isUsed ? "use" : "stop_using");
            return null;
        }
    }
}
