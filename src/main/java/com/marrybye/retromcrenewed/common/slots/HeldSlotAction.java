package com.marrybye.retromcrenewed.common.slots;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Something that a player does with an item that holds others. The client does it at once and tells the server, which
 * does the same with what it knows itself; the message only names slots.
 */
public class HeldSlotAction implements IMessage {

    private enum Kind {

        /** A click on a place in the item in the slot. */
        CLICK {

            @Override
            boolean run(EntityPlayer player, Container container, Slot slot, HeldSlotAction action) {
                return HeldSlots.click(player, container, slot, action.place, action.button, action.goal);
            }
        },
        /** From the slot into the worn storages. */
        STOW {

            @Override
            boolean run(EntityPlayer player, Container container, Slot slot, HeldSlotAction action) {
                return HeldSlots.stow(player, slot);
            }
        },
        /** From the slot into the item in another one. */
        TRANSFER {

            @Override
            boolean run(EntityPlayer player, Container container, Slot slot, HeldSlotAction action) {
                Slot holder = getSlot(player, container, action.place);
                return holder != null && HeldSlots.transfer(player, slot, holder);
            }
        },
        /** What the player carries goes into the item in the slot. */
        PUT {

            @Override
            boolean run(EntityPlayer player, Container container, Slot slot, HeldSlotAction action) {
                return HeldSlots.putCarried(player, slot, action.button != HeldSlots.LEFT);
            }
        },
        /** On the ground, one with the button 0, otherwise as many as a slot can hold. */
        DROP {

            @Override
            boolean run(EntityPlayer player, Container container, Slot slot, HeldSlotAction action) {
                ItemStack dropped = HeldSlots.takeOut(player, slot, action.place, action.button != HeldSlots.LEFT);
                if (dropped != null) player.dropPlayerItemWithRandomChoice(dropped, true);
                return dropped != null;
            }
        };

        abstract boolean run(EntityPlayer player, Container container, Slot slot, HeldSlotAction action);
    }

    private static final Kind[] KINDS = Kind.values();
    private static final ClickGoal[] GOALS = ClickGoal.values();

    private Kind kind;
    /** The server may have opened another one in the meantime, in which the slot is something else. */
    private int window;
    private int slot;
    /** The same ones here, until the message is sent. */
    private Slot first;
    private Slot second;
    private int place;
    private int button;
    private ClickGoal goal = ClickGoal.MOUSE;

    public HeldSlotAction() {}

    private HeldSlotAction(Kind kind, Slot slot, int place, int button, ClickGoal goal) {
        this.kind = kind;
        this.first = slot;
        this.place = place;
        this.button = button;
        this.goal = goal;
    }

    /** @param holder the slot with the item, whose own slot is {@code place} */
    public static HeldSlotAction click(Slot holder, int place, int button, ClickGoal goal) {
        return new HeldSlotAction(Kind.CLICK, holder, place, button, goal);
    }

    public static HeldSlotAction stow(Slot source) {
        return new HeldSlotAction(Kind.STOW, source, 0, 0, ClickGoal.MOUSE);
    }

    public static HeldSlotAction transfer(Slot source, Slot holder) {
        HeldSlotAction action = new HeldSlotAction(Kind.TRANSFER, source, 0, 0, ClickGoal.MOUSE);
        action.second = holder;
        return action;
    }

    /** @param button the right one puts a single item there */
    public static HeldSlotAction put(Slot holder, int button) {
        return new HeldSlotAction(Kind.PUT, holder, 0, button, ClickGoal.MOUSE);
    }

    public static HeldSlotAction drop(Slot holder, int place, boolean isAll) {
        return new HeldSlotAction(Kind.DROP, holder, place, isAll ? 1 : HeldSlots.LEFT, ClickGoal.MOUSE);
    }

    /** Worn storages are only in the inventory of the player, not in the container that is open: numbers below 0. */
    private static int getNumber(Container container, Slot slot) {
        int number = slot.slotNumber;
        boolean isHere = number < container.inventorySlots.size() && container.getSlot(number) == slot;
        return isHere ? number : -1 - number;
    }

    private static Slot getSlot(EntityPlayer player, Container container, int number) {
        Container home = number < 0 ? player.inventoryContainer : container;
        int index = number < 0 ? -1 - number : number;
        return index < home.inventorySlots.size() ? home.getSlot(index) : null;
    }

    public HeldSlotAction in(Container container) {
        this.window = container.windowId;
        this.slot = getNumber(container, this.first);
        if (this.second != null) this.place = getNumber(container, this.second);
        return this;
    }

    boolean isFor(Container container) {
        return this.window == container.windowId;
    }

    /** @return whether something has changed */
    public boolean run(EntityPlayer player, Container container) {
        Slot slot = getSlot(player, container, this.slot);
        return this.kind != null && slot != null && this.kind.run(player, container, slot, this);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        int number = buffer.readUnsignedByte();
        this.kind = number < KINDS.length ? KINDS[number] : null;
        this.window = buffer.readInt();
        this.slot = buffer.readShort();
        this.place = buffer.readShort();
        this.button = buffer.readUnsignedByte();
        int target = buffer.readUnsignedByte();
        this.goal = target < GOALS.length ? GOALS[target] : ClickGoal.MOUSE;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(this.kind.ordinal());
        buffer.writeInt(this.window);
        buffer.writeShort(this.slot);
        buffer.writeShort(this.place);
        buffer.writeByte(this.button);
        buffer.writeByte(this.goal.ordinal());
    }

    public static class Handler implements IMessageHandler<HeldSlotAction, IMessage> {

        @Override
        public IMessage onMessage(HeldSlotAction message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            Container container = player.openContainer;
            if (!player.isEntityAlive() || !message.isFor(container) || !container.canInteractWith(player)) return null;
            message.run(player, container);
            container.detectAndSendChanges();
            if (container != player.inventoryContainer) player.inventoryContainer.detectAndSendChanges();
            player.updateHeldItem();
            return null;
        }
    }
}
