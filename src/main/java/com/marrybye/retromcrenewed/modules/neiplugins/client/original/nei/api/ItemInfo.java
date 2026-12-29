package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.NEIServerUtils;

public class ItemInfo {

    public enum Layout {
        HEADER,
        BODY,
        FOOTER
    }

    /** Read by our side when it fills the list of EMI. */
    public static final List<ItemStack> hidden = new ArrayList<>();
    public static final List<ItemStack> added = new ArrayList<>();
    public static final Map<Item, List<ItemStack>> replaced = new LinkedHashMap<>();

    public static String getSearchName(ItemStack stack) {
        return EnumChatFormatting.getTextWithoutFormattingCodes(stack.getDisplayName())
            .toLowerCase();
    }

    public static boolean isHidden(ItemStack stack) {
        for (ItemStack other : hidden) if (NEIServerUtils.areStacksSameTypeCrafting(stack, other)) return true;
        return false;
    }

    public static boolean isHidden(Item item) {
        return isHidden(new ItemStack(item, 1, net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE));
    }
}
