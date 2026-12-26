package com.marrybye.retromcrenewed.modules.nature.item;

import java.util.function.Predicate;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** SpyglassItem. */
public class ItemSpyglass extends Item {

    private static final int USE_DURATION = 1200;
    private static Predicate<EntityPlayer> worn = player -> false;

    public ItemSpyglass() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    /** Tells who looks through a spyglass that is worn. */
    public static void setWorn(Predicate<EntityPlayer> predicate) {
        worn = predicate;
    }

    /** Player.isScoping. */
    public static boolean isScoping(Entity entity) {
        if (!(entity instanceof EntityPlayer player)) return false;
        if (worn.test(player)) return true;
        // While one hand is drawn, the use of the other one is hidden.
        if (!player.isUsingItem() && !Offhand.isUsing(player)) return false;
        ItemStack stack = Offhand.getUsedItem(player);
        return stack != null && stack.getItem() instanceof ItemSpyglass;
    }

    /** Whether a worn one is in this hand, together with what the hand holds. */
    public static boolean isWornInHand(EntityPlayer player, boolean isOffhand) {
        return worn.test(player) && isInLeftHand(player) == isOffhand;
    }

    /** Which arm holds it. A worn one is taken with a free hand. */
    public static boolean isInLeftHand(EntityPlayer player) {
        if (!worn.test(player)) return Offhand.isUsing(player);
        return Offhand.getMainItem(player) != null && Offhand.getItem(player) == null;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        play(player, "use");
        player.setItemInUse(stack, USE_DURATION);
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        play(player, "stop_using");
        return stack;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int left) {
        play(player, "stop_using");
    }

    /** On the server the others hear it, on the client the player does. */
    public static void play(EntityPlayer player, String sound) {
        player.playSound(RetroMCRenewed.MODID + ":item.spyglass." + sound, 1, 1);
    }
}
