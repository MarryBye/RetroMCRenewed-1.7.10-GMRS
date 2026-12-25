package com.marrybye.retromcrenewed.common.slots;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** Clicks on the slots of items, on both sides alike. */
public final class HeldSlots {

    public static final String INSERT = "retromcrenewed:item.bundle.insert";
    public static final String INSERT_FAIL = "retromcrenewed:item.bundle.insert_fail";
    public static final String REMOVE = "retromcrenewed:item.bundle.remove_one";

    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final ModuleChannel CHANNEL = ModuleChannel.create("slots");

    private HeldSlots() {}

    public static void init() {
        CHANNEL.toServer(ClickHeldSlot.Handler.class, ClickHeldSlot.class);
    }

    /** @param slot the number of the slot with the holder in the open container */
    public static void send(int slot, int place, int button, boolean isQuick) {
        CHANNEL.sendToServer(new ClickHeldSlot(slot, place, button, isQuick));
    }

    /** The item in this slot whose own slots can be used there, or null. */
    public static ItemStack getHolder(Slot slot) {
        ItemStack stack = slot.getStack();
        // Not in the results of crafting and trades.
        return isHolder(stack) && slot.isItemValid(stack) ? stack : null;
    }

    private static boolean isHolder(ItemStack stack) {
        return stack != null && stack.stackSize == 1 && stack.getItem() instanceof IItemWithSlots;
    }

    private static boolean isSame(ItemStack first, ItemStack second) {
        return first.isItemEqual(second) && ItemStack.areItemStackTagsEqual(first, second);
    }

    private static ItemStack withSize(ItemStack stack, int size) {
        ItemStack copy = stack.copy();
        copy.stackSize = size;
        return copy;
    }

