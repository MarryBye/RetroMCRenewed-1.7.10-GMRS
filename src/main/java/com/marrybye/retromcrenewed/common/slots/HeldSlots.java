package com.marrybye.retromcrenewed.common.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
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
        CHANNEL.toServer(TransferToHeldSlot.Handler.class, TransferToHeldSlot.class);
        CHANNEL.toServer(SmartStowSlot.Handler.class, SmartStowSlot.class);
        CHANNEL.toServer(DropCarriedToHeldSlot.Handler.class, DropCarriedToHeldSlot.class);
    }

    /** @param slot the number of the slot with the holder in the open container */
    public static void send(int slot, int place, int button, boolean isQuick) {
        CHANNEL.sendToServer(new ClickHeldSlot(slot, place, button, isQuick));
    }

    /** Sends a Shift-LMB quick-transfer from {@code sourceSlot} into {@code holderSlot} to the server. */
    public static void sendTransfer(int sourceSlot, int holderSlot) {
        CHANNEL.sendToServer(new TransferToHeldSlot(sourceSlot, holderSlot));
    }

    /** Sends a Smart Stow request for {@code sourceSlot} to the server. */
    public static void sendSmartStow(int sourceSlot) {
        CHANNEL.sendToServer(new SmartStowSlot(sourceSlot));
    }

    /** Sends a Drop-on-Tab-Icon request to the server. */
    public static void sendDropCarried(int holderSlot, boolean singleItem) {
        CHANNEL.sendToServer(new DropCarriedToHeldSlot(holderSlot, singleItem));
    }

    /**
     * Smart-stows {@code sourceSlot} (from player inventory OR any open container such as a chest/shulker) into worn
     * storage trinkets in {@link StorageTrinkets#rankDestinations} priority order, spilling across lower-priority
     * storages when higher-priority ones fill up. Returns the first destination {@link Slot} that accepted items.
     */
    @SuppressWarnings("unchecked")
    public static Slot smartStow(EntityPlayer player, Container container, Slot sourceSlot) {
        if (player == null || container == null || sourceSlot == null) return null;
        ItemStack source = sourceSlot.getStack();
        if (source == null || source.stackSize <= 0 || !sourceSlot.canTakeStack(player)) return null;

        List<Slot> holderSlots = new ArrayList<>();
        List<ItemStack> holders = new ArrayList<>();
        // Search open container first; if it has no worn accessory slots (e.g. Chest GUI), search inventoryContainer!
        collectWornHolders(player, container, sourceSlot, holderSlots, holders);
        if (holders.isEmpty() && container != player.inventoryContainer) {
            collectWornHolders(player, player.inventoryContainer, sourceSlot, holderSlots, holders);
        }
        if (holders.isEmpty()) return null;

        Slot firstTarget = null;
        for (int idx : StorageTrinkets.rankDestinations(holders, source)) {
            if (source.stackSize <= 0) break;
            Slot targetSlot = holderSlots.get(idx);
            ItemStack holder = holders.get(idx);
            if (insertAll(holder, source)) {
                targetSlot.putStack(holder);
                targetSlot.onSlotChanged();
                if (firstTarget == null) firstTarget = targetSlot;
            }
        }
        if (firstTarget != null) {
            sourceSlot.putStack(source.stackSize <= 0 ? null : source);
            sourceSlot.onSlotChanged();
            if (container != player.inventoryContainer) {
                player.inventoryContainer.detectAndSendChanges();
            }
            play(player, INSERT);
        } else {
            play(player, INSERT_FAIL);
        }
        return firstTarget;
    }

    @SuppressWarnings("unchecked")
    private static void collectWornHolders(EntityPlayer player, Container container, Slot sourceSlot,
        List<Slot> holderSlots, List<ItemStack> holders) {
        if (container == null) return;
        for (Slot slot : (List<Slot>) container.inventorySlots) {
            if (slot == sourceSlot || slot.inventory == player.inventory) continue;
            // Only collect worn accessory/trinket storage holders (not random chests' contents!)
            if (container != player.inventoryContainer) continue;
            ItemStack holder = getHolder(slot);
            if (holder != null) {
                holderSlots.add(slot);
                holders.add(holder);
            }
        }
    }

    /** Drops the player's carried cursor stack (whole stack or 1 item) directly into {@code holderSlot}. */
    public static boolean dropCarriedIntoHolder(EntityPlayer player, Slot holderSlot, boolean singleItem) {
        if (player == null || holderSlot == null) return false;
        ItemStack carried = player.inventory.getItemStack();
        ItemStack holder = getHolder(holderSlot);
        if (carried == null || carried.stackSize <= 0 || holder == null) return false;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        if (!item.accepts(carried)) {
            play(player, INSERT_FAIL);
            return false;
        }
        boolean moved;
        if (singleItem) {
            ItemStack one = withSize(carried, 1);
            moved = insertAll(holder, one);
            if (moved) {
                carried.stackSize -= 1;
                if (carried.stackSize <= 0) player.inventory.setItemStack(null);
            }
        } else {
            moved = insertAll(holder, carried);
            if (carried.stackSize <= 0) player.inventory.setItemStack(null);
        }
        if (moved) {
            holderSlot.putStack(holder);
            holderSlot.onSlotChanged();
            play(player, INSERT);
        } else {
            play(player, INSERT_FAIL);
        }
        return moved;
    }

    /**
     * Transfers as much of {@code sourceSlot}'s stack as possible into {@code holderSlot}'s storage item (respecting
     * its item filter and capacity). Works identically on client and server.
     */
    public static boolean transferToHolder(EntityPlayer player, Slot sourceSlot, Slot holderSlot) {
        if (sourceSlot == null || holderSlot == null || sourceSlot == holderSlot) return false;
        ItemStack source = sourceSlot.getStack();
        ItemStack holder = getHolder(holderSlot);
        if (source == null || source.stackSize <= 0 || holder == null) return false;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        if (!item.accepts(source)) {
            if (player != null) play(player, INSERT_FAIL);
            return false;
        }
        boolean moved = insertAll(holder, source);
        sourceSlot.putStack(source.stackSize <= 0 ? null : source);
        sourceSlot.onSlotChanged();
        holderSlot.putStack(holder);
        holderSlot.onSlotChanged();
        if (player != null) play(player, moved ? INSERT : INSERT_FAIL);
        return moved;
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

    /** Moves as many as fit from the stack into existing matching non-full stacks inside {@code holder} only. */
    public static boolean insertPartialOnly(ItemStack holder, ItemStack stack) {
        if (!isHolder(holder) || stack == null || stack.stackSize <= 0) return false;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        if (!item.accepts(stack)) return false;
        int before = stack.stackSize;
        List<ItemStack> contents = item.getContents(holder);
        for (int place = 0; place < contents.size() && stack.stackSize > 0; place++) {
            if (contents.get(place) != null) {
                insert(holder, place, stack, stack.stackSize);
            }
        }
        return stack.stackSize < before;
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
