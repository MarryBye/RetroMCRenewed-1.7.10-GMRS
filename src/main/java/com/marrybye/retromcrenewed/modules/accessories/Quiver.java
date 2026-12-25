package com.marrybye.retromcrenewed.modules.accessories;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.retromcrenewed.modules.potions.Arrows;

/** The arrows in a quiver, in slots like those of any inventory. The first ones are shot first. */
public final class Quiver implements Arrows.Store {

    /** Four stacks. */
    public static final int CAPACITY = 256;
    /** So many kinds or parts of stacks at most, or the slots would not fit on the screen. */
    static final int MAX_SLOTS = 12;

    private static final String ARROWS = "Arrows";
    /** Not in the number of an item, which only has a byte. */
    private static final String COUNT = "Amount";

    /** The quiver that a player wears, or null. */
    public static ItemStack getWorn(EntityPlayer player) {
        PlayerAccessories accessories = PlayerAccessories.get(player);
        return accessories == null ? null : accessories.get(WornSlot.QUIVER);
    }

    public static List<ItemStack> getArrows(ItemStack quiver) {
        List<ItemStack> arrows = new ArrayList<>();
        if (quiver == null || !quiver.hasTagCompound()) return arrows;
        NBTTagList list = quiver.getTagCompound()
            .getTagList(ARROWS, 10);
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack stack = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
            if (stack == null) continue;
            stack.stackSize = list.getCompoundTagAt(i)
                .getInteger(COUNT);
            // Older quivers had no slots, but all arrows of a kind in one place.
            while (stack.stackSize > stack.getMaxStackSize()) arrows.add(stack.splitStack(stack.getMaxStackSize()));
            arrows.add(stack);
        }
        return arrows;
    }

    /** The slots with arrows, and one more as long as there is room. */
    public static List<ItemStack> getSlots(ItemStack quiver) {
        List<ItemStack> slots = getArrows(quiver);
        if (slots.size() < MAX_SLOTS && count(quiver) < CAPACITY) slots.add(null);
        return slots;
    }

    public static void setArrows(ItemStack quiver, List<ItemStack> arrows) {
        NBTTagList list = new NBTTagList();
        for (ItemStack stack : arrows) {
            if (stack == null || stack.stackSize <= 0) continue;
            NBTTagCompound tag = stack.writeToNBT(new NBTTagCompound());
            tag.setByte("Count", (byte) 1);
            tag.setInteger(COUNT, stack.stackSize);
            list.appendTag(tag);
        }
        if (!quiver.hasTagCompound()) quiver.setTagCompound(new NBTTagCompound());
        quiver.getTagCompound()
            .setTag(ARROWS, list);
    }

    public static int count(ItemStack quiver) {
        int count = 0;
        for (ItemStack stack : getArrows(quiver)) count += stack.stackSize;
        return count;
    }

    private static boolean isSame(ItemStack first, ItemStack second) {
        return first.isItemEqual(second) && ItemStack.areItemStackTagsEqual(first, second);
    }

    /** Takes one away. */
    static boolean take(ItemStack quiver, ItemStack arrow) {
        List<ItemStack> arrows = getArrows(quiver);
        for (ItemStack kind : arrows) {
            if (!isSame(kind, arrow)) continue;
            kind.stackSize--;
            setArrows(quiver, arrows);
            return true;
        }
        return false;
    }

    public static boolean hasPlain(EntityPlayer player) {
        for (ItemStack kind : getArrows(getWorn(player))) if (kind.getItem() == Items.arrow) return true;
        return false;
    }

    public static boolean takePlain(EntityPlayer player) {
        ItemStack quiver = getWorn(player);
        return quiver != null && take(quiver, new ItemStack(Items.arrow));
    }

    @Override
    public ItemStack find(EntityPlayer player) {
        List<ItemStack> arrows = getArrows(getWorn(player));
        return arrows.isEmpty() ? null : arrows.get(0);
    }

    @Override
    public void consume(EntityPlayer player, ItemStack arrow) {
        ItemStack quiver = getWorn(player);
        if (quiver != null) take(quiver, arrow);
    }
}
