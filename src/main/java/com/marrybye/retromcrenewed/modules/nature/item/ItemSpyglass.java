package com.marrybye.retromcrenewed.modules.nature.item;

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

    public ItemSpyglass() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    /** Player.isScoping. */
    public static boolean isScoping(Entity entity) {
        if (!(entity instanceof EntityPlayer player) || !player.isUsingItem()) return false;
        ItemStack stack = Offhand.getUsedItem(player);
        return stack != null && stack.getItem() instanceof ItemSpyglass;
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
