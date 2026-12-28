package com.marrybye.retromcrenewed.modules.emi.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;

public class RetroEMICommonUtils {

    public static void offerOrDrop(EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) {
            player.dropPlayerItemWithRandomChoice(stack, false);
        }
    }

    public static boolean canCombine(ItemStack a, ItemStack b) {
        return a == null || b == null ? a == b : a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    public static String replaceCharAt(String s, int index, char c) {
        return s.substring(0, index) + c + s.substring(index + 1);
    }

    private static String getIdInner(ItemStack stack) {
        if (ItemStacks.isEmpty(stack)) {
            return null;
        }
        Item item = stack.getItem();
        if (item instanceof ItemBlock ib) {
            return EmiPort.getBlockRegistry()
                .getNameForObject(ib.field_150939_a);
        } else {
            return EmiPort.getItemRegistry()
                .getNameForObject(item);
        }
    }

    public static String getId(ItemStack stack) {
        String s = getIdInner(stack);
        if (s != null && s.contains(":")) {
            String[] parts = s.split(":");
            return parts[1];
        }
        return null;
    }
}
