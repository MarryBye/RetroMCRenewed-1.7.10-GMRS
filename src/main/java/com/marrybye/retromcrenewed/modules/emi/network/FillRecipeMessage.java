package com.marrybye.retromcrenewed.modules.emi.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.emi.RecipeFilling;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Puts the ingredients of a recipe into the slots of the open container. */
public final class FillRecipeMessage implements IMessage {

    /** No container has that many slots; a wrong message shall not fill the memory. */
    private static final int LIMIT = 4096;

    private int window;
    private RecipeFilling.Then then;
    private int[] sources;
    private int[] crafting;
    private int output;
    private List<ItemStack> stacks;

    public FillRecipeMessage() {}

    /** @param output null if the recipe has none in this container; there may be null in {@code crafting} */
    public FillRecipeMessage(Container container, RecipeFilling.Then then, List<Slot> sources, List<Slot> crafting,
        Slot output, List<ItemStack> stacks) {
        this.window = container.windowId;
        this.then = then;
        this.sources = numbers(sources);
        this.crafting = numbers(crafting);
        this.output = number(output);
        this.stacks = stacks;
    }

    private static int number(Slot slot) {
        return slot == null ? -1 : slot.slotNumber;
    }

    private static int[] numbers(List<Slot> slots) {
        return slots.stream()
            .mapToInt(FillRecipeMessage::number)
            .toArray();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.window = buf.readInt();
        this.then = RecipeFilling.Then.values()[buf.readByte()];
        this.sources = readNumbers(buf);
        this.crafting = readNumbers(buf);
        this.output = buf.readShort();
        int count = readCount(buf);
        this.stacks = new ArrayList<>();
        for (int i = 0; i < count; i++) this.stacks.add(ByteBufUtils.readItemStack(buf));
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.window);
        buf.writeByte(this.then.ordinal());
        writeNumbers(buf, this.sources);
        writeNumbers(buf, this.crafting);
        buf.writeShort(this.output);
        buf.writeShort(this.stacks.size());
        for (ItemStack stack : this.stacks) ByteBufUtils.writeItemStack(buf, stack);
    }

    private static int readCount(ByteBuf buf) {
        int count = buf.readShort();
        if (count < 0 || count > LIMIT) throw new IllegalArgumentException("Wrong number of slots: " + count);
        return count;
    }

    private static int[] readNumbers(ByteBuf buf) {
        int[] numbers = new int[readCount(buf)];
        for (int i = 0; i < numbers.length; i++) numbers[i] = buf.readShort();
        return numbers;
    }

    private static void writeNumbers(ByteBuf buf, int[] numbers) {
        buf.writeShort(numbers.length);
        for (int number : numbers) buf.writeShort(number);
    }

    public static final class Handler implements IMessageHandler<FillRecipeMessage, IMessage> {

        @Override
        public IMessage onMessage(FillRecipeMessage message, MessageContext context) {
            RecipeFilling.fill(
                context.getServerHandler().playerEntity,
                message.window,
                message.then,
                message.sources,
                message.crafting,
                message.output,
                message.stacks);
            return null;
        }
    }
}
