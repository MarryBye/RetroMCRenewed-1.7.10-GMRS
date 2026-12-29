package com.marrybye.retromcrenewed.common.slots;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** What can be done with the slots of items, on both sides alike. */
public final class HeldSlots {

    public static final String INSERT = "retromcrenewed:item.bundle.insert";
    public static final String INSERT_FAIL = "retromcrenewed:item.bundle.insert_fail";
    public static final String REMOVE = "retromcrenewed:item.bundle.remove_one";

    static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static ModuleChannel channel;

    private HeldSlots() {}

    public static void init() {
        channel = ModuleChannel.create("slots");
        channel.toServer(HeldSlotAction.Handler.class, HeldSlotAction.class);
    }

    public static void send(HeldSlotAction action) {
        channel.sendToServer(action);
    }

    /** The item in this slot whose own slots can be used there, or null. */
    public static ItemStack getHolder(Slot slot) {
        ItemStack stack = slot.getStack();
        // Not in the results of crafting and trades, or where it is only a picture.
        return isHolder(stack) && slot.isItemValid(stack) && !SlotKinds.isFake(slot) ? stack : null;
    }

    private static boolean isHolder(ItemStack stack) {
        return stack != null && stack.stackSize == 1 && stack.getItem() instanceof IItemWithSlots;
    }

    /** The slots with the storages that the player wears. They are in the inventory whatever screen is open. */
    public static List<Slot> getWorn(EntityPlayer player) {
        List<Slot> worn = new ArrayList<>();
        for (Slot slot : (List<Slot>) player.inventoryContainer.inventorySlots) {
            if (slot.inventory != player.inventory && getHolder(slot) != null) worn.add(slot);
        }
        return worn;
    }

    /** The worn storage that gets these items first, or null. */
    public static Slot findDestination(EntityPlayer player, ItemStack stack) {
        for (Slot slot : StorageTrinkets.rank(getWorn(player), stack)) {
            if (StorageTrinkets.hasRoom(slot.getStack(), stack)) return slot;
        }
        return null;
    }

    /** From any slot into the worn storages, the most suitable one first. */
    static boolean stow(EntityPlayer player, Slot source) {
        if (!source.getHasStack()) return false;
        List<Slot> worn = getWorn(player);
        worn.remove(source);
        return move(player, source, StorageTrinkets.rank(worn, source.getStack()));
    }

    static boolean transfer(EntityPlayer player, Slot source, Slot holder) {
        if (source == holder || getHolder(holder) == null || !SlotKinds.isReal(holder, player)) return false;
        return move(player, source, Collections.singletonList(holder));
    }

    /** Takes the items as a click does, so that recipes and traders get what they cost. */
    private static boolean move(EntityPlayer player, Slot source, List<Slot> holders) {
        ItemStack stack = source.getStack();
        if (stack == null || holders.isEmpty() || !SlotKinds.isReal(source, player)) return false;
        int size = stack.stackSize;
        ItemStack rest = stack.copy();
        for (Slot holder : holders) insertAll(
            holder.getStack()
                .copy(),
            rest);
        int moved = size - rest.stackSize;
        // Results can only be taken as a whole.
        ItemStack taken = moved == 0 || moved < size && SlotKinds.isResult(source) ? null : source.decrStackSize(moved);
        if (taken == null) {
            play(player, INSERT_FAIL);
            return false;
        }
        source.onPickupFromSlot(player, taken);
        for (Slot holder : holders) {
            ItemStack storage = holder.getStack();
            if (taken.stackSize > 0 && insertAll(storage, taken)) holder.putStack(storage);
        }
        if (taken.stackSize > 0 && !player.inventory.addItemStackToInventory(taken))
            player.dropPlayerItemWithRandomChoice(taken, false);
        source.onSlotChanged();
        play(player, INSERT);
        return true;
    }

    static boolean putCarried(EntityPlayer player, Slot slot, boolean isSingle) {
        ItemStack carried = player.inventory.getItemStack();
        ItemStack holder = getHolder(slot);
        if (carried == null || holder == null || !SlotKinds.isReal(slot, player)) return false;
        ItemStack part = isSingle ? withSize(carried, 1) : carried;
        boolean isMoved = insertAll(holder, part);
        if (isMoved && isSingle) carried.stackSize--;
        finishInsert(player, slot, holder, isMoved);
        return isMoved;
    }

