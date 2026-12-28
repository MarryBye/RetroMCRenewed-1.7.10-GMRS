package com.marrybye.retromcrenewed.modules.emi.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.emi.RecipeFilling;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** An operator or a player in creative mode takes an item out of the index, or deletes the one at the mouse. */
public final class CreateItemMessage implements IMessage {

    private boolean isToMouse;
    private ItemStack stack;

    public CreateItemMessage() {}

    /** @param stack null deletes the item at the mouse */
    public CreateItemMessage(boolean isToMouse, ItemStack stack) {
        this.isToMouse = isToMouse;
        this.stack = stack;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.isToMouse = buf.readBoolean();
        this.stack = ByteBufUtils.readItemStack(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.isToMouse);
        ByteBufUtils.writeItemStack(buf, this.stack);
    }

    public static final class Handler implements IMessageHandler<CreateItemMessage, IMessage> {

        @Override
        public IMessage onMessage(CreateItemMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (!player.capabilities.isCreativeMode && !player.canCommandSenderUseCommand(2, "give")) return null;
            ItemStack stack = message.stack;
            if (stack != null && (stack.getItem() == null || stack.stackSize <= 0)) return null;
            if (message.isToMouse) player.inventory.setItemStack(stack);
            else if (stack != null) RecipeFilling.give(player, stack);
            return null;
        }
    }
}
