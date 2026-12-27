package com.marrybye.retromcrenewed.common.slots;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Smart-stows the stack in {@code sourceSlot} into worn storage trinkets by priority order. */
public class SmartStowSlot implements IMessage {

    private int sourceSlot;

    public SmartStowSlot() {}

    SmartStowSlot(int sourceSlot) {
        this.sourceSlot = sourceSlot;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.sourceSlot = buffer.readShort();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeShort(this.sourceSlot);
    }

    public static class Handler implements IMessageHandler<SmartStowSlot, IMessage> {

        @Override
        public IMessage onMessage(SmartStowSlot message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Container container = player.openContainer;
            if (message.sourceSlot < 0 || message.sourceSlot >= container.inventorySlots.size()
                || !container.canInteractWith(player)) {
                return null;
            }
            HeldSlots.smartStow(player, container, container.getSlot(message.sourceSlot));
            container.detectAndSendChanges();
            player.updateHeldItem();
            return null;
        }
    }
}
