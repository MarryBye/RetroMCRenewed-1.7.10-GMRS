package com.marrybye.retromcrenewed.common.slots;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Quick-moves a stack from a player slot (e.g. hotbar) into the currently open storage accessory tab. */
public class TransferToHeldSlot implements IMessage {

    private int sourceSlot;
    private int holderSlot;

    public TransferToHeldSlot() {}

    TransferToHeldSlot(int sourceSlot, int holderSlot) {
        this.sourceSlot = sourceSlot;
        this.holderSlot = holderSlot;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.sourceSlot = buffer.readShort();
        this.holderSlot = buffer.readShort();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeShort(this.sourceSlot);
        buffer.writeShort(this.holderSlot);
    }

    public static class Handler implements IMessageHandler<TransferToHeldSlot, IMessage> {

        @Override
        public IMessage onMessage(TransferToHeldSlot message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Container container = player.openContainer;
            int size = container.inventorySlots.size();
            if (message.sourceSlot < 0 || message.sourceSlot >= size
                || message.holderSlot < 0
                || message.holderSlot >= size
                || !container.canInteractWith(player)) {
                return null;
            }
            HeldSlots
                .transferToHolder(player, container.getSlot(message.sourceSlot), container.getSlot(message.holderSlot));
            container.detectAndSendChanges();
            player.updateHeldItem();
            return null;
        }
    }
}
