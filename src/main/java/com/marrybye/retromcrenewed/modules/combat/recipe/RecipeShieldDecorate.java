package com.marrybye.retromcrenewed.modules.combat.recipe;

import java.util.Arrays;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.banners.BannerData;
import com.marrybye.retromcrenewed.modules.banners.Banners;
import com.marrybye.retromcrenewed.modules.combat.CombatModule;
import com.marrybye.retromcrenewed.modules.combat.item.ItemShield;

/**
 * Puts the pattern of a banner on a shield. As a shapeless recipe it is also shown by recipe viewers, with one example
 * in the place of all banners.
 */
public class RecipeShieldDecorate extends ShapelessRecipes {

    private static final int EXAMPLE_COLOR = 14;

    public RecipeShieldDecorate() {
        super(
            example(),
            Arrays.asList(
                new ItemStack(CombatModule.shield),
                new ItemStack(Banners.getItem(), 1, OreDictionary.WILDCARD_VALUE)));
    }

    private static ItemStack example() {
        ItemStack shield = new ItemStack(CombatModule.shield);
        BannerData.decorate(shield, new ItemStack(Banners.getItem(), 1, EXAMPLE_COLOR));
        return shield;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        ItemStack shield = null;
        ItemStack banner = null;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null) {
                continue;
            }

            if (stack.getItem() instanceof ItemShield) {
                if (shield != null) {
                    return false;
                }
                // Shield can only be decorated if it doesn't already have a pattern
                if (BannerData.isDecorated(stack)) {
                    return false;
                }
                shield = stack;
            } else if (BannerData.isBanner(stack)) {
                if (banner != null) {
                    return false;
                }
                banner = stack;
            } else {
                return false;
            }
        }

        return shield != null && banner != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        ItemStack shield = null;
        ItemStack banner = null;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null) {
                continue;
            }
            if (stack.getItem() instanceof ItemShield) {
                shield = stack;
            } else if (BannerData.isBanner(stack)) {
                banner = stack;
            }
        }

        if (shield == null || banner == null) {
            return null;
        }

        ItemStack result = shield.copy();
        result.stackSize = 1;

        BannerData.decorate(result, banner);
        return result;
    }

}