    private static void finishInsert(EntityPlayer player, Slot slot, ItemStack holder, boolean isMoved) {
        if (player.inventory.getItemStack().stackSize <= 0) player.inventory.setItemStack(null);
        // Inventories of other mods may have given a copy.
        if (isMoved) slot.putStack(holder);
        play(player, isMoved ? INSERT : INSERT_FAIL);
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
        if (inside != null && !SlotKinds.isSame(inside, stack)) return 0;
        int moved = Math.min(Math.min(most, stack.stackSize), item.getRoom(holder, place, stack));
        if (moved <= 0) return 0;
        contents.set(place, withSize(stack, moved + (inside == null ? 0 : inside.stackSize)));
        item.setContents(holder, contents);
        stack.stackSize -= moved;
        return moved;
    }

    /** Moves as many as fit from the stack to others of the same kind in the holder. */
    public static boolean insertToSame(ItemStack holder, ItemStack stack) {
        return insert(holder, stack, false);
    }

    /** Moves as many as fit from the stack into the holder, first to others of the same kind. */
    public static boolean insertAll(ItemStack holder, ItemStack stack) {
        return insert(holder, stack, false) | insert(holder, stack, true);
    }

    private static boolean insert(ItemStack holder, ItemStack stack, boolean isEmptyToo) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        int before = stack.stackSize;
        // The number of slots changes on the way.
        for (int place = 0; stack.stackSize > 0; place++) {
            List<ItemStack> contents = item.getContents(holder);
            if (place >= contents.size()) break;
            if (isEmptyToo || contents.get(place) != null || item.getKept(holder, place) != null)
                insert(holder, place, stack, stack.stackSize);
        }
        return stack.stackSize < before;
    }

    private static ItemStack removeLast(ItemStack holder) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        for (int place = contents.size() - 1; place >= 0; place--) {
            if (contents.get(place) == null) continue;
            return take(holder, contents, place);
        }
        return null;
    }

    /** One stack of these items out of the holder, or null. */
    public static ItemStack take(ItemStack holder, ItemStack kind) {
        List<ItemStack> contents = ((IItemWithSlots) holder.getItem()).getContents(holder);
        for (int place = 0; place < contents.size(); place++) {
            ItemStack inside = contents.get(place);
            if (inside != null && SlotKinds.isSame(inside, kind)) return take(holder, contents, place);
        }
        return null;
    }

    private static ItemStack take(ItemStack holder, List<ItemStack> contents, int place) {
        ItemStack inside = contents.get(place);
        ItemStack taken = inside.splitStack(getStack(inside));
        if (inside.stackSize <= 0) contents.set(place, null);
        ((IItemWithSlots) holder.getItem()).setContents(holder, contents);
        return taken;
    }

    /** What is thrown away out of a place of the item in the slot, or null. */
    public static ItemStack takeOut(EntityPlayer player, Slot slot, int place, boolean isAll) {
        ItemStack holder = getHolder(slot);
        if (holder == null || !SlotKinds.isReal(slot, player) || player.inventory.getItemStack() != null) return null;
        ItemStack taken = takeOut(holder, place, isAll);
        if (taken == null) return null;
        play(player, REMOVE);
        slot.putStack(holder);
        return taken;
    }

    static ItemStack takeOut(ItemStack holder, int place, boolean isAll) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        ItemStack inside = place < 0 || place >= contents.size() ? null : contents.get(place);
        if (inside == null) return null;
        ItemStack taken = inside.splitStack(isAll ? getStack(inside) : 1);
        if (inside.stackSize <= 0) contents.set(place, null);
        item.setContents(holder, contents);
        return taken;
    }

    /** As much of it as fits into a normal slot. */
    private static int getStack(ItemStack inside) {
        return Math.min(inside.stackSize, inside.getMaxStackSize());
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
    static boolean click(EntityPlayer player, Container container, Slot slot, int place, int button, ClickGoal goal) {
        ItemStack holder = getHolder(slot);
        if (holder == null || !SlotKinds.isReal(slot, player)) return false;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        if (place < 0 || place >= contents.size() || button != LEFT && button != RIGHT) return false;
        ItemStack inside = contents.get(place);
        ItemStack carried = player.inventory.getItemStack();
        String sound = REMOVE;
        if (goal != ClickGoal.MOUSE) {
            if (inside == null) return false;
            ItemStack part = inside.splitStack(getStack(inside));
            boolean isMoved = goal == ClickGoal.CONTAINER ? moveToContainer(player, container, part)
                : moveToInventory(player.inventory, part, goal);
            inside.stackSize += part.stackSize;
            if (!isMoved) return false;
            contents.set(place, inside.stackSize <= 0 ? null : inside);
            item.setContents(holder, contents);
        } else if (carried == null) {
            if (inside == null) {
                if (button != RIGHT || item.getKept(holder, place) == null) return false;
                item.forget(holder, place);
                play(player, REMOVE);
                slot.putStack(holder);
                return true;
            }
            int most = getStack(inside);
            ItemStack taken = inside.splitStack(button == RIGHT ? (most + 1) / 2 : most);
            contents.set(place, inside.stackSize <= 0 ? null : inside);
            item.setContents(holder, contents);
            player.inventory.setItemStack(taken);
        } else if (insert(holder, place, carried, button == RIGHT ? 1 : carried.stackSize) > 0) {
            if (carried.stackSize <= 0) player.inventory.setItemStack(null);
            sound = INSERT;
        } else if (inside == null || button == RIGHT || !swap(player.inventory, holder, place)) {
            play(player, INSERT_FAIL);
            return false;
        }
        play(player, sound);
        slot.putStack(holder);
        return true;
    }

    private static boolean swap(InventoryPlayer inventory, ItemStack holder, int place) {
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        ItemStack carried = inventory.getItemStack();
        if (!item.accepts(carried)) return false;
        List<ItemStack> contents = item.getContents(holder);
        ItemStack inside = contents.get(place);
        if (SlotKinds.isSame(inside, carried) || inside.stackSize > getStack(inside)) return false;
        ItemStack without = holder.copy();
        contents.set(place, null);
        item.setContents(without, contents);
        item.forget(without, place);
        int empty = item.getContents(without)
            .indexOf(null);
        if (empty < 0 || item.getRoom(without, empty, carried) < carried.stackSize) return false;
        contents.set(place, carried);
        item.setContents(holder, contents);
        inventory.setItemStack(inside);
        return true;
    }

    /**
     * As a click with Shift on a slot of the player: every container has its own rules for it. The stack lies in such a
     * slot for that moment.
     */
    static boolean moveToContainer(EntityPlayer player, Container container, ItemStack stack) {
        int before = stack.stackSize;
        for (Slot slot : PlayerSlots.find(player, container)) {
            if (!PlayerSlots.isAboveHotbar(slot) || !SlotKinds.isReal(slot, player)) continue;
            int place = slot.getSlotIndex();
            ItemStack[] slots = player.inventory.mainInventory;
            ItemStack other = slots[place];
            slots[place] = stack.copy();
            container.transferStackInSlot(player, slot.slotNumber);
            stack.stackSize = slots[place] == null ? 0 : slots[place].stackSize;
            slots[place] = other;
            break;
        }
        return stack.stackSize < before;
    }

    /**
     * Only into the part that was asked for. Not with the method of the inventory, which would put arrows right back
     * into a quiver.
     */
    static boolean moveToInventory(InventoryPlayer inventory, ItemStack stack, ClickGoal goal) {
        int before = stack.stackSize;
        ItemStack[] slots = inventory.mainInventory;
        int most = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());
        int first = goal == ClickGoal.HOTBAR ? 0 : InventoryPlayer.getHotbarSize();
        int end = goal == ClickGoal.HOTBAR ? InventoryPlayer.getHotbarSize() : slots.length;
        for (int slot = first; slot < end; slot++) {
            ItemStack other = slots[slot];
            if (other == null || !stack.isStackable() || !SlotKinds.isSame(other, stack)) continue;
            int moved = Math.min(stack.stackSize, most - other.stackSize);
            if (moved <= 0) continue;
            other.stackSize += moved;
            stack.stackSize -= moved;
        }
        for (int slot = first; slot < end && stack.stackSize > 0; slot++) {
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
        if (carried == null || !SlotKinds.isReal(slot, player)) return false;
        ItemStack holder = getHolder(slot);
        if (holder != null && button == LEFT && ((IItemWithSlots) holder.getItem()).accepts(carried)) {
            finishInsert(player, slot, holder, insertAll(holder, carried));
            return true;
        }
        if (!isHolder(carried)) return false;
        ItemStack other = slot.getStack();
        if (button == LEFT && other != null
            && ((IItemWithSlots) carried.getItem()).accepts(other)
            && slot.isItemValid(other)) {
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
