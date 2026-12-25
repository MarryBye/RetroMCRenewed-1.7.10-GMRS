package com.marrybye.retromcrenewed.common.slots;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player clicked on a slot of an item. */
public class ClickHeldSlot implements IMessage {

    private int slot;
    private int place;
    private int button;
    private boolean isQuick;

    public ClickHeldSlot() {}

    ClickHeldSlot(int slot, int place, int button, boolean isQuick) {
        this.slot = slot;
        this.place = place;
        this.button = button;
        this.isQuick = isQuick;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.slot = buffer.readShort();
        this.place = buffer.readUnsignedByte();
        this.button = buffer.readUnsignedByte();
        this.isQuick = buffer.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeShort(this.slot);
        buffer.writeByte(this.place);
        buffer.writeByte(this.button);
        buffer.writeBoolean(this.isQuick);
    }

    public static class Handler implements IMessageHandler<ClickHeldSlot, IMessage> {

        @Override
        public IMessage onMessage(ClickHeldSlot message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Container container = player.openContainer;
            if (message.slot < 0 || message.slot >= container.inventorySlots.size()
                || !container.canInteractWith(player)) return null;
            HeldSlots.click(player, container.getSlot(message.slot), message.place, message.button, message.isQuick);
            container.detectAndSendChanges();
            player.updateHeldItem();
            return null;
        }
    }
}
