package com.marrybye.retromcrenewed.modules.accessories.baubles;

import java.io.File;
import java.util.Locale;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.BaublesApi;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.IBauble;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded.BaubleExpandedSlots;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded.IBaubleExpanded;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.container.InventoryBaubles;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.lib.PlayerHandler;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.network.PacketHandler;

/**
 * Accessories of mods that were made for Baubles. While the game loads this class, {@code BaublesFallback} replaces the
 * package "original" in it with {@code baubles}: that is Baubles itself when it is installed, and ours when it is not.
 */
public final class Baubles {

    /** Slots that a player can have at most. */
    public static final int MAX_SLOTS = 20;

    /** Baubles itself keeps, saves and sends what is worn; only its slots are shown in the inventory. */
    public static final boolean INSTALLED = exists("baubles.common.Baubles");
    /** The first Baubles knows three types only. */
    private static final boolean EXPANDED = !INSTALLED || exists("baubles.api.expanded.BaubleExpandedSlots");
    private static final String[] FIRST_SLOTS = { "amulet", "ring", "ring", "belt" };

    /** Where our replacement saves what is worn. */
    public static final String ITEMS = "Baubles.Inventory";

    private Baubles() {}

    private static boolean exists(String name) {
        return Launch.classLoader.getResource(
            name.replace('.', '/')
                .concat(".class"))
            != null;
    }

    public static void init() {
        // The channel has to exist on both sides.
        if (!INSTALLED) PacketHandler.INSTANCE.getClass();
    }

    public static IInventory getInventory(EntityPlayer player) {
        return BaublesApi.getBaubles(player);
    }

    /** The array itself, so that items can be taken out for a moment without telling them. */
    public static ItemStack[] getStacks(EntityPlayer player) {
        return getInventory(player) instanceof InventoryBaubles baubles ? baubles.stackList : new ItemStack[0];
    }

    /** The type of a slot, or null when there is no such slot. */
    public static String getSlotType(int slot) {
        if (!EXPANDED) return slot < FIRST_SLOTS.length ? FIRST_SLOTS[slot] : null;
        return slot < BaubleExpandedSlots.slotsCurrentlyUsed() ? BaubleExpandedSlots.getSlotType(slot) : null;
    }

    /** The slots that an item fits into, or null when it is none of these. */
    public static String[] getTypes(ItemStack stack) {
        if (!(stack.getItem() instanceof IBauble bauble)) return null;
        if (EXPANDED && isExpanded(bauble)) return ((IBaubleExpanded) bauble).getBaubleTypes(stack);
        Enum<?> type = bauble.getBaubleType(stack);
        return type == null ? null
            : new String[] { type.name()
                .toLowerCase(Locale.ENGLISH) };
    }

    private static boolean isExpanded(IBauble bauble) {
        return bauble instanceof IBaubleExpanded;
    }

    public static boolean fits(EntityPlayer player, int slot, ItemStack stack) {
        IInventory inventory = getInventory(player);
        return inventory != null && slot < inventory.getSizeInventory() && inventory.isItemValidForSlot(slot, stack);
    }

    public static boolean canTake(EntityPlayer player, ItemStack stack) {
        return !(stack.getItem() instanceof IBauble bauble) || bauble.canUnequip(stack, player);
    }

    /** What Baubles does itself when it is installed. */
    public static void tick(EntityPlayer player) {
        if (INSTALLED) return;
        ItemStack[] stacks = getStacks(player);
        for (int slot = 0; slot < stacks.length; slot++) {
            ItemStack stack = stacks[slot];
            if (stack == null || !(stack.getItem() instanceof IBauble bauble)) continue;
            bauble.onWornTick(stack, player);
            if (stack.stackSize <= 0 && stacks[slot] == stack) stacks[slot] = null;
        }
    }

    public static void onLogin(EntityPlayer player) {
        if (INSTALLED) return;
        for (ItemStack stack : getStacks(player)) {
            if (stack != null && stack.getItem() instanceof IBauble bauble) bauble.onPlayerLoad(stack, player);
        }
    }

    public static void importFile(EntityPlayer player, File file, File backup) {
        PlayerHandler.loadPlayerBaubles(player, file, backup);
    }

    /** The saved things from the time before Baubles was installed, or null. */
    public static NBTTagList getLeft(NBTTagCompound tag) {
        return INSTALLED && tag.hasKey(ITEMS) ? tag.getTagList(ITEMS, 10) : null;
    }

    /** What was worn last counts, because the file of Baubles can be older and have the same things. */
    public static void moveLeft(EntityPlayer player, NBTTagList left) {
        IInventory inventory = getInventory(player);
        if (inventory == null) return;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) inventory.setInventorySlotContents(slot, null);
        for (int i = 0; i < left.tagCount(); i++) {
            NBTTagCompound entry = left.getCompoundTagAt(i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(entry);
            if (stack == null) continue;
            int slot = entry.getByte("Slot") & 255;
            if (slot < inventory.getSizeInventory() && inventory.isItemValidForSlot(slot, stack)) {
                inventory.setInventorySlotContents(slot, stack);
            } else if (!player.inventory.addItemStackToInventory(stack)) {
                player.dropPlayerItemWithRandomChoice(stack, false);
            }
        }
    }

    public static void save(EntityPlayer player, NBTTagCompound tag) {
        if (!INSTALLED) PlayerHandler.getPlayerBaubles(player)
            .saveNBT(tag);
    }

    public static void load(EntityPlayer player, NBTTagCompound tag) {
        if (INSTALLED) return;
        InventoryBaubles inventory = new InventoryBaubles(player);
        inventory.readNBT(tag);
        PlayerHandler.setPlayerBaubles(player, inventory);
    }
}