    /** Moves as many as fit from the stack into one slot. */
    private static int insert(ItemStack holder, int place, ItemStack stack, int most) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        if (!item.accepts(stack)) return 0;
        List<ItemStack> contents = item.getContents(holder);
        ItemStack inside = contents.get(place);
        if (inside != null && !isSame(inside, stack)) return 0;
        int moved = Math.min(Math.min(most, stack.stackSize), item.getRoom(holder, place, stack));
        if (moved <= 0) return 0;
        contents.set(place, withSize(stack, moved + (inside == null ? 0 : inside.stackSize)));
        item.setContents(holder, contents);
        stack.stackSize -= moved;
        return moved;
    }

    /** Moves as many as fit from the stack into the holder, first to others of the same kind. */
    public static boolean insertAll(ItemStack holder, ItemStack stack) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        int before = stack.stackSize;
        for (int pass = 0; pass < 2; pass++) {
            // The number of slots changes on the way.
            for (int place = 0; stack.stackSize > 0; place++) {
                List<ItemStack> contents = item.getContents(holder);
                if (place >= contents.size()) break;
                if (contents.get(place) != null || pass > 0) insert(holder, place, stack, stack.stackSize);
            }
        }
        return stack.stackSize < before;
    }

    private static ItemStack removeLast(ItemStack holder) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        for (int place = contents.size() - 1; place >= 0; place--) {
            if (contents.get(place) == null) continue;
            ItemStack stack = contents.set(place, null);
            item.setContents(holder, contents);
            return stack;
        }
        return null;
    }

    private static void play(EntityPlayer player, String sound) {
        if (player.worldObj.isRemote) player.playSound(sound, 0.8F, 0.8F + player.worldObj.rand.nextFloat() * 0.4F);
    }

    /**
     * A click on a slot of an item, with the rules of all other slots.
     *
     * @param slot  that with the item
     * @param place the number of the slot in the item
     */
    public static void click(EntityPlayer player, Slot slot, int place, int button, boolean isQuick) {
        ItemStack holder = getHolder(slot);
        if (holder == null) return;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        if (place < 0 || place >= contents.size() || button != LEFT && button != RIGHT) return;
        ItemStack inside = contents.get(place);
        ItemStack carried = player.inventory.getItemStack();
        String sound = REMOVE;
        if (isQuick) {
            if (inside == null || !moveToInventory(player.inventory, inside)) return;
            contents.set(place, inside.stackSize <= 0 ? null : inside);
            item.setContents(holder, contents);
        } else if (carried == null) {
            if (inside == null) return;
            ItemStack taken = inside.splitStack(button == RIGHT ? (inside.stackSize + 1) / 2 : inside.stackSize);
            contents.set(place, inside.stackSize <= 0 ? null : inside);
            item.setContents(holder, contents);
            player.inventory.setItemStack(taken);
        } else if (insert(holder, place, carried, button == RIGHT ? 1 : carried.stackSize) > 0) {
            if (carried.stackSize <= 0) player.inventory.setItemStack(null);
            sound = INSERT;
        } else if (inside == null || button == RIGHT || !swap(player.inventory, holder, place)) {
            play(player, INSERT_FAIL);
            return;
        }
        play(player, sound);
        // Inventories of other mods may have given a copy.
        slot.putStack(holder);
        slot.onSlotChanged();
    }

    private static boolean swap(InventoryPlayer inventory, ItemStack holder, int place) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        ItemStack carried = inventory.getItemStack();
        if (!item.accepts(carried)) return false;
        List<ItemStack> contents = item.getContents(holder);
        ItemStack inside = contents.get(place);
        if (isSame(inside, carried)) return false;
        ItemStack without = holder.copy();
        contents.set(place, null);
        item.setContents(without, contents);
        int empty = item.getContents(without)
            .indexOf(null);
        if (empty < 0 || item.getRoom(without, empty, carried) < carried.stackSize) return false;
        contents.set(place, carried);
        item.setContents(holder, contents);
        inventory.setItemStack(inside);
        return true;
    }

    /** Not with the method of the inventory, which would put arrows right back into a quiver. */
    private static boolean moveToInventory(InventoryPlayer inventory, ItemStack stack) {
        int before = stack.stackSize;
        ItemStack[] slots = inventory.mainInventory;
        int most = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());
        for (ItemStack other : slots) {
            if (other == null || !stack.isStackable() || !isSame(other, stack)) continue;
            int moved = Math.min(stack.stackSize, most - other.stackSize);
            if (moved <= 0) continue;
            other.stackSize += moved;
            stack.stackSize -= moved;
        }
        for (int slot = 0; slot < slots.length && stack.stackSize > 0; slot++) {
            if (slots[slot] == null) slots[slot] = stack.splitStack(Math.min(stack.stackSize, most));
        }
        return stack.stackSize < before;
    }

    /**
     * BundleItem of 26.4: an item is put into the holder with a left click on it, or on the item with the holder. A
     * right click with the holder on an empty slot takes the last thing out.
     *
     * @return whether the click is done
     */
    public static boolean clickWithItem(EntityPlayer player, Slot slot, int button) {
        ItemStack carried = player.inventory.getItemStack();
        if (carried == null) return false;
        ItemStack holder = getHolder(slot);
        if (holder != null && button == LEFT && ((IItemWithSlots) holder.getItem()).accepts(carried)) {
            boolean isMoved = insertAll(holder, carried);
            if (carried.stackSize <= 0) player.inventory.setItemStack(null);
            slot.putStack(holder);
            play(player, isMoved ? INSERT : INSERT_FAIL);
            return true;
        }
        if (!isHolder(carried)) return false;
        ItemStack other = slot.getStack();
        if (button == LEFT && other != null
            && ((IItemWithSlots) carried.getItem()).accepts(other)
            && slot.isItemValid(other)
            && slot.canTakeStack(player)) {
            boolean isMoved = insertAll(carried, other);
            slot.putStack(other.stackSize <= 0 ? null : other);
            play(player, isMoved ? INSERT : INSERT_FAIL);
            return true;
        }
        if (button != RIGHT || other != null) return false;
        ItemStack before = carried.copy();
        ItemStack last = removeLast(carried);
        if (last == null || !slot.isItemValid(last) || last.stackSize > slot.getSlotStackLimit()) {
            carried.setTagCompound(before.getTagCompound());
            return last != null;
        }
        slot.putStack(last);
        play(player, REMOVE);
        return true;
    }
}
