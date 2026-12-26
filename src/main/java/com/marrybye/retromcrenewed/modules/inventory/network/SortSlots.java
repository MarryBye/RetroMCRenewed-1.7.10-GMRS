package com.marrybye.retromcrenewed.modules.inventory.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;

import com.marrybye.retromcrenewed.modules.inventory.Sorting;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** The player wants to have the inventory of a slot sorted. */
public class SortSlots implements IMessage {

    private int window;
    private int slot;
    private boolean isOwn;

    public SortSlots() {}

    /**
     * @param isOwn whether the slot is a number in the inventory of the player, which the screen of creative mode has
     *              in
     *              other places than the server, and not one of the open container
     */
    public SortSlots(int window, int slot, boolean isOwn) {
        this.window = window;
        this.slot = slot;
        this.isOwn = isOwn;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.window = buffer.readInt();
        this.slot = buffer.readShort();
        this.isOwn = buffer.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.window);
        buffer.writeShort(this.slot);
        buffer.writeBoolean(this.isOwn);
    }

    public static class Handler implements IMessageHandler<SortSlots, IMessage> {

        @Override
        public IMessage onMessage(SortSlots message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Container container = player.openContainer;
            if (container.windowId != message.window || !container.canInteractWith(player)) return null;
            if (message.isOwn) Sorting.sortOwn(player, message.slot);
            else if (message.slot >= 0 && message.slot < container.inventorySlots.size())
                Sorting.sort(Sorting.getGroup(container, container.getSlot(message.slot), player));
            container.detectAndSendChanges();
            return null;
        }
    }
}
