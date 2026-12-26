package com.marrybye.retromcrenewed.modules.accessories.network;

import java.util.Map;
import java.util.TreeMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.accessories.AccessoriesModule;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What has changed of the things that a player wears. */
public class WornItems implements IMessage {

    private int player;
    private long hidden;
    private boolean isScoping;
    private final Map<Integer, ItemStack> items = new TreeMap<>();

    public WornItems() {}

    public WornItems(EntityPlayer player) {
        this.player = player.getEntityId();
        PlayerAccessories accessories = PlayerAccessories.get(player);
        this.hidden = accessories.getHidden();
        this.isScoping = accessories.isScoping();
    }

    public void add(int place, ItemStack stack) {
        this.items.put(place, stack);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.player = buffer.readInt();
        this.hidden = buffer.readLong();
        this.isScoping = buffer.readBoolean();
        int count = buffer.readUnsignedByte();
        for (int i = 0; i < count; i++) {
            int place = buffer.readUnsignedByte();
            this.items.put(place, ByteBufUtils.readItemStack(buffer));
        }
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.player);
        buffer.writeLong(this.hidden);
        buffer.writeBoolean(this.isScoping);
        buffer.writeByte(this.items.size());
        this.items.forEach((place, stack) -> {
            buffer.writeByte(place);
            ByteBufUtils.writeItemStack(buffer, stack);
        });
    }

    public static class Handler implements IMessageHandler<WornItems, IMessage> {

        @Override
        public IMessage onMessage(WornItems message, MessageContext context) {
            EntityPlayer player = AccessoriesModule.get()
                .findPlayer(message.player);
            if (player == null) return null;
            PlayerAccessories accessories = PlayerAccessories.get(player);
            accessories.setHidden(message.hidden);
            // The own client is ahead of the server.
            if (!AccessoriesModule.get()
                .isUser(player)) accessories.setScoping(message.isScoping);
            message.items.forEach(accessories::setOwn);
            return null;
        }
    }
}
