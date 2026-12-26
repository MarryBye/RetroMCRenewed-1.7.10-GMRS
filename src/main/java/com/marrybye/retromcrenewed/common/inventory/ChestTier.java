package com.marrybye.retromcrenewed.common.inventory;

import java.util.Locale;
import java.util.function.ToIntFunction;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** The larger chests in the order in which they are made. A chest of wood is null. */
public enum ChestTier {

    COPPER(36, "ingotCopper"),
    GOLD(45, "ingotGold"),
    IRON(54, "ingotIron"),
    DIAMOND(63, "gemDiamond"),
    NETHERITE(70, "ingotNetherite");

    public static final int WOOD_SLOTS = 27;
    private static final String TAG = "RMC_ChestTier";
    private static final ChestTier[] VALUES = values();
    private static ToIntFunction<ItemStack> chestSlots = stack -> 0;

    /** Of a single chest. */
    public final int slots;
    /** Name of its material in the ore dictionary. */
    public final String material;
    private ItemStack chest;

    ChestTier(int slots, String material) {
        this.slots = slots;
        this.material = material;
    }

    public static ChestTier get(int number) {
        return VALUES[Math.max(0, Math.min(VALUES.length - 1, number))];
    }

    /** Set by the module of the chests: how many slots a chest as an item has, 0 for everything else. */
    public static void setChests(ToIntFunction<ItemStack> chests) {
        chestSlots = chests;
    }

    /** Of any chest as an item, 0 for everything else. */
    public static int getSlots(ItemStack stack) {
        return stack == null ? 0 : chestSlots.applyAsInt(stack);
    }

    public static int getSlots(ChestTier tier) {
        return tier == null ? WOOD_SLOTS : tier.slots;
    }

    /** Null after the last one. */
    public static ChestTier getNext(ChestTier tier) {
        if (tier == null) return COPPER;
        return tier == NETHERITE ? null : get(tier.ordinal() + 1);
    }

    /** As it is saved and sent: 0 stands for wood. */
    public static byte toNumber(ChestTier tier) {
        return (byte) (tier == null ? 0 : tier.ordinal() + 1);
    }

    public static ChestTier fromNumber(int number) {
        return number <= 0 ? null : get(number - 1);
    }

    /** From an entity or from the item of a boat or a minecart. */
    public static ChestTier read(NBTTagCompound tag) {
        return tag == null ? null : fromNumber(tag.getByte(TAG));
    }

    public static void write(NBTTagCompound tag, ChestTier tier) {
        if (tier != null) tag.setByte(TAG, toNumber(tier));
    }

    /** The item of a boat or a minecart remembers its chest. */
    public static ItemStack write(ItemStack stack, ChestTier tier) {
        if (tier == null) return stack;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        write(stack.getTagCompound(), tier);
        return stack;
    }

    /** Gives a placed boat or minecart the chest of its item. */
    public static void place(ItemStack stack, Entity entity) {
        ChestTier tier = read(stack.getTagCompound());
        if (tier != null && entity instanceof ITieredChest chest) chest.setChestTier(tier);
    }

    public void setChest(ItemStack chest) {
        this.chest = chest;
    }

    /** One chest of this tier. */
    public ItemStack getChest() {
        return this.chest.copy();
    }

    public String getName() {
        return this.name()
            .toLowerCase(Locale.ROOT);
    }
}
