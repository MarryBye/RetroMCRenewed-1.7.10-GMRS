package com.marrybye.retromcrenewed.modules.workstations.recipe;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;

/**
 * What the fletching table makes of a tip, a stick and a feather. 26.4 has no use for it; here it makes more of the
 * same
 * things than a workbench: 6 arrows instead of 4, and 3 spectral ones for one glowstone dust instead of 2 for four.
 */
public final class FletchingRecipes {

    public static final int TIP = 0;
    public static final int SHAFT = 1;

    private FletchingRecipes() {}

    /** @param slot the feather is in the third one */
    public static boolean isIngredient(int slot, ItemStack stack) {
        if (stack == null) return false;
        if (slot == TIP) return stack.getItem() == Items.flint || stack.getItem() == Items.glowstone_dust;
        return slot == SHAFT ? stack.getItem() == Items.stick || OreNames.is(stack, "stickWood")
            : stack.getItem() == Items.feather;
    }

    /** For three fitting ingredients. */
    public static ItemStack getResult(ItemStack tip) {
        return tip.getItem() == Items.flint ? new ItemStack(Items.arrow, 6)
            : new ItemStack(PotionItems.spectralArrow, 3);
    }
}
