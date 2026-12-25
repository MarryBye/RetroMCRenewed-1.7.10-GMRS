package com.marrybye.retromcrenewed.modules.storage;

import java.util.Arrays;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

/** What the four sides of a pot are made of: the number of a sherd, or -1 for a brick. */
public final class PotDecorations {

    /** The order of the sides, as they are saved. */
    public static final int BACK = 0;
    public static final int LEFT = 1;
    public static final int RIGHT = 2;
    public static final int FRONT = 3;

    private static final String KEY = "sherds";
    private static final String BRICK = "brick";
    private static final int STRING = 8;

    private PotDecorations() {}

    static int[] none() {
        return new int[] { -1, -1, -1, -1 };
    }

    static boolean isPlain(int[] sides) {
        return Arrays.equals(sides, none());
    }

    /** The side that an ingredient gives, or -2 if it is none. */
    static int ofItem(ItemStack stack) {
        if (stack == null) return -2;
        if (stack.getItem() == Items.brick) return -1;
        return stack.getItem() == StorageBlocks.potterySherd && stack.getItemDamage() < ItemPotterySherd.NAMES.length
            ? stack.getItemDamage()
            : -2;
    }

    static ItemStack toItem(int side) {
        return side < 0 ? new ItemStack(Items.brick) : new ItemStack(StorageBlocks.potterySherd, 1, side);
    }

    static int[] read(NBTTagCompound tag) {
        int[] sides = none();
        if (tag == null) return sides;
        NBTTagList list = tag.getTagList(KEY, STRING);
        for (int i = 0; i < Math.min(sides.length, list.tagCount()); i++)
            sides[i] = Arrays.asList(ItemPotterySherd.NAMES)
                .indexOf(
                    list.getStringTagAt(i)
                        .replace("_pottery_sherd", ""));
        return sides;
    }

    static void write(int[] sides, NBTTagCompound tag) {
        if (isPlain(sides)) return;
        NBTTagList list = new NBTTagList();
        for (int side : sides) list.appendTag(new NBTTagString(side < 0 ? BRICK : ItemPotterySherd.getName(side)));
        tag.setTag(KEY, list);
    }

    public static int[] read(ItemStack stack) {
        return read(stack.stackTagCompound);
    }

    static ItemStack createPot(int[] sides) {
        ItemStack pot = new ItemStack(StorageBlocks.decoratedPot);
        if (isPlain(sides)) return pot;
        pot.stackTagCompound = new NBTTagCompound();
        write(sides, pot.stackTagCompound);
        return pot;
    }
}
