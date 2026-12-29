package com.marrybye.retromcrenewed.common.entity;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

/**
 * The second hand of players. While something is done with it, the two hands have exchanged their items: everything
 * that
 * uses the held item, also in other mods, then works with that of the second hand.
 */
public final class Offhand {

    /** Index of the slot in the inventory screen, as in 26.4. */
    public static final int SCREEN_SLOT = 45;
    /** The number of the slot for {@code Entity.setCurrentItemOrArmor} and its packet, after the armour. */
    public static final int EQUIPMENT_SLOT = 5;

    /** Of S0BPacketAnimation. In 26.4 it is 3, but the server of 1.7.10 tells with 3 that a player begins to eat. */
    public static final int SWING_ANIMATION = 6;
    /** Types of the packets for a swing and for exchanging the hands. The second one is the same in 26.4. */
    public static final int SWING = 2;
    public static final int EXCHANGE = 6;
    /** The "button" of a click on a slot that exchanges it with the second hand, as in 26.4. */
    public static final int EXCHANGE_BUTTON = 40;

    /** Added to {@code InventoryPlayer}. */
    public interface Inventory {

        ItemStack offhand$get();

        void offhand$set(ItemStack stack);

        boolean offhand$isActive();

        /** Exchanges the items of the hands, or puts them back. */
        void offhand$setActive(boolean active);
    }

    /** Added to {@code EntityPlayer}. */
    public interface User {

        /** Whether the item in use is that of the second hand. */
        boolean offhand$isUsing();

        /** The same as the server tells it other players. */
        boolean offhand$isShownUsing();

        /** Whether the last swing was one of the second hand. */
        boolean offhand$isSwinging();

        void offhand$setSwinging(boolean swinging);
    }

    /** Added to packets of actions. */
    public interface Action {

        boolean offhand$isOffhand();

        void offhand$setOffhand();
    }

    /** Tells whether something else is in a hand (true: the second one), so that its item is not to be seen. */
    private static BiPredicate<EntityPlayer, Boolean> taken = (player, offhand) -> false;

    private Offhand() {}

    public static void addTaken(BiPredicate<EntityPlayer, Boolean> predicate) {
        taken = taken.or(predicate);
    }

    public static boolean isTaken(EntityPlayer player, boolean offhand) {
        return taken.test(player, offhand);
    }

    private static Inventory inventory(EntityPlayer player) {
        return (Inventory) player.inventory;
    }

    /** The index in {@code InventoryPlayer}: the last one, 40 in vanilla. */
    public static int getSlot(InventoryPlayer inventory) {
        return inventory.mainInventory.length + inventory.armorInventory.length;
    }

    public static ItemStack getItem(EntityPlayer player) {
        return player == null ? null : inventory(player).offhand$get();
    }

    /** Whether the player rather raises a shield in the second hand than works with the main one: sneaking works. */
    public static boolean wantsShield(EntityPlayer player) {
        if (player == null || isActive(player) || player.isSneaking()) return false;
        ItemStack stack = getItem(player);
        return stack != null && stack.getItemUseAction() == EnumAction.block && !(stack.getItem() instanceof ItemSword);
    }

    public static void setItem(EntityPlayer player, ItemStack stack) {
        inventory(player).offhand$set(stack);
    }

    /** The item of the main hand, also while something is done with the second one. */
    public static ItemStack getMainItem(EntityPlayer player) {
        if (player == null) return null;
        Inventory inventory = inventory(player);
        if (!inventory.offhand$isActive()) return player.inventory.getCurrentItem();
        inventory.offhand$setActive(false);
        try {
            return player.inventory.getCurrentItem();
        } finally {
            inventory.offhand$setActive(true);
        }
    }

    /** Whether what happens right now is done with the second hand. */
    public static boolean isActive(EntityPlayer player) {
        return player != null && inventory(player).offhand$isActive();
    }

    /** Whether the player eats, blocks, aims... with the second hand. */
    public static boolean isUsing(Entity player) {
        return player instanceof User user && user.offhand$isUsing();
    }

    public static boolean isSwinging(Entity player) {
        return player instanceof User user && user.offhand$isSwinging();
    }

    /** The item that is in use, or that of the main hand. */
    public static ItemStack getUsedItem(EntityPlayer player) {
        return isUsing(player) ? getItem(player) : getMainItem(player);
    }

    public static void run(EntityPlayer player, Runnable action) {
        run(player, true, action);
    }

    /** Runs something with the second hand, or in the middle of that with the hands as they really are. */
    public static void run(EntityPlayer player, boolean offhand, Runnable action) {
        get(player, offhand, () -> {
            action.run();
            return null;
        });
    }

    public static <T> T get(EntityPlayer player, boolean offhand, Supplier<T> action) {
        Inventory inventory = inventory(player);
        if (inventory.offhand$isActive() == offhand) return action.get();
        inventory.offhand$setActive(offhand);
        try {
            return action.get();
        } finally {
            inventory.offhand$setActive(!offhand);
        }
    }
}
