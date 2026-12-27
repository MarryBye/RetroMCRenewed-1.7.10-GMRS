package com.marrybye.retromcrenewed.modules.carry.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.carry.Carrier;
import com.marrybye.retromcrenewed.modules.carry.CarryModule;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What a player has in the hands. The content stays on the server. */
public class CarriedLook implements IMessage {

    private int player;
    private ItemStack look;

    public CarriedLook() {}

    /** On the server, after {@code Carrier.updateLook}. */
    public CarriedLook(EntityPlayer player) {
        this.player = player.getEntityId();
        this.look = Carrier.get(player)
            .getLook();
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.player = buffer.readInt();
        this.look = ByteBufUtils.readItemStack(buffer);
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.player);
        ByteBufUtils.writeItemStack(buffer, this.look);
    }

    public static class Handler implements IMessageHandler<CarriedLook, IMessage> {

        @Override
        public IMessage onMessage(CarriedLook message, MessageContext context) {
            EntityPlayer player = CarryModule.get()
                .findPlayer(message.player);
            if (player != null) Carrier.get(player)
                .setLook(message.look);
            return null;
        }
    }
}
