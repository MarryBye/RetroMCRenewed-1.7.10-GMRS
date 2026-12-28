package com.marrybye.retromcrenewed.modules.emi.network;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.emi.EmiModule;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What {@code /emi} opens for a player. */
public final class ViewMessage implements IMessage {

    public enum View {

        RECIPE,
        TREE,
        TREE_GOAL,
        TREE_RESOLUTION;

        public boolean hasRecipe() {
            return this != TREE;
        }
    }

    private View view;
    private ResourceLocation recipe;

    public ViewMessage() {}

    /** @param recipe null for {@link View#TREE} */
    public ViewMessage(View view, ResourceLocation recipe) {
        this.view = view;
        this.recipe = recipe;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.view = View.values()[buf.readByte()];
        if (this.view.hasRecipe()) this.recipe = new ResourceLocation(ByteBufUtils.readUTF8String(buf));
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.view.ordinal());
        if (this.view.hasRecipe()) ByteBufUtils.writeUTF8String(buf, this.recipe.toString());
    }

    public static final class Handler implements IMessageHandler<ViewMessage, IMessage> {

        @Override
        public IMessage onMessage(ViewMessage message, MessageContext context) {
            EmiModule.get()
                .view(message.view, message.recipe);
            return null;
        }
    }
}
