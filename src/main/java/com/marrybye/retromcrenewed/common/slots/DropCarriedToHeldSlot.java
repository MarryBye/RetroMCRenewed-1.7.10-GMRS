package com.marrybye.retromcrenewed.common.slots;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Drops the player's carried cursor stack (whole stack or 1 item) directly onto a specific storage tab icon. */
public class DropCarriedToHeldSlot implements IMessage {

    private int holderSlot;
    private boolean singleItem;

    public DropCarriedToHeldSlot() {}

    DropCarriedToHeldSlot(int holderSlot, boolean singleItem) {
        this.holderSlot = holderSlot;
        this.singleItem = singleItem;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.holderSlot = buffer.readShort();
        this.singleItem = buffer.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeShort(this.holderSlot);
        buffer.writeBoolean(this.singleItem);
    }

    public static class Handler implements IMessageHandler<DropCarriedToHeldSlot, IMessage> {

        @Override
        public IMessage onMessage(DropCarriedToHeldSlot message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Container container = player.openContainer;
            if (message.holderSlot < 0 || message.holderSlot >= container.inventorySlots.size()
                || !container.canInteractWith(player)) {
                return null;
            }
            HeldSlots.dropCarriedIntoHolder(player, container.getSlot(message.holderSlot), message.singleItem);
            container.detectAndSendChanges();
            player.updateHeldItem();
            return null;
        }
    }
}
